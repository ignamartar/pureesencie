package com.pureesencie.config;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.pureesencie.model.ConfiguracionTienda;
import com.pureesencie.service.Carrito;
import com.pureesencie.service.ClienteUserDetails;
import com.pureesencie.service.ConfiguracionService;
import com.pureesencie.service.PedidoService;

@ControllerAdvice
public class DatosGlobales {

    private final ConfiguracionService configuracionService;
    private final Carrito carrito;
    private final PedidoService pedidoService;

    public DatosGlobales(ConfiguracionService configuracionService, Carrito carrito, PedidoService pedidoService) {
        this.configuracionService = configuracionService;
        this.carrito = carrito;
        this.pedidoService = pedidoService;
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

    @ModelAttribute("pedidosPorAtender")
    public long pedidosPorAtender(Authentication authentication) {
        boolean esAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(rol -> rol.getAuthority().equals("ROLE_ADMIN"));
        return esAdmin ? pedidoService.contarPorAtender() : 0;
    }

    @ModelAttribute("clienteNombre")
    public String clienteNombre(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof ClienteUserDetails cliente) {
            return cliente.getNombre();
        }
        return null;
    }
}