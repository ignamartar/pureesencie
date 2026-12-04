package com.pureesencie.model;

public enum MedioPago {
    TRANSFERENCIA("Transferencia bancaria"),
    EFECTIVO("Efectivo al retirar");

    private final String etiqueta;

    MedioPago(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}