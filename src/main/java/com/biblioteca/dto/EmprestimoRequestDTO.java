package com.biblioteca.dto;

import jakarta.validation.constraints.NotNull;

// Dados que o front envia para registrar um empréstimo
public record EmprestimoRequestDTO(
        @NotNull(message = "O livro é obrigatório") Long livroId,
        @NotNull(message = "A pessoa é obrigatória") Long pessoaId) {
}
