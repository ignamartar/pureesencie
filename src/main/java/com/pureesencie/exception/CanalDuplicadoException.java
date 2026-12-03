package com.pureesencie.exception;

public class CanalDuplicadoException extends RuntimeException {

    public CanalDuplicadoException(String nombre) {
        super("Ya existe el canal \"" + nombre + "\"");
    }
}