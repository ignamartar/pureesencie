package com.pureesencie.dto;

import java.math.BigDecimal;
import java.util.List;

public record ResumenCarrito(List<LineaCarrito> lineas) {

    public BigDecimal total() {
        return sumar(lineas);
    }

    public BigDecimal totalDecants() {
        return sumar(lineas.stream().filter(LineaCarrito::esDecant).toList());
    }

    public BigDecimal totalOriginales() {
        return sumar(lineas.stream().filter(linea -> !linea.esDecant()).toList());
    }

    public int cantidad() {
        return lineas.stream().mapToInt(LineaCarrito::cantidad).sum();
    }

    public boolean estaVacio() {
        return lineas.isEmpty();
    }

    private static BigDecimal sumar(List<LineaCarrito> lineas) {
        return lineas.stream()
                .map(LineaCarrito::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}