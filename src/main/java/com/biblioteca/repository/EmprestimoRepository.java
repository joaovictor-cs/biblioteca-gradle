package com.biblioteca.repository;

import com.biblioteca.model.Emprestimo;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // Empréstimos ainda não devolvidos
    List<Emprestimo> findByDataDevolucaoIsNull();

    List<Emprestimo> findByPessoaId(Long pessoaId);

    // Quantos livros a pessoa tem em mãos agora
    long countByPessoaIdAndDataDevolucaoIsNull(Long pessoaId);

    // A pessoa tem algum livro com prazo vencido e ainda não devolvido?
    boolean existsByPessoaIdAndDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(Long pessoaId, LocalDate hoje);
}
