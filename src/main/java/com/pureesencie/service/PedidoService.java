package com.pureesencie.service;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.pureesencie.dto.CheckoutForm;
import com.pureesencie.dto.LineaCarrito;
import com.pureesencie.dto.ResumenCarrito;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.exception.PedidoNoEncontradoException;
import com.pureesencie.exception.ProductoNoDisponibleException;
import com.pureesencie.model.Cliente;
import com.pureesencie.model.ConfiguracionTienda;
import com.pureesencie.model.EstadoPedido;
import com.pureesencie.model.MedioPago;
import com.pureesencie.model.Pedido;
import com.pureesencie.model.PedidoItem;
import com.pureesencie.model.TipoEntrega;
import com.pureesencie.repository.PedidoRepository;
import com.pureesencie.repository.PresentacionRepository;

@Service
@Transactional
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PresentacionRepository presentacionRepository;
    private final CarritoService carritoService;
    private final EnvioService envioService;
    private final ConfiguracionService configuracionService;
    private final AlmacenamientoComprobantesService comprobantes;
    private final VentaService ventaService;

    public PedidoService(PedidoRepository pedidoRepository,
            PresentacionRepository presentacionRepository,
            CarritoService carritoService,
            EnvioService envioService,
            ConfiguracionService configuracionService, AlmacenamientoComprobantesService comprobantes,
            VentaService ventaService) {
        this.pedidoRepository = pedidoRepository;
        this.presentacionRepository = presentacionRepository;
        this.carritoService = carritoService;
        this.envioService = envioService;
        this.configuracionService = configuracionService;
        this.comprobantes = comprobantes;
        this.ventaService = ventaService;
    }

    public Pedido crear(CheckoutForm form, Cliente cliente) {
        ResumenCarrito carrito = carritoService.resumen();
        if (carrito.estaVacio()) {
            throw new ProductoNoDisponibleException();
        }
        ConfiguracionTienda tienda = configuracionService.obtener();

        Pedido pedido = Pedido.nuevo();
        if (cliente != null) {
            pedido.vincularCliente(cliente);
        }
        pedido.setCliente(limpiar(form.getNombre()), limpiar(form.getApellido()),
                form.getEmail().trim().toLowerCase(), limpiar(form.getTelefono()));

        if (form.getEntrega() == TipoEntrega.ENVIO) {
            pedido.entregarPorEnvio(limpiar(form.getCalle()), limpiar(form.getNumeroPuerta()),
                    limpiar(form.getApartamento()), limpiar(form.getLocalidad()),
                    limpiar(form.getDepartamento()), limpiar(form.getIndicaciones()));
        } else {
            pedido.entregarPorRetiro();
        }
        pedido.setMedioPago(form.getMedioPago());
        pedido.setNotaCliente(limpiar(form.getNota()));

        for (LineaCarrito linea : carrito.lineas()) {
            pedido.agregarItem(new PedidoItem(
                    presentacionRepository.getReferenceById(linea.presentacionId()),
                    linea.perfumeNombre(), linea.marcaNombre(), linea.tipo(),
                    linea.mililitros(), linea.cantidad(), linea.precioUnitario()));
        }

        pedido.calcularTotales(carrito.total(), envioService.calcular(carrito, form.getEntrega(), tienda));
        pedidoRepository.save(pedido);
        carritoService.vaciar();
        return pedido;
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorCodigo(String codigo) {
        return pedidoRepository.findByCodigo(codigo)
                .orElseThrow(PedidoNoEncontradoException::new);
    }

    @Transactional(readOnly = true)
    public List<Pedido> deCliente(Cliente cliente) {
        return pedidoRepository.findByClienteOrderByFechaDesc(cliente);
    }

    public Pedido informarPago(String codigo, MultipartFile archivo) {
        Pedido pedido = buscarPorCodigo(codigo);
        if (!pedido.esperaTransferencia()) {
            throw new OperacionNoPermitidaException("Este pedido ya no está esperando un pago");
        }
        String nombreArchivo = comprobantes.guardar(archivo);
        pedido.informarPago(nombreArchivo);
        return pedido;
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    // ===== Panel =====
    @Transactional(readOnly = true)
    public List<Pedido> buscar(EstadoPedido estado, String texto) {
        String limpio = texto == null ? "" : texto.trim().toLowerCase();

        // Solo un número (ej: "4" o "#4") → buscar por N.º de pedido
        if (limpio.matches("#?\\d{1,18}")) {
            Long id = Long.valueOf(limpio.replace("#", ""));
            return pedidoRepository.findById(id)
                    .filter(p -> estado == null || p.getEstado() == estado)
                    .map(List::of)
                    .orElse(List.of());
        }

        Collection<EstadoPedido> estados = estado == null
                ? EnumSet.allOf(EstadoPedido.class)
                : EnumSet.of(estado);
        return pedidoRepository.buscar(estados, limpio, "%" + limpio + "%");
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id).orElseThrow(PedidoNoEncontradoException::new);
    }

    public Pedido cambiarEstado(Long id, EstadoPedido nuevo) {
        Pedido pedido = buscarPorId(id);
        pedido.cambiarEstado(nuevo);
        ventaService.sincronizarConPedido(pedido);
        return pedido;
    }

    @Transactional(readOnly = true)
    public long contarPorAtender() {
        return pedidoRepository.contarPorAtender(
                EnumSet.of(EstadoPedido.PAGO_INFORMADO, EstadoPedido.PAGADO, EstadoPedido.EN_PREPARACION),
                EstadoPedido.PENDIENTE_PAGO,
                MedioPago.EFECTIVO);
    }
}