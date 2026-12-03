package com.pureesencie.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

public class FiltroVentas {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hasta;

    private Long canalId;
    private String q;

    public LocalDate getDesde() {
        return desde;
    }

    public void setDesde(LocalDate desde) {
        this.desde = desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public void setHasta(LocalDate hasta) {
        this.hasta = hasta;
    }

    public Long getCanalId() {
        return canalId;
    }

    public void setCanalId(Long canalId) {
        this.canalId = canalId;
    }

    public String getQ() {
        return q;
    }

    public void setQ(String q) {
        this.q = q;
    }

    public boolean tieneTexto() {
        return q != null && !q.isBlank();
    }

    public boolean estaVacio() {
        return desde == null && hasta == null && canalId == null && !tieneTexto();
    }
}