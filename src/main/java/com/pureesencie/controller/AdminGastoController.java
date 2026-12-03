package com.pureesencie.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.model.CategoriaGasto;
import com.pureesencie.model.Gasto;
import com.pureesencie.service.CategoriaGastoService;
import com.pureesencie.service.GastoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/gastos")
public class AdminGastoController {

    private final GastoService gastoService;
    private final CategoriaGastoService categoriaService;

    public AdminGastoController(GastoService gastoService, CategoriaGastoService categoriaService) {
        this.gastoService = gastoService;
        this.categoriaService = categoriaService;
    }

    @ModelAttribute("categorias")
    public List<CategoriaGasto> categorias() {
        return categoriaService.listar();
    }

    @GetMapping
    public String listar(Model model) {
        Gasto nuevo = new Gasto();
        nuevo.setFecha(LocalDate.now());
        model.addAttribute("gasto", nuevo);
        model.addAttribute("gastos", gastoService.listar());
        return "admin/gastos/lista";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("gasto") Gasto gasto,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("gastos", gastoService.listar());
            return "admin/gastos/lista";
        }
        gastoService.crear(gasto);
        redirect.addFlashAttribute("exito", "Gasto registrado correctamente");
        return "redirect:/admin/gastos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        gastoService.eliminar(id);
        redirect.addFlashAttribute("exito", "Gasto eliminado");
        return "redirect:/admin/gastos";
    }
}