package com.pureesencie.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.pureesencie.dto.ResumenCarrito;
import com.pureesencie.model.ConfiguracionTienda;
import com.pureesencie.model.TipoEntrega;

@Service
public class EnvioService {

    public BigDecimal calcular(ResumenCarrito carrito, TipoEntrega entrega, ConfiguracionTienda tienda) {
        if (entrega != TipoEntrega.ENVIO) {
            return BigDecimal.ZERO;
        }
        if (esGratis(carrito, tienda)) {
            return BigDecimal.ZERO;
        }
        return tienda.getCostoEnvio() == null ? BigDecimal.ZERO : tienda.getCostoEnvio();
    }

    public boolean esGratis(ResumenCarrito carrito, ConfiguracionTienda tienda) {
        BigDecimal minimo = tienda.getEnvioGratisDesde();
        if (minimo == null) {
            return false;
        }
        BigDecimal base = tienda.isEnvioGratisSoloDecants() ? carrito.totalDecants() : carrito.total();
        return base.compareTo(minimo) >= 0;
    }
}