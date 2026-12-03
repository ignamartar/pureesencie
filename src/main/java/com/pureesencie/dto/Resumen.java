package com.pureesencie.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Resumen(BigDecimal ingresos, BigDecimal gastos, long cantidadVentas) {

    public BigDecimal balance() {
        return ingresos.subtract(gastos);
    }

    public BigDecimal ticketPromedio() {
        if (cantidadVentas == 0) {
            return BigDecimal.ZERO;
        }
        return ingresos.divide(BigDecimal.valueOf(cantidadVentas), 0, RoundingMode.HALF_UP);
    }
}