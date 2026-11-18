package com.biblioteca.mapper;

import com.biblioteca.dto.EmprestimoDTO;
import com.biblioteca.model.Emprestimo;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
public class EmprestimoMapper {

    public EmprestimoDTO toDTO(Emprestimo e) {
        return new EmprestimoDTO(
                e.getId(),
                e.getLivro().getId(),
                e.getLivro().getTitulo(),
                e.getPessoa().getId(),
                e.getPessoa().getNome(),
                e.getDataEmprestimo(),
                e.getDataPrevistaDevolucao(),
                e.getDataDevolucao(),
                e.getMulta(),
                calcularStatus(e));
    }

    // Devolvido, atrasado (prazo venceu e não devolveu) ou em andamento
    private String calcularStatus(Emprestimo e) {
        if (e.getDataDevolucao() != null) {
            return "DEVOLVIDO";
        }
        if (e.getDataPrevistaDevolucao().isBefore(LocalDate.now())) {
            return "ATRASADO";
        }
        return "EM_ANDAMENTO";
    }
}
