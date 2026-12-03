package com.pureesencie.dto;

import com.pureesencie.model.Estacion;
import com.pureesencie.model.Genero;
import com.pureesencie.model.TipoPerfume;

public class FiltroCatalogo {

    private String q;
    private Genero genero;
    private TipoPerfume tipo;
    private Long marcaId;
    private Estacion estacion;
    private Long notaId;
    private String orden = "nuevos";

    public String getQ() {
        return q;
    }

    public void setQ(String q) {
        this.q = q;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public TipoPerfume getTipo() {
        return tipo;
    }

    public void setTipo(TipoPerfume tipo) {
        this.tipo = tipo;
    }

    public Long getMarcaId() {
        return marcaId;
    }

    public void setMarcaId(Long marcaId) {
        this.marcaId = marcaId;
    }

    public Estacion getEstacion() {
        return estacion;
    }

    public void setEstacion(Estacion estacion) {
        this.estacion = estacion;
    }

    public Long getNotaId() {
        return notaId;
    }

    public void setNotaId(Long notaId) {
        this.notaId = notaId;
    }

    public String getOrden() {
        return orden;
    }

    public void setOrden(String orden) {
        this.orden = orden;
    }

    public boolean tieneTexto() {
        return q != null && !q.isBlank();
    }
}