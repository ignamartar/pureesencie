package com.pureesencie.model;

public enum TipoEntrega {
    RETIRO("Retiro en el local"),
    ENVIO("Envío a domicilio");

    private final String etiqueta;

    TipoEntrega(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}