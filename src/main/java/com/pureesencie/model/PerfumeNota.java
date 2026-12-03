package com.pureesencie.model;

import jakarta.persistence.*;

@Entity
@Table(name = "perfume_notas", uniqueConstraints = @UniqueConstraint(columnNames = { "perfume_id", "nota_id", "capa"}))
public class PerfumeNota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfume_id", nullable = false)
    private Perfume perfume;

    @ManyToOne
    @JoinColumn(name = "nota_id", nullable = false)
    private Nota nota;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CapaOlfativa capa;

    public PerfumeNota() {
    }

    public PerfumeNota(Nota nota, CapaOlfativa capa) {
        this.nota = nota;
        this.capa = capa;
    }

    public Long getId() {
        return id;
    }

    public Perfume getPerfume() {
        return perfume;
    }

    public Nota getNota() {
        return nota;
    }

    public CapaOlfativa getCapa() {
        return capa;
    }

    public void setPerfume(Perfume perfume) {
        this.perfume = perfume;
    }
}