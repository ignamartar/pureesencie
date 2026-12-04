package com.pureesencie.controller;

import java.util.List;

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
import com.pureesencie.model.MedioPago;
import com.pureesencie.model.Pedido;
import com.pureesencie.model.TipoEntrega;
import com.pureesencie.service.AvisosPedidoService;
import com.pureesencie.service.CarritoService;
import com.pureesencie.service.ConfiguracionService;
import com.pureesencie.service.EnvioService;
import com.pureesencie.service.PedidoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private static final List<String> DEPARTAMENTOS = List.of(
            "Artigas", "Canelones", "Cerro Largo", "Colonia", "Durazno", "Flores", "Florida",
            "Lavalleja", "Maldonado", "Montevideo", "Paysandú", "Río Negro", "Rivera", "Rocha",
            "Salto", "San José", "Soriano", "Tacuarembó", "Treinta y Tres");

    private final CarritoService carritoService;
    private final PedidoService pedidoService;
    private final EnvioService envioService;
    private final ConfiguracionService configuracionService;
    private final AvisosPedidoService avisosPedido;

    public CheckoutController(CarritoService carritoService, PedidoService pedidoService,
            EnvioService envioService, ConfiguracionService configuracionService, AvisosPedidoService avisosPedido) {
        this.carritoService = carritoService;
        this.pedidoService = pedidoService;
        this.envioService = envioService;
        this.configuracionService = configuracionService;
        this.avisosPedido = avisosPedido;
    }

    @ModelAttribute("departamentos")
    public List<String> departamentos() {
        return DEPARTAMENTOS;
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
    public String ver(Model model) {
        ResumenCarrito carrito = carritoService.resumen();
        if (carrito.estaVacio()) {
            return "redirect:/carrito";
        }
        CheckoutForm form = new CheckoutForm();
        form.setEntrega(TipoEntrega.RETIRO);
        form.setMedioPago(MedioPago.TRANSFERENCIA);
        form.setDepartamento("Montevideo");

        model.addAttribute("form", form);
        prepararModelo(carrito, model);
        return "checkout";
    }

    @PostMapping
    public String confirmar(@Valid @ModelAttribute("form") CheckoutForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        ResumenCarrito carrito = carritoService.resumen();
        if (carrito.estaVacio()) {
            return "redirect:/carrito";
        }

        validarEntregaYPago(form, result);
        if (result.hasErrors()) {
            prepararModelo(carrito, model);
            return "checkout";
        }

        Pedido pedido = pedidoService.crear(form);
        avisosPedido.pedidoNuevo(pedido);
        redirect.addFlashAttribute("pedidoNuevo", true);
        return "redirect:/pedido/" + pedido.getCodigo();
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
        if (vacio(form.getDepartamento()) || !DEPARTAMENTOS.contains(form.getDepartamento())) {
            result.rejectValue("departamento", "requerido", "Elegí el departamento");
        }
        if (form.getMedioPago() == MedioPago.EFECTIVO) {
            result.rejectValue("medioPago", "invalido", "El pago en efectivo es solo para retiro en el local");
        }
    }

    private void prepararModelo(ResumenCarrito carrito, Model model) {
        model.addAttribute("carrito", carrito);
        model.addAttribute("costoEnvio",
                envioService.calcular(carrito, TipoEntrega.ENVIO, configuracionService.obtener()));
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}