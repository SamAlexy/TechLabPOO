package com.techlab.exception;

public class EquipamentoNaoEncontradoException extends Exception {

    public EquipamentoNaoEncontradoException(String message) {
        super(message);
    }

    public EquipamentoNaoEncontradoException(String message, Throwable cause) {
        super(message, cause);
    }
}
