package com.pureesencie.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.dto.FiltroVentas;
import com.pureesencie.dto.ItemVentaForm;
import com.pureesencie.dto.VentaForm;
import com.pureesencie.exception.VentaInvalidaException;
import com.pureesencie.model.Canal;
import com.pureesencie.model.Pedido;
import com.pureesencie.model.PedidoItem;
import com.pureesencie.model.Presentacion;
import com.pureesencie.model.Venta;
import com.pureesencie.model.VentaItem;
import com.pureesencie.repository.CanalRepository;
import com.pureesencie.repository.PresentacionRepository;
import com.pureesencie.repository.VentaRepository;
import com.pureesencie.repository.VentaSpecs;

@Service
@Transactional
public class VentaService {

    private final VentaRepository ventaRepository;
    private final CanalRepository canalRepository;
    private final PresentacionRepository presentacionRepository;

    public VentaService(VentaRepository ventaRepository,
            CanalRepository canalRepository,
            PresentacionRepository presentacionRepository) {
        this.ventaRepository = ventaRepository;
        this.canalRepository = canalRepository;
        this.presentacionRepository = presentacionRepository;
    }

    @Transactional(readOnly = true)
    public List<Venta> listar() {
        return ventaRepository.findAllByOrderByFechaDescIdDesc();
    }

    @Transactional(readOnly = true)
    public List<Venta> buscar(FiltroVentas filtro) {
        Specification<Venta> spec = VentaSpecs.todas();

        if (filtro.getDesde() != null) {
            spec = spec.and(VentaSpecs.desde(filtro.getDesde()));
        }
        if (filtro.getHasta() != null) {
            spec = spec.and(VentaSpecs.hasta(filtro.getHasta()));
        }
        if (filtro.getCanalId() != null) {
            spec = spec.and(VentaSpecs.deCanal(filtro.getCanalId()));
        }
        if (filtro.tieneTexto()) {
            String texto = filtro.getQ().trim();
            if (texto.matches("#?\\d+")) {
                Long id = Long.parseLong(texto.replace("#", ""));
                spec = spec.and(VentaSpecs.conId(id));
            } else {
                spec = spec.and(VentaSpecs.buscarTexto(texto));
            }
        }

        return ventaRepository.findAll(spec,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id")));
    }

    public Venta registrar(VentaForm form) {
        Canal canal = canalRepository.findById(form.getCanalId())
                .orElseThrow(() -> new VentaInvalidaException("El canal elegido no existe"));

        Venta venta = new Venta();
        venta.setFecha(form.getFecha());
        venta.setCanal(canal);
        venta.setComision(form.getComision());
        venta.setNota(form.getNota() == null || form.getNota().isBlank() ? null : form.getNota().trim());

        for (ItemVentaForm item : form.getItems()) {
            Presentacion presentacion = presentacionRepository.findById(item.getPresentacionId())
                    .orElseThrow(() -> new VentaInvalidaException("Uno de los productos elegidos no existe"));
            if (canal.isSistema()) {
                throw new VentaInvalidaException(
                        "Las ventas de \"" + canal.getNombre() + "\" se registran automáticamente");
            }
            venta.agregarItem(new VentaItem(presentacion, item.getCantidad(), item.getPrecioUnitario()));
        }

        if (venta.getComision().compareTo(venta.getSubtotal()) > 0) {
            throw new VentaInvalidaException("La comisión no puede ser mayor que el total de la venta");
        }

        return ventaRepository.save(venta);
    }

    public void eliminar(Long id) {
        ventaRepository.findById(id).ifPresent(venta -> {
            if (venta.getPedido() != null) {
                throw new VentaInvalidaException("Esta venta viene del pedido web #" + venta.getPedido().getId()
                        + ". Para quitarla, cancelá el pedido.");
            }
            ventaRepository.delete(venta);
        });
    }

    // ===== Pedidos web =====

    public void sincronizarConPedido(Pedido pedido) {
        Optional<Venta> existente = ventaRepository.findByPedido(pedido);

        if (pedido.estaCobrado() && existente.isEmpty()) {
            ventaRepository.save(ventaDesde(pedido));
        } else if (!pedido.estaCobrado() && existente.isPresent()) {
            ventaRepository.delete(existente.get());
        }
    }

    private Venta ventaDesde(Pedido pedido) {
        Canal canal = canalRepository.findFirstBySistemaTrue()
                .orElseThrow(() -> new IllegalStateException("No existe el canal de ventas de la web"));

        Venta venta = new Venta();
        venta.setFecha(LocalDate.now());
        venta.setCanal(canal);
        venta.setNota("Pedido web #" + pedido.getId());
        venta.setPedido(pedido);

        for (PedidoItem item : pedido.getItems()) {
            venta.agregarItem(new VentaItem(item.getPresentacion(), item.getCantidad(), item.getPrecioUnitario()));
        }
        return venta;
    }
}