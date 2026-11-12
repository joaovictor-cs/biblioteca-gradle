package com.biblioteca.service;

import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Pessoa;
import com.biblioteca.model.TipoPessoa;
import com.biblioteca.repository.EmprestimoRepository;
import com.biblioteca.repository.LivroRepository;
import com.biblioteca.repository.PessoaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final PessoaRepository pessoaRepository;

    // Valores lidos do application.properties (assim não ficam "fixos" no código)
    @Value("${biblioteca.multa-por-dia}")
    private BigDecimal multaPorDia;

    @Value("${biblioteca.prazo-aluno-dias}")
    private int prazoAluno;

    @Value("${biblioteca.prazo-professor-dias}")
    private int prazoProfessor;

    @Value("${biblioteca.limite-emprestimos}")
    private int limiteEmprestimos;

    public EmprestimoService(EmprestimoRepository emprestimoRepository,
                             LivroRepository livroRepository,
                             PessoaRepository pessoaRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.pessoaRepository = pessoaRepository;
    }

    // Registra um novo empréstimo aplicando as regras da biblioteca
    @Transactional // se algo falhar no meio, o banco desfaz tudo
    public Emprestimo emprestar(Long livroId, Long pessoaId) {
        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new RegraNegocioException("Livro não encontrado"));
        Pessoa pessoa = pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new RegraNegocioException("Pessoa não encontrada"));

        if (livro.getQuantidadeDisponivel() < 1) {
            throw new RegraNegocioException("Não há exemplares disponíveis deste livro");
        }
        if (emprestimoRepository.existsByPessoaIdAndDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(
                pessoaId, LocalDate.now())) {
            throw new RegraNegocioException("A pessoa tem empréstimo em atraso");
        }
        if (emprestimoRepository.countByPessoaIdAndDataDevolucaoIsNull(pessoaId) >= limiteEmprestimos) {
            throw new RegraNegocioException("Limite de " + limiteEmprestimos + " empréstimos simultâneos atingido");
        }

        int prazo = (pessoa.getTipo() == TipoPessoa.PROFESSOR) ? prazoProfessor : prazoAluno;

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setPessoa(pessoa);
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().plusDays(prazo));

        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);
        return emprestimoRepository.save(emprestimo);
    }

    // Registra a devolução e calcula a multa, se houver atraso
    @Transactional
    public Emprestimo devolver(Long emprestimoId) {
        Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
                .orElseThrow(() -> new RegraNegocioException("Empréstimo não encontrado"));

        if (emprestimo.getDataDevolucao() != null) {
            throw new RegraNegocioException("Este empréstimo já foi devolvido");
        }

        LocalDate hoje = LocalDate.now();
        emprestimo.setDataDevolucao(hoje);
        emprestimo.setMulta(calcularMulta(emprestimo.getDataPrevistaDevolucao(), hoje));

        Livro livro = emprestimo.getLivro();
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + 1);
        return emprestimo;
    }

    // multa = dias de atraso x valor por dia (zero se devolveu no prazo)
    public BigDecimal calcularMulta(LocalDate dataPrevista, LocalDate dataDevolucao) {
        long diasAtraso = ChronoUnit.DAYS.between(dataPrevista, dataDevolucao);
        if (diasAtraso <= 0) {
            return BigDecimal.ZERO;
        }
        return multaPorDia.multiply(BigDecimal.valueOf(diasAtraso));
    }

    public List<Emprestimo> findAll() {
        return emprestimoRepository.findAll();
    }

    public List<Emprestimo> findAbertos() {
        return emprestimoRepository.findByDataDevolucaoIsNull();
    }

    public List<Emprestimo> findByPessoa(Long pessoaId) {
        return emprestimoRepository.findByPessoaId(pessoaId);
    }
}
