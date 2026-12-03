package com.pureesencie.model;

import jakarta.persistence.*;

@Entity
@Table(name = "imagenes_perfume")
public class ImagenPerfume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfume_id", nullable = false)
    private Perfume perfume;

    @Column(nullable = false)
    private String nombreArchivo;

    @Column(nullable = false)
    private int orden;

    public ImagenPerfume() {
    }

    public ImagenPerfume(String nombreArchivo, int orden) {
        this.nombreArchivo = nombreArchivo;
        this.orden = orden;
    }

    public Long getId() {
        return id;
    }

    public Perfume getPerfume() {
        return perfume;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public int getOrden() {
        return orden;
    }

    public void setPerfume(Perfume perfume) {
        this.perfume = perfume;
    }

    public void setOrden(int orden) {
        this.orden = orden;
    }
}