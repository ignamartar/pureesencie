package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.model.ConfiguracionTienda;
import com.pureesencie.service.ConfiguracionService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/configuracion")
public class AdminConfiguracionController {

    private final ConfiguracionService configuracionService;

    public AdminConfiguracionController(ConfiguracionService configuracionService) {
        this.configuracionService = configuracionService;
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("config", configuracionService.obtener());
        return "admin/configuracion";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("config") ConfiguracionTienda datos,
            BindingResult result,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/configuracion";
        }
        configuracionService.actualizar(datos);
        redirect.addFlashAttribute("exito", "Datos de la tienda guardados");
        return "redirect:/admin/configuracion";
    }
}