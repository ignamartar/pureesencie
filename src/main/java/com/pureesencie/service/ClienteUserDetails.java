package com.pureesencie.service;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import com.pureesencie.model.Cliente;

/** El cliente logueado: lo que Spring Security guarda en la sesión */
public class ClienteUserDetails extends User {

    private final String nombre;

    public ClienteUserDetails(Cliente cliente) {
        super(cliente.getEmail(),
                cliente.getContrasenia(),
                cliente.isVerificado(), // enabled: si no verificó, no puede ingresar
                true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_CLIENTE")));
        this.nombre = cliente.getNombre();
    }

    public String getNombre() {
        return nombre;
    }
}