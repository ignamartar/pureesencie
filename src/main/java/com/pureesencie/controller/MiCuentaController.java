package com.pureesencie.controller;

import java.util.Objects;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.config.SecurityConfig;
import com.pureesencie.dto.CambioContraseniaClienteForm;
import com.pureesencie.dto.DatosClienteForm;
import com.pureesencie.dto.DireccionForm;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.model.Cliente;
import com.pureesencie.service.ClienteService;
import com.pureesencie.service.ClienteUserDetails;
import com.pureesencie.service.PedidoService;
import com.pureesencie.util.Uruguay;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/mi-cuenta")
public class MiCuentaController {

    private static final String VISTA = "cuenta/mi-cuenta";

    private final ClienteService clienteService;
    private final PedidoService pedidoService;

    public MiCuentaController(ClienteService clienteService, PedidoService pedidoService) {
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String miCuenta(Authentication authentication, Model model) {
        prepararModelo(model, clienteService.buscarPorEmail(authentication.getName()));
        return VISTA;
    }

    @PostMapping("/datos")
    public String guardarDatos(@Valid @ModelAttribute("datosForm") DatosClienteForm form,
            BindingResult result,
            Authentication authentication,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepararModelo(model, clienteService.buscarPorEmail(authentication.getName()));
            return VISTA;
        }
        Cliente cliente = clienteService.actualizarDatos(authentication.getName(), form);
        actualizarSesion(cliente, request);
        redirect.addFlashAttribute("aviso", "Tus datos se guardaron");
        return "redirect:/mi-cuenta";
    }

    @PostMapping("/direccion")
    public String guardarDireccion(@Valid @ModelAttribute("direccionForm") DireccionForm form,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepararModelo(model, clienteService.buscarPorEmail(authentication.getName()));
            return VISTA;
        }
        clienteService.actualizarDireccion(authentication.getName(), form);
        redirect.addFlashAttribute("aviso", "Tu dirección se guardó");
        return "redirect:/mi-cuenta";
    }

    @PostMapping("/contrasenia")
    public String cambiarContrasenia(@Valid @ModelAttribute("contraseniaForm") CambioContraseniaClienteForm form,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect) {
        if (!Objects.equals(form.getNueva(), form.getRepetir())) {
            result.rejectValue("repetir", "distintas", "Las contraseñas no coinciden");
        }
        if (!result.hasErrors()) {
            try {
                clienteService.cambiarContrasenia(authentication.getName(), form.getActual(), form.getNueva());
                redirect.addFlashAttribute("aviso", "Tu contraseña se cambió");
                return "redirect:/mi-cuenta";
            } catch (OperacionNoPermitidaException e) {
                result.rejectValue("actual", "incorrecta", e.getMessage());
            }
        }
        prepararModelo(model, clienteService.buscarPorEmail(authentication.getName()));
        return VISTA;
    }

    @PostMapping("/eliminar")
    public String eliminarCuenta(@RequestParam(required = false) String contrasenia,
            Authentication authentication,
            HttpServletRequest request,
            RedirectAttributes redirect) {
        try {
            clienteService.eliminarCuenta(authentication.getName(), contrasenia);
        } catch (OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
            return "redirect:/mi-cuenta#eliminar";
        }
        // Cerrar la sesión del cliente (sin tocar el carrito ni la sesión del panel)
        SecurityContextHolder.clearContext();
        request.getSession().removeAttribute(SecurityConfig.SESION_CLIENTE);
        return "redirect:/ingresar?cuentaEliminada";
    }

    // ===== Auxiliares =====

    /**
     * Carga lo que necesita la página, sin pisar el formulario que volvió con
     * errores
     */
    private void prepararModelo(Model model, Cliente cliente) {
        model.addAttribute("cliente", cliente);
        model.addAttribute("compras", pedidoService.deCliente(cliente));
        model.addAttribute("departamentos", Uruguay.DEPARTAMENTOS);
        if (!model.containsAttribute("datosForm")) {
            model.addAttribute("datosForm", DatosClienteForm.desde(cliente));
        }
        if (!model.containsAttribute("direccionForm")) {
            model.addAttribute("direccionForm", DireccionForm.desde(cliente));
        }
        if (!model.containsAttribute("contraseniaForm")) {
            model.addAttribute("contraseniaForm", new CambioContraseniaClienteForm());
        }
    }

    /**
     * Refresca el cliente guardado en la sesión, para que el header muestre el
     * nombre nuevo
     */
    private void actualizarSesion(Cliente cliente, HttpServletRequest request) {
        ClienteUserDetails detalles = new ClienteUserDetails(cliente);
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(detalles, null, detalles.getAuthorities()));
        SecurityContextHolder.setContext(contexto);
        request.getSession().setAttribute(SecurityConfig.SESION_CLIENTE, contexto);
    }
}