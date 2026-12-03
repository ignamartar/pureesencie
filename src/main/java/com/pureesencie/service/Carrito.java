package com.pureesencie.service;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Component
@SessionScope
public class Carrito implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int MAXIMO_POR_PRODUCTO = 20;

    private final Map<Long, Integer> items = new LinkedHashMap<>();

    public void agregar(Long presentacionId, int cantidad) {
        int nueva = items.getOrDefault(presentacionId, 0) + cantidad;
        items.put(presentacionId, Math.min(nueva, MAXIMO_POR_PRODUCTO));
    }

    public void cambiarCantidad(Long presentacionId, int cantidad) {
        if (!items.containsKey(presentacionId)) {
            return;
        }
        if (cantidad <= 0) {
            items.remove(presentacionId);
        } else {
            items.put(presentacionId, Math.min(cantidad, MAXIMO_POR_PRODUCTO));
        }
    }

    public void quitar(Long presentacionId) {
        items.remove(presentacionId);
    }

    public void vaciar() {
        items.clear();
    }

    public Map<Long, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }

    public int getCantidadTotal() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }
}