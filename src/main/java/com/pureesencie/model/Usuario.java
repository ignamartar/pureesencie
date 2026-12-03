package com.pureesencie.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String contrasenia;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean propietario = false;

    public Usuario() {
    }

    public Usuario(String nombre, String email, String contraseniaHasheada) {
        this.nombre = nombre;
        this.email = email.trim().toLowerCase();
        this.contrasenia = contraseniaHasheada;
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

    public String getContrasenia() {
        return contrasenia;
    }

    public void setContrasenia(String contraseniaHasheada) {
        this.contrasenia = contraseniaHasheada;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean isPropietario() {
        return propietario;
    }

    public void marcarComoPropietario() {
        this.propietario = true;
    }
}