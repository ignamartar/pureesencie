package com.pureesencie.controller;

import java.security.Principal;

import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.dto.CambioContraseniaForm;
import com.pureesencie.exception.ContraseniaIncorrectaException;
import com.pureesencie.service.EmailService;
import com.pureesencie.service.UsuarioService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/cuenta")
public class AdminCuentaController {

    private final UsuarioService usuarioService;
    private final EmailService emailService;

    public AdminCuentaController(UsuarioService usuarioService, EmailService emailService) {
        this.usuarioService = usuarioService;
        this.emailService = emailService;
    }

    @GetMapping
    public String ver(Principal principal, Model model) {
        model.addAttribute("usuario", usuarioService.buscarPorEmail(principal.getName()));
        model.addAttribute("form", new CambioContraseniaForm());
        return "admin/cuenta";
    }

    @PostMapping("/contrasenia")
    public String cambiarContrasenia(@Valid @ModelAttribute("form") CambioContraseniaForm form,
            BindingResult result,
            Principal principal,
            Model model,
            RedirectAttributes redirect) {
        if (!result.hasFieldErrors("nueva") && !form.getNueva().equals(form.getRepetir())) {
            result.rejectValue("repetir", "noCoincide", "Las contraseñas no coinciden");
        }

        if (!result.hasErrors()) {
            try {
                usuarioService.cambiarContrasenia(principal.getName(), form.getActual(), form.getNueva());
                redirect.addFlashAttribute("exito", "Contraseña actualizada");
                return "redirect:/admin/cuenta";
            } catch (ContraseniaIncorrectaException e) {
                result.rejectValue("actual", "incorrecta", e.getMessage());
            }
        }

        model.addAttribute("usuario", usuarioService.buscarPorEmail(principal.getName()));
        return "admin/cuenta";
    }

    @PostMapping("/mail-prueba")
    public String mailPrueba(Principal principal, RedirectAttributes redirect) {
        try {
            emailService.enviar(principal.getName(),
                    "Mail de prueba - Pure Esencie",
                    "Si estás leyendo esto, los mails de la tienda funcionan.");
            redirect.addFlashAttribute("exito", "Mail enviado a " + principal.getName());
        } catch (MailException e) {
            redirect.addFlashAttribute("errorEliminar", "No se pudo enviar el mail: " + e.getMessage());
        }
        return "redirect:/admin/cuenta";
    }

    @PostMapping("/nombre")
    public String cambiarNombre(@RequestParam String nombre, Principal principal, RedirectAttributes redirect) {
        if (nombre.isBlank() || nombre.trim().length() > 100) {
            redirect.addFlashAttribute("errorEliminar", "El nombre no puede estar vacío ni pasar de 100 caracteres");
        } else {
            usuarioService.cambiarNombre(principal.getName(), nombre);
            redirect.addFlashAttribute("exito", "Nombre actualizado");
        }
        return "redirect:/admin/cuenta";
    }
}