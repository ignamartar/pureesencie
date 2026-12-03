package com.pureesencie.exception;

public class TokenInvalidoException extends RuntimeException {

    public TokenInvalidoException() {
        super("El link no es válido o ya venció");
    }
}