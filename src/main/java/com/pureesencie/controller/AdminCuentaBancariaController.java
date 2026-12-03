package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.model.CuentaBancaria;
import com.pureesencie.model.Moneda;
import com.pureesencie.model.TipoCuenta;
import com.pureesencie.service.CuentaBancariaService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/cuentas")
public class AdminCuentaBancariaController {

    private final CuentaBancariaService cuentaService;

    public AdminCuentaBancariaController(CuentaBancariaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    // ===== Datos para el formulario =====

    @ModelAttribute("tiposCuenta")
    public TipoCuenta[] tiposCuenta() {
        return TipoCuenta.values();
    }

    @ModelAttribute("monedas")
    public Moneda[] monedas() {
        return Moneda.values();
    }

    // ===== Endpoints =====

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("cuentas", cuentaService.listar());
        model.addAttribute("cuenta", new CuentaBancaria());
        return "admin/cuentas/lista";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("cuenta") CuentaBancaria cuenta,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("cuentas", cuentaService.listar());
            return "admin/cuentas/lista";
        }
        cuentaService.crear(cuenta);
        redirect.addFlashAttribute("exito", "Cuenta de " + cuenta.getBanco() + " agregada");
        return "redirect:/admin/cuentas";
    }

    @PostMapping("/{id}/cambiar-estado")
    public String cambiarEstado(@PathVariable Long id, RedirectAttributes redirect) {
        cuentaService.cambiarEstado(id);
        redirect.addFlashAttribute("exito", "Estado de la cuenta actualizado");
        return "redirect:/admin/cuentas";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        cuentaService.eliminar(id);
        redirect.addFlashAttribute("exito", "Cuenta eliminada");
        return "redirect:/admin/cuentas";
    }
}