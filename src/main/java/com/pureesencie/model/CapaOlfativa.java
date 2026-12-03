package com.pureesencie.model;

public enum CapaOlfativa {

    SALIDA("Salida"),
    CORAZON("Corazón"),
    FONDO("Fondo");

    private final String etiqueta;

    CapaOlfativa(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}