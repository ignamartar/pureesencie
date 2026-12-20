package com.pureesencie.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.dto.LineaCarrito;
import com.pureesencie.dto.ResumenCarrito;
import com.pureesencie.exception.ProductoNoDisponibleException;
import com.pureesencie.model.CarritoItem;
import com.pureesencie.model.Perfume;
import com.pureesencie.model.Presentacion;
import com.pureesencie.repository.CarritoItemRepository;
import com.pureesencie.repository.ClienteRepository;
import com.pureesencie.repository.PresentacionRepository;

@Service
@Transactional(readOnly = true)
public class CarritoService {

    private final Carrito carrito;
    private final PresentacionRepository presentacionRepository;
    private final CarritoItemRepository carritoItemRepository;
    private final ClienteRepository clienteRepository;

    public CarritoService(Carrito carrito,
            PresentacionRepository presentacionRepository,
            CarritoItemRepository carritoItemRepository,
            ClienteRepository clienteRepository) {
        this.carrito = carrito;
        this.presentacionRepository = presentacionRepository;
        this.carritoItemRepository = carritoItemRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public String agregar(Long presentacionId, int cantidad) {
        Presentacion presentacion = presentacionRepository.findById(presentacionId)
                .filter(this::estaDisponible)
                .orElseThrow(ProductoNoDisponibleException::new);
        carrito.agregar(presentacionId, Math.max(1, cantidad));
        guardarSiHayCliente();
        return presentacion.getPerfume().getSlug();
    }

    @Transactional
    public void cambiarCantidad(Long presentacionId, int cantidad) {
        carrito.cambiarCantidad(presentacionId, cantidad);
        guardarSiHayCliente();
    }

    @Transactional
    public void quitar(Long presentacionId) {
        carrito.quitar(presentacionId);
        guardarSiHayCliente();
    }

    @Transactional
    public void vaciar() {
        carrito.vaciar();
        guardarSiHayCliente();
    }

    /**
     * Al ingresar: suma el carrito guardado al de la sesión y guarda el resultado
     */
    @Transactional
    public void alIngresar(String email) {
        carritoItemRepository.findByClienteEmail(email)
                .forEach(item -> carrito.agregar(item.getPresentacionId(), item.getCantidad()));
        guardar(email);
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

    // ===== Guardado en la base (solo clientes logueados) =====

    private void guardarSiHayCliente() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof ClienteUserDetails) {
            guardar(authentication.getName());
        }
    }

    /** Reemplaza lo guardado por el contenido actual del carrito */
    private void guardar(String email) {
        clienteRepository.findByEmail(email).ifPresent(cliente -> {
            carritoItemRepository.borrarDeCliente(cliente);
            carrito.getItems().forEach((presentacionId, cantidad) -> carritoItemRepository
                    .save(new CarritoItem(cliente, presentacionId, cantidad)));
        });
    }

    // ===== Auxiliares =====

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