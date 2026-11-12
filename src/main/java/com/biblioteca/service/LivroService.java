package com.biblioteca.service;

import com.biblioteca.model.Livro;
import com.biblioteca.repository.LivroRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class LivroService {

    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    // CREATE / UPDATE
    public Livro save(Livro livro) {
        // Livro novo: todos os exemplares começam disponíveis
        if (livro.getId() == null) {
            livro.setQuantidadeDisponivel(livro.getQuantidadeTotal());
        }
        return livroRepository.save(livro);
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
