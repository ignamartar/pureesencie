package com.pureesencie.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public class VentaForm {

    @NotNull(message = "La fecha es obligatoria")
    @PastOrPresent(message = "La fecha no puede ser futura")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @NotNull(message = "Elegí un canal")
    private Long canalId;

    @NotNull(message = "La comisión es obligatoria (poné 0 si no hay)")
    @DecimalMin(value = "0", message = "La comisión no puede ser negativa")
    private BigDecimal comision = BigDecimal.ZERO;

    @Size(max = 255, message = "La nota no puede superar los 255 caracteres")
    private String nota;

    @Valid
    @NotEmpty(message = "Agregá al menos un producto")
    private List<ItemVentaForm> items = new ArrayList<>();

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Long getCanalId() {
        return canalId;
    }

    public void setCanalId(Long canalId) {
        this.canalId = canalId;
    }

    public BigDecimal getComision() {
        return comision;
    }

    public void setComision(BigDecimal comision) {
        this.comision = comision;
    }

    public String getNota() {
        return nota;
    }

    public void setNota(String nota) {
        this.nota = nota;
    }

    public List<ItemVentaForm> getItems() {
        return items;
    }

    public void setItems(List<ItemVentaForm> items) {
        this.items = items;
    }
}