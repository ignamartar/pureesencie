package com.pureesencie.controller;

import java.util.Objects;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pureesencie.dto.RegistroForm;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.service.ClienteService;

import jakarta.validation.Valid;

@Controller
public class ClienteAuthController {

    private final ClienteService clienteService;

    public ClienteAuthController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping("/ingresar")
    public String ingresar(Authentication authentication) {
        if (authentication != null) {
            return "redirect:/mi-cuenta";
        }
        return "cuenta/ingresar";
    }

    @GetMapping("/registro")
    public String registro(Authentication authentication, Model model) {
        if (authentication != null) {
            return "redirect:/mi-cuenta";
        }
        model.addAttribute("registroForm", new RegistroForm());
        return "cuenta/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registroForm") RegistroForm form,
            BindingResult result,
            Model model) {
        if (!Objects.equals(form.getContrasenia(), form.getRepetirContrasenia())) {
            result.rejectValue("repetirContrasenia", "distintas", "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) {
            return "cuenta/registro";
        }
        try {
            clienteService.registrar(form);
        } catch (OperacionNoPermitidaException e) {
            result.reject("registro", e.getMessage());
            return "cuenta/registro";
        }
        model.addAttribute("email", form.getEmail().trim().toLowerCase());
        return "cuenta/registro-enviado";
    }

    @GetMapping("/verificar")
    public String verificar(@RequestParam(required = false) String token) {
        return clienteService.verificar(token)
                ? "redirect:/ingresar?verificada"
                : "redirect:/ingresar?linkVencido";
    }

    @PostMapping("/reenviar-verificacion")
    public String reenviar(@RequestParam String email) {
        clienteService.reenviarVerificacion(email);
        return "redirect:/ingresar?reenviado";
    }
}