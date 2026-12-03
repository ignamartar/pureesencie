package com.pureesencie.model;

public enum TipoPerfume {

    DISENADOR("Diseñador"),
    NICHO("Nicho"),
    ARABE("Árabe");

    private final String etiqueta;

    TipoPerfume(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}