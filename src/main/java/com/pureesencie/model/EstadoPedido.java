package com.pureesencie.model;

public enum EstadoPedido {
    PENDIENTE_PAGO("Pendiente de pago"),
    PAGO_INFORMADO("Pago informado"),
    PAGADO("Pagado"),
    EN_PREPARACION("En preparación"),
    LISTO_PARA_RETIRAR("Listo para retirar"),
    ENVIADO("Enviado"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}