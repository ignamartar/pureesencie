package com.pureesencie.dto;

import com.pureesencie.model.Cliente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class DatosClienteForm {

    @NotBlank(message = "Ingresá tu nombre")
    @Size(max = 60, message = "Máximo 60 caracteres")
    private String nombre;

    @NotBlank(message = "Ingresá tu apellido")
    @Size(max = 60, message = "Máximo 60 caracteres")
    private String apellido;

    @Pattern(regexp = "^$|^[0-9 +]{8,20}$", message = "Ingresá un teléfono válido (solo números)")
    private String telefono;

    public static DatosClienteForm desde(Cliente cliente) {
        DatosClienteForm form = new DatosClienteForm();
        form.nombre = cliente.getNombre();
        form.apellido = cliente.getApellido();
        form.telefono = cliente.getTelefono();
        return form;
    }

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

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}