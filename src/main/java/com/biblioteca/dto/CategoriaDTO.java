package com.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaDTO(
        Long id,
        @NotBlank(message = "O nome da categoria é obrigatório")
        @Size(max = 60, message = "O nome pode ter no máximo 60 caracteres")
        String nome) {
}
