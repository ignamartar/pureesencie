package com.pureesencie.model;

public enum Moneda {

    UYU("Pesos uruguayos"),
    USD("Dólares");

    private final String etiqueta;

    Moneda(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}