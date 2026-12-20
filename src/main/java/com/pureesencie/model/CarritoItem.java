package com.pureesencie.model;

import jakarta.persistence.*;

@Entity
@Table(name = "carrito_items", uniqueConstraints = @UniqueConstraint(columnNames = { "cliente_id", "presentacion_id" }))
public class CarritoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    /** Solo el id: si la presentación se borra, el carrito no lo impide */
    @Column(name = "presentacion_id", nullable = false)
    private Long presentacionId;

    @Column(nullable = false)
    private int cantidad;

    protected CarritoItem() {
    }

    public CarritoItem(Cliente cliente, Long presentacionId, int cantidad) {
        this.cliente = cliente;
        this.presentacionId = presentacionId;
        this.cantidad = cantidad;
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Long getPresentacionId() {
        return presentacionId;
    }

    public int getCantidad() {
        return cantidad;
    }
}