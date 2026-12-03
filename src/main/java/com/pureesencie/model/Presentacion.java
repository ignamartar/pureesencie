package com.pureesencie.model;

import java.math.BigDecimal;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "presentaciones")
public class Presentacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfume_id", nullable = false)
    private Perfume perfume;

    @NotNull(message = "Elegí un tipo")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPresentacion tipo;

    @NotNull(message = "Los mililitros son obligatorios")
    @Positive(message = "Los mililitros deben ser mayores a 0")
    @Column(nullable = false)
    private Integer mililitros;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    @Digits(integer = 8, fraction = 2, message = "Precio inválido (máximo 8 dígitos y 2 decimales)")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean activo = true;

    public Presentacion() {
    }

    public Long getId() {
        return id;
    }

    public Perfume getPerfume() {
        return perfume;
    }

    public TipoPresentacion getTipo() {
        return tipo;
    }

    public Integer getMililitros() {
        return mililitros;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPerfume(Perfume perfume) {
        this.perfume = perfume;
    }

    public void setTipo(TipoPresentacion tipo) {
        this.tipo = tipo;
    }

    public void setMililitros(Integer mililitros) {
        this.mililitros = mililitros;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

}