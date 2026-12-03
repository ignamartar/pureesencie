package com.pureesencie.exception;

public class ContraseniaIncorrectaException extends RuntimeException {

    public ContraseniaIncorrectaException() {
        super("La contraseña actual no es correcta");
    }
}