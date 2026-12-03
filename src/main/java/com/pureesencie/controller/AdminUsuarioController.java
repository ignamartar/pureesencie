package com.pureesencie.controller;

import java.security.Principal;

import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.dto.InvitacionForm;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.service.InvitacionService;
import com.pureesencie.service.UsuarioService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioService usuarioService;
    private final InvitacionService invitacionService;

    public AdminUsuarioController(UsuarioService usuarioService, InvitacionService invitacionService) {
        this.usuarioService = usuarioService;
        this.invitacionService = invitacionService;
    }

    @GetMapping
    public String listar(Principal principal, Model model) {
        model.addAttribute("form", new InvitacionForm());
        prepararModelo(principal, model);
        return "admin/usuarios";
    }

    @PostMapping("/invitar")
    public String invitar(@Valid @ModelAttribute("form") InvitacionForm form,
            BindingResult result,
            Principal principal,
            Model model,
            RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                invitacionService.invitar(form.getNombre(), form.getEmail());
                redirect.addFlashAttribute("exito", "Invitación enviada a " + form.getEmail().trim());
                return "redirect:/admin/usuarios";
            } catch (OperacionNoPermitidaException e) {
                result.rejectValue("email", "duplicado", e.getMessage());
            } catch (MailException e) {
                redirect.addFlashAttribute("errorEliminar", "No se pudo enviar el mail: " + e.getMessage());
                return "redirect:/admin/usuarios";
            }
        }
        prepararModelo(principal, model);
        return "admin/usuarios";
    }

    @PostMapping("/{id}/cambiar-estado")
    public String cambiarEstado(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            usuarioService.cambiarActivo(id, principal.getName());
            redirect.addFlashAttribute("exito", "Estado del usuario actualizado");
        } catch (OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/invitaciones/{id}/reenviar")
    public String reenviar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            invitacionService.reenviar(id);
            redirect.addFlashAttribute("exito", "Invitación reenviada");
        } catch (OperacionNoPermitidaException | MailException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/invitaciones/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            invitacionService.cancelar(id);
            redirect.addFlashAttribute("exito", "Invitación cancelada");
        } catch (OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    private void prepararModelo(Principal principal, Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("invitaciones", invitacionService.listar());
        model.addAttribute("emailActual", principal.getName());
    }
}