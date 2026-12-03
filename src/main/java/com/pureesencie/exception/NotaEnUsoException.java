package com.pureesencie.exception;

public class NotaEnUsoException extends RuntimeException {

    public NotaEnUsoException(String nombre, long cantidad) {
        super("No se puede eliminar \"" + nombre + "\": tiene " + cantidad + " perfume(s) asociado(s)");
    }
}