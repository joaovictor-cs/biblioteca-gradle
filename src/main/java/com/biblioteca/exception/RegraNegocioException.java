package com.biblioteca.exception;

// Lançada quando uma regra da biblioteca é violada (ex.: livro sem exemplar disponível)
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
