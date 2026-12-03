package com.pureesencie.exception;

public class MarcaEnUsoException extends RuntimeException {

    public MarcaEnUsoException(String nombre, long cantidad) {
        super("No se puede eliminar \"" + nombre + "\": tiene " + cantidad + " perfume(s) asociado(s)");
    }
}