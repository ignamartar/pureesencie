package com.pureesencie.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import com.pureesencie.dto.RestablecerForm;
import com.pureesencie.exception.TokenInvalidoException;
import com.pureesencie.service.RecuperacionService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class RecuperacionController {

    private static final Logger log = LoggerFactory.getLogger(RecuperacionController.class);

    private final RecuperacionService recuperacionService;

    public RecuperacionController(RecuperacionService recuperacionService) {
        this.recuperacionService = recuperacionService;
    }

    @GetMapping("/recuperar")
    public String formRecuperar() {
        return "admin/recuperar";
    }

    @PostMapping("/recuperar")
    public String recuperar(@RequestParam String email, RedirectAttributes redirect) {
        try {
            recuperacionService.solicitar(email);
        } catch (MailException e) {
            log.error("No se pudo enviar el mail de recuperación", e);
        }
        redirect.addFlashAttribute("enviado", true);
        return "redirect:/admin/recuperar";
    }

    @GetMapping("/restablecer")
    public String formRestablecer(@RequestParam(required = false) String token, Model model) {
        if (token == null || !recuperacionService.esTokenValido(token)) {
            model.addAttribute("tokenInvalido", true);
        }
        RestablecerForm form = new RestablecerForm();
        form.setToken(token);
        model.addAttribute("form", form);
        return "admin/restablecer";
    }

    @PostMapping("/restablecer")
    public String restablecer(@Valid @ModelAttribute("form") RestablecerForm form,
            BindingResult result,
            Model model) {
        if (!result.hasFieldErrors("nueva") && !form.getNueva().equals(form.getRepetir())) {
            result.rejectValue("repetir", "noCoincide", "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) {
            return "admin/restablecer";
        }
        try {
            recuperacionService.restablecer(form.getToken(), form.getNueva());
        } catch (TokenInvalidoException e) {
            model.addAttribute("tokenInvalido", true);
            return "admin/restablecer";
        }
        return "redirect:/admin/login?restablecida";
    }
}