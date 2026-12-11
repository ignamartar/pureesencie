package com.pureesencie.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String apellido;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false, length = 60)
    private String contrasenia;

    @Column(nullable = false)
    private boolean verificado = false;

    @Column(length = 64, unique = true)
    private String verificacionHash;

    private LocalDateTime verificacionExpiraEn;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;

    protected Cliente() {
    }

    public Cliente(String nombre, String apellido, String email, String contraseniaHash) {
        actualizarRegistro(nombre, apellido, contraseniaHash);
        this.email = email.trim().toLowerCase();
        this.fechaRegistro = LocalDateTime.now();
    }

    // ===== Comportamiento =====

    /** Si se registra de nuevo sin haber verificado, se actualizan sus datos */
    public void actualizarRegistro(String nombre, String apellido, String contraseniaHash) {
        this.nombre = nombre.trim();
        this.apellido = apellido.trim();
        this.contrasenia = contraseniaHash;
    }

    public void nuevaVerificacion(String hash, LocalDateTime expiraEn) {
        this.verificacionHash = hash;
        this.verificacionExpiraEn = expiraEn;
    }

    public boolean verificacionVigente() {
        return verificacionExpiraEn != null && verificacionExpiraEn.isAfter(LocalDateTime.now());
    }

    public void marcarVerificado() {
        this.verificado = true;
        this.verificacionHash = null;
        this.verificacionExpiraEn = null;
    }

    // ===== Getters =====

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getEmail() {
        return email;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public boolean isVerificado() {
        return verificado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}