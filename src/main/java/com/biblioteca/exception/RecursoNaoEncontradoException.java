package com.biblioteca.exception;

// Lançada quando um registro buscado por id não existe (vira HTTP 404)
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
