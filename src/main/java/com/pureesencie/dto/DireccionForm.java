package com.pureesencie.dto;

import com.pureesencie.model.Cliente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DireccionForm {

    @NotBlank(message = "Ingresá la calle")
    @Size(max = 120, message = "Máximo 120 caracteres")
    private String calle;

    @NotBlank(message = "Ingresá el número")
    @Size(max = 20, message = "Máximo 20 caracteres")
    private String numeroPuerta;

    @Size(max = 30, message = "Máximo 30 caracteres")
    private String apartamento;

    @NotBlank(message = "Ingresá la localidad o barrio")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String localidad;

    @NotBlank(message = "Elegí el departamento")
    @Size(max = 40)
    private String departamento;

    @Size(max = 300, message = "Máximo 300 caracteres")
    private String indicaciones;

    public static DireccionForm desde(Cliente cliente) {
        DireccionForm form = new DireccionForm();
        form.calle = cliente.getCalle();
        form.numeroPuerta = cliente.getNumeroPuerta();
        form.apartamento = cliente.getApartamento();
        form.localidad = cliente.getLocalidad();
        form.departamento = cliente.getDepartamento();
        form.indicaciones = cliente.getIndicaciones();
        return form;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getNumeroPuerta() {
        return numeroPuerta;
    }

    public void setNumeroPuerta(String numeroPuerta) {
        this.numeroPuerta = numeroPuerta;
    }

    public String getApartamento() {
        return apartamento;
    }

    public void setApartamento(String apartamento) {
        this.apartamento = apartamento;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public void setIndicaciones(String indicaciones) {
        this.indicaciones = indicaciones;
    }
}