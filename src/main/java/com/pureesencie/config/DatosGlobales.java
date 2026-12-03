package com.pureesencie.config;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.pureesencie.model.ConfiguracionTienda;
import com.pureesencie.service.ConfiguracionService;

@ControllerAdvice
public class DatosGlobales {

    private final ConfiguracionService configuracionService;

    public DatosGlobales(ConfiguracionService configuracionService) {
        this.configuracionService = configuracionService;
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
}