package com.biblioteca.controller;

import com.biblioteca.dto.LivroDTO;
import com.biblioteca.exception.RecursoNaoEncontradoException;
import com.biblioteca.mapper.LivroMapper;
import com.biblioteca.model.Categoria;
import com.biblioteca.model.Livro;
import com.biblioteca.service.CategoriaService;
import com.biblioteca.service.LivroService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroService livroService;
    private final CategoriaService categoriaService;
    private final LivroMapper mapper;

    public LivroController(LivroService livroService, CategoriaService categoriaService, LivroMapper mapper) {
        this.livroService = livroService;
        this.categoriaService = categoriaService;
        this.mapper = mapper;
    }

    // GET /livros  |  GET /livros?titulo=dom  |  GET /livros?disponiveis=true
    @GetMapping
    public List<LivroDTO> listar(@RequestParam(required = false) String titulo,
                                 @RequestParam(defaultValue = "false") boolean disponiveis) {
        List<Livro> livros;
        if (titulo != null && !titulo.isBlank()) {
            livros = livroService.buscarPorTitulo(titulo);
        } else if (disponiveis) {
            livros = livroService.findDisponiveis();
        } else {
            livros = livroService.findAll();
        }
        return livros.stream().map(mapper::toDTO).toList();
    }

    @GetMapping("/{id}")
    public LivroDTO buscar(@PathVariable Long id) {
        return livroService.findById(id).map(mapper::toDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LivroDTO criar(@Valid @RequestBody LivroDTO dto) {
        Livro livro = mapper.toEntity(dto, buscarCategoria(dto.categoriaId()));
        livro.setId(null);
        return mapper.toDTO(livroService.save(livro));
    }

    @PutMapping("/{id}")
    public LivroDTO atualizar(@PathVariable Long id, @Valid @RequestBody LivroDTO dto) {
        Livro novo = mapper.toEntity(dto, buscarCategoria(dto.categoriaId()));
        return mapper.toDTO(livroService.atualizar(id, novo));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        if (!livroService.existsById(id)) {
            throw new RecursoNaoEncontradoException("Livro não encontrado");
        }
        livroService.deleteById(id);
    }

    // Categoria é opcional; se for informada, precisa existir
    private Categoria buscarCategoria(Long categoriaId) {
        if (categoriaId == null) {
            return null;
        }
        return categoriaService.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada"));
    }
}
