package com.pureesencie.exception;

public class NotaYaAsignadaException extends RuntimeException {

    public NotaYaAsignadaException(String nombreNota, String capa) {
        super("El perfume ya tiene la nota \"" + nombreNota + "\" en " + capa);
    }
}