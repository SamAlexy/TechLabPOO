package com.techlab.exception;

public class FalhaConexaoBDException extends Exception {

    public FalhaConexaoBDException(String message) {
        super(message);
    }

    public FalhaConexaoBDException(String message, Throwable cause) {
        super(message, cause);
    }
}
