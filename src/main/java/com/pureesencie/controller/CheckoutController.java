package com.pureesencie.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.dto.CheckoutForm;
import com.pureesencie.dto.ResumenCarrito;
import com.pureesencie.model.Cliente;
import com.pureesencie.model.MedioPago;
import com.pureesencie.model.Pedido;
import com.pureesencie.model.TipoEntrega;
import com.pureesencie.service.AvisosPedidoService;
import com.pureesencie.service.CarritoService;
import com.pureesencie.service.ClienteService;
import com.pureesencie.service.ClienteUserDetails;
import com.pureesencie.service.ConfiguracionService;
import com.pureesencie.service.EnvioService;
import com.pureesencie.service.PedidoService;
import com.pureesencie.util.Uruguay;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CarritoService carritoService;
    private final PedidoService pedidoService;
    private final EnvioService envioService;
    private final ConfiguracionService configuracionService;
    private final AvisosPedidoService avisosPedido;
    private final ClienteService clienteService;

    public CheckoutController(CarritoService carritoService, PedidoService pedidoService,
            EnvioService envioService, ConfiguracionService configuracionService,
            AvisosPedidoService avisosPedido, ClienteService clienteService) {
        this.carritoService = carritoService;
        this.pedidoService = pedidoService;
        this.envioService = envioService;
        this.configuracionService = configuracionService;
        this.avisosPedido = avisosPedido;
        this.clienteService = clienteService;
    }

    @ModelAttribute("departamentos")
    public List<String> departamentos() {
        return Uruguay.DEPARTAMENTOS;
    }

    @ModelAttribute("entregas")
    public TipoEntrega[] entregas() {
        return TipoEntrega.values();
    }

    @ModelAttribute("mediosPago")
    public MedioPago[] mediosPago() {
        return MedioPago.values();
    }

    @GetMapping
    public String ver(Authentication authentication, Model model) {
        ResumenCarrito carrito = carritoService.resumen();
        if (carrito.estaVacio()) {
            return "redirect:/carrito";
        }
        CheckoutForm form = new CheckoutForm();
        form.setEntrega(TipoEntrega.RETIRO);
        form.setMedioPago(MedioPago.TRANSFERENCIA);
        form.setDepartamento("Montevideo");

        Cliente cliente = clienteLogueado(authentication);
        if (cliente != null) {
            completarConCliente(form, cliente);
        }

        model.addAttribute("form", form);
        prepararModelo(carrito, cliente, model);
        return "checkout";
    }

    @PostMapping
    public String confirmar(@Valid @ModelAttribute("form") CheckoutForm form,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect) {
        ResumenCarrito carrito = carritoService.resumen();
        if (carrito.estaVacio()) {
            return "redirect:/carrito";
        }

        Cliente cliente = clienteLogueado(authentication);
        if (cliente != null) {
            form.setEmail(cliente.getEmail()); // siempre el mail de la cuenta
        }

        validarEntregaYPago(form, result);
        if (result.hasErrors()) {
            prepararModelo(carrito, cliente, model);
            return "checkout";
        }

        Pedido pedido = pedidoService.crear(form, cliente);
        if (cliente != null) {
            clienteService.completarDesdeCompra(cliente.getEmail(), form);
        }
        avisosPedido.pedidoNuevo(pedido);
        redirect.addFlashAttribute("pedidoNuevo", true);
        return "redirect:/pedido/" + pedido.getCodigo();
    }

    // ===== Auxiliares =====

    private Cliente clienteLogueado(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof ClienteUserDetails) {
            return clienteService.buscarPorEmail(authentication.getName());
        }
        return null;
    }

    private void completarConCliente(CheckoutForm form, Cliente cliente) {
        form.setNombre(cliente.getNombre());
        form.setApellido(cliente.getApellido());
        form.setEmail(cliente.getEmail());
        form.setTelefono(cliente.getTelefono());
        if (cliente.tieneDireccion()) {
            form.setCalle(cliente.getCalle());
            form.setNumeroPuerta(cliente.getNumeroPuerta());
            form.setApartamento(cliente.getApartamento());
            form.setLocalidad(cliente.getLocalidad());
            form.setDepartamento(cliente.getDepartamento());
            form.setIndicaciones(cliente.getIndicaciones());
        }
    }

    private void validarEntregaYPago(CheckoutForm form, BindingResult result) {
        if (form.getEntrega() != TipoEntrega.ENVIO) {
            return;
        }
        if (vacio(form.getCalle())) {
            result.rejectValue("calle", "requerido", "Ingresá la calle");
        }
        if (vacio(form.getNumeroPuerta())) {
            result.rejectValue("numeroPuerta", "requerido", "Ingresá el número");
        }
        if (vacio(form.getLocalidad())) {
            result.rejectValue("localidad", "requerido", "Ingresá la localidad o barrio");
        }
        if (vacio(form.getDepartamento()) || !Uruguay.DEPARTAMENTOS.contains(form.getDepartamento())) {
            result.rejectValue("departamento", "requerido", "Elegí el departamento");
        }
        if (form.getMedioPago() == MedioPago.EFECTIVO) {
            result.rejectValue("medioPago", "invalido", "El pago en efectivo es solo para retiro en el local");
        }
    }

    private void prepararModelo(ResumenCarrito carrito, Cliente cliente, Model model) {
        model.addAttribute("carrito", carrito);
        model.addAttribute("costoEnvio",
                envioService.calcular(carrito, TipoEntrega.ENVIO, configuracionService.obtener()));
        model.addAttribute("clienteLogueado", cliente != null);
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}