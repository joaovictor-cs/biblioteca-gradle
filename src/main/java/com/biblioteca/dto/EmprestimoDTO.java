package com.biblioteca.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// Dados que a API devolve sobre um empréstimo (já "achatados", sem objetos aninhados)
// status: EM_ANDAMENTO, ATRASADO ou DEVOLVIDO
public record EmprestimoDTO(
        Long id,
        Long livroId,
        String livroTitulo,
        Long pessoaId,
        String pessoaNome,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucao,
        BigDecimal multa,
        String status) {
}
