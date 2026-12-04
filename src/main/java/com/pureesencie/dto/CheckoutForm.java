package com.pureesencie.dto;

import com.pureesencie.model.MedioPago;
import com.pureesencie.model.TipoEntrega;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CheckoutForm {

    @NotBlank(message = "Ingresá tu nombre")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String nombre;

    @NotBlank(message = "Ingresá tu apellido")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String apellido;

    @NotBlank(message = "Ingresá tu mail")
    @Email(message = "El mail no es válido")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String email;

    @NotBlank(message = "Ingresá tu teléfono")
    @Pattern(regexp = "^[0-9 +]{8,20}$", message = "Ingresá un teléfono válido (solo números)")
    private String telefono;

    @NotNull(message = "Elegí cómo recibir tu pedido")
    private TipoEntrega entrega;

    @Size(max = 120)
    private String calle;
    @Size(max = 20)
    private String numeroPuerta;
    @Size(max = 30)
    private String apartamento;
    @Size(max = 80)
    private String localidad;
    @Size(max = 40)
    private String departamento;
    @Size(max = 300, message = "Máximo 300 caracteres")
    private String indicaciones;

    @NotNull(message = "Elegí cómo pagar")
    private MedioPago medioPago;

    @Size(max = 500, message = "Máximo 500 caracteres")
    private String nota;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public TipoEntrega getEntrega() {
        return entrega;
    }

    public void setEntrega(TipoEntrega entrega) {
        this.entrega = entrega;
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

    public MedioPago getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(MedioPago medioPago) {
        this.medioPago = medioPago;
    }

    public String getNota() {
        return nota;
    }

    public void setNota(String nota) {
        this.nota = nota;
    }
}