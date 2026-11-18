package com.biblioteca.service;

import com.biblioteca.exception.RecursoNaoEncontradoException;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.model.Livro;
import com.biblioteca.repository.LivroRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LivroService {

    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    // CREATE (e UPDATE simples)
    public Livro save(Livro livro) {
        // Livro novo: todos os exemplares começam disponíveis
        if (livro.getId() == null) {
            livro.setQuantidadeDisponivel(livro.getQuantidadeTotal());
        }
        return livroRepository.save(livro);
    }

    // UPDATE: preserva os exemplares que estão emprestados no momento
    @Transactional
    public Livro atualizar(Long id, Livro novo) {
        Livro existente = livroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));

        int emprestados = existente.getQuantidadeTotal() - existente.getQuantidadeDisponivel();
        if (novo.getQuantidadeTotal() < emprestados) {
            throw new RegraNegocioException(
                    "A quantidade total não pode ser menor que os exemplares emprestados (" + emprestados + ")");
        }

        existente.setTitulo(novo.getTitulo());
        existente.setAutor(novo.getAutor());
        existente.setIsbn(novo.getIsbn());
        existente.setCategoria(novo.getCategoria());
        existente.setQuantidadeTotal(novo.getQuantidadeTotal());
        existente.setQuantidadeDisponivel(novo.getQuantidadeTotal() - emprestados);
        return livroRepository.save(existente);
    }

    public List<Livro> findAll() {
        return livroRepository.findAll();
    }

    public List<Livro> buscarPorTitulo(String titulo) {
        return livroRepository.findByTituloContainingIgnoreCase(titulo);
    }

    public List<Livro> findDisponiveis() {
        return livroRepository.findByQuantidadeDisponivelGreaterThan(0);
    }

    public Optional<Livro> findById(Long id) {
        return livroRepository.findById(id);
    }

    public boolean existsById(Long id) {
        return livroRepository.existsById(id);
    }

    public void deleteById(Long id) {
        livroRepository.deleteById(id);
    }
}
