package com.biblioteca.controller;

import com.biblioteca.dto.PessoaDTO;
import com.biblioteca.exception.RecursoNaoEncontradoException;
import com.biblioteca.mapper.PessoaMapper;
import com.biblioteca.model.Pessoa;
import com.biblioteca.service.PessoaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pessoas")
public class PessoaController {

    private final PessoaService service;
    private final PessoaMapper mapper;

    public PessoaController(PessoaService service, PessoaMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<PessoaDTO> listar() {
        return service.findAll().stream().map(mapper::toDTO).toList();
    }

    @GetMapping("/{id}")
    public PessoaDTO buscar(@PathVariable Long id) {
        return service.findById(id).map(mapper::toDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa não encontrada"));
    }

    @GetMapping("/matricula/{matricula}")
    public PessoaDTO buscarPorMatricula(@PathVariable String matricula) {
        return service.findByMatricula(matricula).map(mapper::toDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa não encontrada"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PessoaDTO criar(@Valid @RequestBody PessoaDTO dto) {
        Pessoa pessoa = mapper.toEntity(dto);
        pessoa.setId(null);
        return mapper.toDTO(service.save(pessoa));
    }

    @PutMapping("/{id}")
    public PessoaDTO atualizar(@PathVariable Long id, @Valid @RequestBody PessoaDTO dto) {
        if (!service.existsById(id)) {
            throw new RecursoNaoEncontradoException("Pessoa não encontrada");
        }
        Pessoa pessoa = mapper.toEntity(dto);
        pessoa.setId(id);
        return mapper.toDTO(service.save(pessoa));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        if (!service.existsById(id)) {
            throw new RecursoNaoEncontradoException("Pessoa não encontrada");
        }
        service.deleteById(id);
    }
}
