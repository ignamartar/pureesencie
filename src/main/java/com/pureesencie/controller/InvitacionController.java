package com.pureesencie.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pureesencie.dto.RestablecerForm;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.exception.TokenInvalidoException;
import com.pureesencie.model.Invitacion;
import com.pureesencie.service.InvitacionService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/invitacion")
public class InvitacionController {

    private final InvitacionService invitacionService;

    public InvitacionController(InvitacionService invitacionService) {
        this.invitacionService = invitacionService;
    }

    @GetMapping
    public String ver(@RequestParam(required = false) String token, Model model) {
        prepararModelo(token, model);
        RestablecerForm form = new RestablecerForm();
        form.setToken(token);
        model.addAttribute("form", form);
        return "admin/invitacion";
    }

    @PostMapping
    public String aceptar(@Valid @ModelAttribute("form") RestablecerForm form,
            BindingResult result,
            Model model) {
        if (!result.hasFieldErrors("nueva") && !form.getNueva().equals(form.getRepetir())) {
            result.rejectValue("repetir", "noCoincide", "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) {
            prepararModelo(form.getToken(), model);
            return "admin/invitacion";
        }
        try {
            invitacionService.aceptar(form.getToken(), form.getNueva());
        } catch (TokenInvalidoException | OperacionNoPermitidaException e) {
            model.addAttribute("tokenInvalido", true);
            return "admin/invitacion";
        }
        return "redirect:/admin/login?bienvenida";
    }

    private void prepararModelo(String token, Model model) {
        Optional<Invitacion> invitacion = token == null
                ? Optional.empty()
                : invitacionService.buscarVigente(token);
        if (invitacion.isPresent()) {
            model.addAttribute("invitacion", invitacion.get());
        } else {
            model.addAttribute("tokenInvalido", true);
        }
    }
}