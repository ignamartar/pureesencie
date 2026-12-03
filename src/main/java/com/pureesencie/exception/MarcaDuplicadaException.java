package com.pureesencie.exception;

public class MarcaDuplicadaException extends RuntimeException {

    public MarcaDuplicadaException(String nombre) {
        super("Ya existe la marca \"" + nombre + "\"");
    }
}