package com.pureesencie.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.pureesencie.dto.CheckoutForm;
import com.pureesencie.dto.LineaCarrito;
import com.pureesencie.dto.ResumenCarrito;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.exception.PedidoNoEncontradoException;
import com.pureesencie.exception.ProductoNoDisponibleException;
import com.pureesencie.model.ConfiguracionTienda;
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

    public PedidoService(PedidoRepository pedidoRepository,
            PresentacionRepository presentacionRepository,
            CarritoService carritoService,
            EnvioService envioService,
            ConfiguracionService configuracionService, AlmacenamientoComprobantesService comprobantes) {
        this.pedidoRepository = pedidoRepository;
        this.presentacionRepository = presentacionRepository;
        this.carritoService = carritoService;
        this.envioService = envioService;
        this.configuracionService = configuracionService;
        this.comprobantes = comprobantes;
    }

    public Pedido crear(CheckoutForm form) {
        ResumenCarrito carrito = carritoService.resumen();
        if (carrito.estaVacio()) {
            throw new ProductoNoDisponibleException();
        }
        ConfiguracionTienda tienda = configuracionService.obtener();

        Pedido pedido = Pedido.nuevo();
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
}