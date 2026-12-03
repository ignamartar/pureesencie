package com.pureesencie.dto;

import java.math.BigDecimal;

import com.pureesencie.model.TipoPresentacion;

public record LineaCarrito(Long presentacionId,
        String perfumeNombre,
        String marcaNombre,
        String slug,
        String imagen,
        TipoPresentacion tipo,
        int mililitros,
        BigDecimal precioUnitario,
        int cantidad) {

    public BigDecimal subtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public boolean esDecant() {
        return tipo == TipoPresentacion.DECANT;
    }
}