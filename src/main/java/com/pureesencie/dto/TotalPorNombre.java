package com.pureesencie.dto;

import java.math.BigDecimal;

public record TotalPorNombre(String nombre, BigDecimal total, Long cantidad) {
}