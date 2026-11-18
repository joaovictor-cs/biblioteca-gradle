package com.biblioteca.mapper;

import com.biblioteca.dto.PessoaDTO;
import com.biblioteca.model.Pessoa;
import org.springframework.stereotype.Component;

@Component
public class PessoaMapper {

    public PessoaDTO toDTO(Pessoa p) {
        return new PessoaDTO(p.getId(), p.getNome(), p.getEmail(), p.getMatricula(), p.getTipo());
    }

    public Pessoa toEntity(PessoaDTO dto) {
        Pessoa p = new Pessoa();
        p.setId(dto.id());
        p.setNome(dto.nome());
        p.setEmail(dto.email() == null || dto.email().isBlank() ? null : dto.email().trim());
        p.setMatricula(dto.matricula());
        p.setTipo(dto.tipo());
        return p;
    }
}
