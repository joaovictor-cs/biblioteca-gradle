package com.biblioteca.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// Entrada: titulo, autor, isbn, quantidadeTotal, categoriaId
// Saída: também devolve id, quantidadeDisponivel e categoriaNome
public record LivroDTO(
        Long id,
        @NotBlank(message = "O título é obrigatório") String titulo,
        @NotBlank(message = "O autor é obrigatório") String autor,
        String isbn,
        @Min(value = 1, message = "A quantidade total deve ser de pelo menos 1") int quantidadeTotal,
        Integer quantidadeDisponivel,
        Long categoriaId,
        String categoriaNome) {
}
