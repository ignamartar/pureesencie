package com.pureesencie.model;

import java.math.BigDecimal;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "configuracion_tienda")
public class ConfiguracionTienda {

    @Id
    private Long id = 1L;

    // ===== Retiro =====
    @Size(max = 500, message = "Máximo 500 caracteres")
    @Column(length = 500)
    private String textoRetiro;

    // ===== Envíos =====
    @NotNull(message = "El costo de envío es obligatorio (poné 0 si es gratis)")
    @DecimalMin(value = "0", message = "No puede ser negativo")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal costoEnvio = BigDecimal.ZERO;

    @DecimalMin(value = "0", message = "No puede ser negativo")
    @Column(precision = 10, scale = 2)
    private BigDecimal envioGratisDesde;

    @Column(nullable = false)
    private boolean envioGratisSoloDecants = true;

    // ===== Contacto =====
    @Pattern(regexp = "^$|\\d{8,15}", message = "Solo números, con código de país. Ej: 59899123456")
    @Column(length = 20)
    private String whatsapp;

    @Email(message = "Mail inválido")
    @Size(max = 150, message = "Máximo 150 caracteres")
    @Column(length = 150)
    private String emailNotificaciones;

    @Pattern(regexp = "^$|[A-Za-z0-9._]{1,30}", message = "Solo el usuario, sin @ ni el link. Ej: pure_esencie")
    @Column(length = 30)
    private String instagram;

    public ConfiguracionTienda() {
    }

    // ===== Links armados =====
    public String getWhatsappLink() {
        return whatsapp == null ? null : "https://wa.me/" + whatsapp;
    }

    public String getInstagramLink() {
        return instagram == null ? null : "https://www.instagram.com/" + instagram + "/";
    }

    public Long getId() {
        return id;
    }

    public String getTextoRetiro() {
        return textoRetiro;
    }

    public void setTextoRetiro(String textoRetiro) {
        this.textoRetiro = textoRetiro;
    }

    public BigDecimal getCostoEnvio() {
        return costoEnvio;
    }

    public void setCostoEnvio(BigDecimal costoEnvio) {
        this.costoEnvio = costoEnvio;
    }

    public BigDecimal getEnvioGratisDesde() {
        return envioGratisDesde;
    }

    public void setEnvioGratisDesde(BigDecimal envioGratisDesde) {
        this.envioGratisDesde = envioGratisDesde;
    }

    public boolean isEnvioGratisSoloDecants() {
        return envioGratisSoloDecants;
    }

    public void setEnvioGratisSoloDecants(boolean envioGratisSoloDecants) {
        this.envioGratisSoloDecants = envioGratisSoloDecants;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    public String getEmailNotificaciones() {
        return emailNotificaciones;
    }

    public void setEmailNotificaciones(String emailNotificaciones) {
        this.emailNotificaciones = emailNotificaciones;
    }

    public String getInstagram() {
        return instagram;
    }

    public void setInstagram(String instagram) {
        this.instagram = instagram;
    }
}