package com.biblioteca.controller;

import com.biblioteca.dto.EmprestimoDTO;
import com.biblioteca.dto.EmprestimoRequestDTO;
import com.biblioteca.mapper.EmprestimoMapper;
import com.biblioteca.service.EmprestimoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService service;
    private final EmprestimoMapper mapper;

    public EmprestimoController(EmprestimoService service, EmprestimoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    // GET /emprestimos  |  GET /emprestimos?abertos=true
    @GetMapping
    public List<EmprestimoDTO> listar(@RequestParam(defaultValue = "false") boolean abertos) {
        var emprestimos = abertos ? service.findAbertos() : service.findAll();
        return emprestimos.stream().map(mapper::toDTO).toList();
    }

    @GetMapping("/pessoa/{pessoaId}")
    public List<EmprestimoDTO> porPessoa(@PathVariable Long pessoaId) {
        return service.findByPessoa(pessoaId).stream().map(mapper::toDTO).toList();
    }

    // Registra um empréstimo: {"livroId": 1, "pessoaId": 2}
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoDTO emprestar(@Valid @RequestBody EmprestimoRequestDTO req) {
        return mapper.toDTO(service.emprestar(req.livroId(), req.pessoaId()));
    }

    // Registra a devolução e calcula a multa
    @PostMapping("/{id}/devolucao")
    public EmprestimoDTO devolver(@PathVariable Long id) {
        return mapper.toDTO(service.devolver(id));
    }
}
