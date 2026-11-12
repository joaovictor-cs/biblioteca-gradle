package com.biblioteca.repository;

import com.biblioteca.model.Livro;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LivroRepository extends JpaRepository<Livro, Long> {

    // O Spring Data cria a consulta só pelo nome do método
    List<Livro> findByTituloContainingIgnoreCase(String titulo);

    List<Livro> findByQuantidadeDisponivelGreaterThan(int quantidade);
}
