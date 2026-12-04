package com.pureesencie.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.dto.LineaCarrito;
import com.pureesencie.dto.ResumenCarrito;
import com.pureesencie.exception.ProductoNoDisponibleException;
import com.pureesencie.model.Perfume;
import com.pureesencie.model.Presentacion;
import com.pureesencie.repository.PresentacionRepository;

@Service
@Transactional(readOnly = true)
public class CarritoService {

    private final Carrito carrito;
    private final PresentacionRepository presentacionRepository;

    public CarritoService(Carrito carrito, PresentacionRepository presentacionRepository) {
        this.carrito = carrito;
        this.presentacionRepository = presentacionRepository;
    }

    public String agregar(Long presentacionId, int cantidad) {
        Presentacion presentacion = presentacionRepository.findById(presentacionId)
                .filter(this::estaDisponible)
                .orElseThrow(ProductoNoDisponibleException::new);
        carrito.agregar(presentacionId, Math.max(1, cantidad));
        return presentacion.getPerfume().getSlug();
    }

    public void cambiarCantidad(Long presentacionId, int cantidad) {
        carrito.cambiarCantidad(presentacionId, cantidad);
    }

    public void quitar(Long presentacionId) {
        carrito.quitar(presentacionId);
    }

    public void vaciar() {
        carrito.vaciar();
    }

    public ResumenCarrito resumen() {
        Map<Long, Integer> items = carrito.getItems();
        if (items.isEmpty()) {
            return new ResumenCarrito(List.of());
        }

        Map<Long, Presentacion> porId = presentacionRepository.findAllById(items.keySet()).stream()
                .collect(Collectors.toMap(Presentacion::getId, Function.identity()));

        List<LineaCarrito> lineas = new ArrayList<>();
        List<Long> noDisponibles = new ArrayList<>();

        items.forEach((id, cantidad) -> {
            Presentacion presentacion = porId.get(id);
            if (presentacion == null || !estaDisponible(presentacion)) {
                noDisponibles.add(id);
            } else {
                lineas.add(armarLinea(presentacion, cantidad));
            }
        });

        noDisponibles.forEach(carrito::quitar);
        return new ResumenCarrito(lineas);
    }

    private boolean estaDisponible(Presentacion presentacion) {
        return presentacion.isActivo() && presentacion.getPerfume().isActivo();
    }

    private LineaCarrito armarLinea(Presentacion presentacion, int cantidad) {
        Perfume perfume = presentacion.getPerfume();
        String imagen = perfume.getImagenes().isEmpty()
                ? null
                : perfume.getImagenes().get(0).getNombreArchivo();

        return new LineaCarrito(
                presentacion.getId(),
                perfume.getNombre(),
                perfume.getMarca().getNombre(),
                perfume.getSlug(),
                imagen,
                presentacion.getTipo(),
                presentacion.getMililitros(),
                presentacion.getPrecio(),
                cantidad);
    }
}