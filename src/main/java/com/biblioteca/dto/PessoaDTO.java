package com.biblioteca.dto;

import com.biblioteca.model.TipoPessoa;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PessoaDTO(
        Long id,
        @NotBlank(message = "O nome é obrigatório") String nome,
        @Email(message = "E-mail inválido") String email,
        @NotBlank(message = "A matrícula é obrigatória") String matricula,
        @NotNull(message = "O tipo (ALUNO ou PROFESSOR) é obrigatório") TipoPessoa tipo) {
}
