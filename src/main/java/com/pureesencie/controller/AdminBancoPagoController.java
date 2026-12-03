package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.model.BancoPago;
import com.pureesencie.service.BancoPagoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/bancos")
public class AdminBancoPagoController {

    private final BancoPagoService bancoService;

    public AdminBancoPagoController(BancoPagoService bancoService) {
        this.bancoService = bancoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("bancos", bancoService.listar());
        model.addAttribute("banco", new BancoPago());
        return "admin/bancos/lista";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("banco") BancoPago banco,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (!result.hasErrors() && bancoService.existe(banco.getNombre())) {
            result.rejectValue("nombre", "duplicado", "Ya existe ese banco");
        }
        if (result.hasErrors()) {
            model.addAttribute("bancos", bancoService.listar());
            return "admin/bancos/lista";
        }
        bancoService.crear(banco);
        redirect.addFlashAttribute("exito", "Banco " + banco.getNombre() + " agregado");
        return "redirect:/admin/bancos";
    }

    @PostMapping("/{id}/cambiar-estado")
    public String cambiarEstado(@PathVariable Long id, RedirectAttributes redirect) {
        bancoService.cambiarEstado(id);
        redirect.addFlashAttribute("exito", "Estado del banco actualizado");
        return "redirect:/admin/bancos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        bancoService.eliminar(id);
        redirect.addFlashAttribute("exito", "Banco eliminado");
        return "redirect:/admin/bancos";
    }
}