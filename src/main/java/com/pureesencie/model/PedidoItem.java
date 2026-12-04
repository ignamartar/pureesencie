package com.pureesencie.model;

import java.math.BigDecimal;

import jakarta.persistence.*;

@Entity
@Table(name = "pedido_items")
public class PedidoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "presentacion_id")
    private Presentacion presentacion;

    @Column(nullable = false, length = 160)
    private String perfumeNombre;

    @Column(nullable = false, length = 100)
    private String marcaNombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPresentacion tipo;

    @Column(nullable = false)
    private int mililitros;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    protected PedidoItem() {
    }

    public PedidoItem(Presentacion presentacion, String perfumeNombre, String marcaNombre,
            TipoPresentacion tipo, int mililitros, int cantidad, BigDecimal precioUnitario) {
        this.presentacion = presentacion;
        this.perfumeNombre = perfumeNombre;
        this.marcaNombre = marcaNombre;
        this.tipo = tipo;
        this.mililitros = mililitros;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public boolean esDecant() {
        return tipo == TipoPresentacion.DECANT;
    }

    void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Long getId() {
        return id;
    }

    public Presentacion getPresentacion() {
        return presentacion;
    }

    public String getPerfumeNombre() {
        return perfumeNombre;
    }

    public String getMarcaNombre() {
        return marcaNombre;
    }

    public TipoPresentacion getTipo() {
        return tipo;
    }

    public int getMililitros() {
        return mililitros;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }
}