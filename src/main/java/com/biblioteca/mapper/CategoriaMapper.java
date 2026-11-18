package com.biblioteca.mapper;

import com.biblioteca.dto.CategoriaDTO;
import com.biblioteca.model.Categoria;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public CategoriaDTO toDTO(Categoria c) {
        return new CategoriaDTO(c.getId(), c.getNome());
    }

    public Categoria toEntity(CategoriaDTO dto) {
        Categoria c = new Categoria();
        c.setId(dto.id());
        c.setNome(dto.nome());
        return c;
    }
}
