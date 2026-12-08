package com.elvolcan.backend.exception;

public class NoAutenticadoException extends NegocioException {

    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}
