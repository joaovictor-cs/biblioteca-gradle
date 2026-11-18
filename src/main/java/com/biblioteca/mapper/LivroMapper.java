package com.biblioteca.mapper;

import com.biblioteca.dto.LivroDTO;
import com.biblioteca.model.Categoria;
import com.biblioteca.model.Livro;
import org.springframework.stereotype.Component;

@Component
public class LivroMapper {

    public LivroDTO toDTO(Livro l) {
        Categoria c = l.getCategoria();
        return new LivroDTO(
                l.getId(),
                l.getTitulo(),
                l.getAutor(),
                l.getIsbn(),
                l.getQuantidadeTotal(),
                l.getQuantidadeDisponivel(),
                c != null ? c.getId() : null,
                c != null ? c.getNome() : null);
    }

    // A categoria é buscada antes (no controller) e passada pronta
    public Livro toEntity(LivroDTO dto, Categoria categoria) {
        Livro l = new Livro();
        l.setId(dto.id());
        l.setTitulo(dto.titulo());
        l.setAutor(dto.autor());
        l.setIsbn(dto.isbn() == null || dto.isbn().isBlank() ? null : dto.isbn().trim());
        l.setQuantidadeTotal(dto.quantidadeTotal());
        l.setCategoria(categoria);
        return l;
    }
}
