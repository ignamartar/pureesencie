package com.pureesencie.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MiCuentaController {

    @GetMapping("/mi-cuenta")
    public String miCuenta(Authentication authentication, Model model) {
        model.addAttribute("email", authentication.getName());
        return "cuenta/mi-cuenta";
    }
}