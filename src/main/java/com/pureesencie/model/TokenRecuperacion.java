package com.pureesencie.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "tokens_recuperacion")
public class TokenRecuperacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime expiraEn;

    @Column(nullable = false)
    private boolean usado = false;

    protected TokenRecuperacion() {
    }

    public TokenRecuperacion(String tokenHash, Usuario usuario, LocalDateTime expiraEn) {
        this.tokenHash = tokenHash;
        this.usuario = usuario;
        this.expiraEn = expiraEn;
    }

    public boolean estaVigente() {
        return !usado && LocalDateTime.now().isBefore(expiraEn);
    }

    public void marcarUsado() {
        this.usado = true;
    }

    public Usuario getUsuario() {
        return usuario;
    }
}