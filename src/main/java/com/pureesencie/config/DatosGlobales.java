package com.pureesencie.config;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.pureesencie.model.ConfiguracionTienda;
import com.pureesencie.service.Carrito;
import com.pureesencie.service.ConfiguracionService;

@ControllerAdvice
public class DatosGlobales {

    private final ConfiguracionService configuracionService;
    private final Carrito carrito;

    public DatosGlobales(ConfiguracionService configuracionService, Carrito carrito) {
        this.configuracionService = configuracionService;
        this.carrito = carrito;
    }

    @ModelAttribute("tienda")
    public ConfiguracionTienda tienda() {
        return configuracionService.obtener();
    }

    @ModelAttribute("esPropietario")
    public boolean esPropietario(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(permiso -> permiso.getAuthority().equals("ROLE_PROPIETARIO"));
    }

    @ModelAttribute("cantidadCarrito")
    public int cantidadCarrito() {
        return carrito.getCantidadTotal();
    }
}