package com.pureesencie.exception;

public class NotaDuplicadaException extends RuntimeException {

    public NotaDuplicadaException(String nombre) {
        super("Ya existe la nota \"" + nombre + "\"");
    }
}