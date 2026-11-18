package com.biblioteca.controller;

import com.biblioteca.dto.CategoriaDTO;
import com.biblioteca.exception.RecursoNaoEncontradoException;
import com.biblioteca.mapper.CategoriaMapper;
import com.biblioteca.model.Categoria;
import com.biblioteca.service.CategoriaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService service;
    private final CategoriaMapper mapper;

    public CategoriaController(CategoriaService service, CategoriaMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<CategoriaDTO> listar() {
        return service.findAll().stream().map(mapper::toDTO).toList();
    }

    @GetMapping("/{id}")
    public CategoriaDTO buscar(@PathVariable Long id) {
        return service.findById(id).map(mapper::toDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaDTO criar(@Valid @RequestBody CategoriaDTO dto) {
        Categoria categoria = mapper.toEntity(dto);
        categoria.setId(null);
        return mapper.toDTO(service.save(categoria));
    }

    @PutMapping("/{id}")
    public CategoriaDTO atualizar(@PathVariable Long id, @Valid @RequestBody CategoriaDTO dto) {
        if (!service.existsById(id)) {
            throw new RecursoNaoEncontradoException("Categoria não encontrada");
        }
        Categoria categoria = mapper.toEntity(dto);
        categoria.setId(id);
        return mapper.toDTO(service.save(categoria));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        if (!service.existsById(id)) {
            throw new RecursoNaoEncontradoException("Categoria não encontrada");
        }
        service.deleteById(id);
    }
}
