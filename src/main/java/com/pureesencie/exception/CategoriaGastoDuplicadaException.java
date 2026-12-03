package com.pureesencie.exception;

public class CategoriaGastoDuplicadaException extends RuntimeException {

    public CategoriaGastoDuplicadaException(String nombre) {
        super("Ya existe la categoría \"" + nombre + "\"");
    }
}