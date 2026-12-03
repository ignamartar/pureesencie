package com.pureesencie.exception;

public class ProductoNoDisponibleException extends RuntimeException {

    public ProductoNoDisponibleException() {
        super("Ese producto ya no está disponible");
    }
}