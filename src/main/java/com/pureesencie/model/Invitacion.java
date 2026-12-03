package com.pureesencie.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "invitaciones")
public class Invitacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false)
    private LocalDateTime expiraEn;

    protected Invitacion() {
    }

    public Invitacion(String nombre, String email) {
        this.nombre = nombre;
        this.email = email.trim().toLowerCase();
    }

    public void renovar(String tokenHash, LocalDateTime expiraEn) {
        this.tokenHash = tokenHash;
        this.expiraEn = expiraEn;
    }

    public boolean estaVigente() {
        return LocalDateTime.now().isBefore(expiraEn);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getExpiraEn() {
        return expiraEn;
    }
}