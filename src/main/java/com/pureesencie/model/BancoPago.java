package com.pureesencie.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "bancos_pago")
public class BancoPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60, message = "Máximo 60 caracteres")
    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @NotBlank(message = "El link es obligatorio")
    @Pattern(regexp = "https://.+", message = "Tiene que empezar con https://")
    @Size(max = 255, message = "Máximo 255 caracteres")
    @Column(nullable = false)
    private String link;

    @Column(nullable = false)
    private boolean activo = true;

    public BancoPago() {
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

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}