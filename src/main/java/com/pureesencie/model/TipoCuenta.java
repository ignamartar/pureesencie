package com.pureesencie.model;

public enum TipoCuenta {

    CAJA_AHORRO("Caja de ahorro"),
    CUENTA_CORRIENTE("Cuenta corriente");

    private final String etiqueta;

    TipoCuenta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}