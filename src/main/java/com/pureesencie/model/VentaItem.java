package com.pureesencie.model;

import java.math.BigDecimal;

import jakarta.persistence.*;

@Entity
@Table(name = "venta_items")
public class VentaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id", nullable = false)
    private Venta venta;

    @ManyToOne
    @JoinColumn(name = "presentacion_id", nullable = false)
    private Presentacion presentacion;

    // ===== "Foto" del producto al momento de la venta =====
    @Column(nullable = false)
    private String perfumeNombre;

    @Column(nullable = false)
    private String marcaNombre;

    @Column(nullable = false)
    private Integer mililitros;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPresentacion tipo;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    public VentaItem() {
    }

    public VentaItem(Presentacion presentacion, int cantidad, BigDecimal precioUnitario) {
        this.presentacion = presentacion;
        this.perfumeNombre = presentacion.getPerfume().getNombre();
        this.marcaNombre = presentacion.getPerfume().getMarca().getNombre();
        this.mililitros = presentacion.getMililitros();
        this.tipo = presentacion.getTipo();
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public Long getId() { return id; }
    public Venta getVenta() { return venta; }
    public void setVenta(Venta venta) { this.venta = venta; }
    public Presentacion getPresentacion() { return presentacion; }
    public String getPerfumeNombre() { return perfumeNombre; }
    public String getMarcaNombre() { return marcaNombre; }
    public Integer getMililitros() { return mililitros; }
    public TipoPresentacion getTipo() { return tipo; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
}