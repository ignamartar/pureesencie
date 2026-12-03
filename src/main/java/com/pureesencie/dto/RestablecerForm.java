package com.pureesencie.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RestablecerForm {

    @NotBlank
    private String token;

    @NotBlank(message = "Ingresá la nueva contraseña")
    @Size(min = 8, max = 72, message = "La nueva contraseña tiene que tener entre 8 y 72 caracteres")
    private String nueva;

    @NotBlank(message = "Repetí la nueva contraseña")
    private String repetir;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNueva() {
        return nueva;
    }

    public void setNueva(String nueva) {
        this.nueva = nueva;
    }

    public String getRepetir() {
        return repetir;
    }

    public void setRepetir(String repetir) {
        this.repetir = repetir;
    }
}