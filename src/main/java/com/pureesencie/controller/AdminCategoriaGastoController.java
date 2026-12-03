package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.exception.CategoriaGastoDuplicadaException;
import com.pureesencie.exception.CategoriaGastoEnUsoException;
import com.pureesencie.model.CategoriaGasto;
import com.pureesencie.service.CategoriaGastoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/categorias-gasto")
public class AdminCategoriaGastoController {

    private final CategoriaGastoService categoriaService;

    public AdminCategoriaGastoController(CategoriaGastoService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("categoria", new CategoriaGasto());
        return "admin/categorias-gasto/lista";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("categoria") CategoriaGasto categoria,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                categoriaService.crear(categoria);
                redirect.addFlashAttribute("exito", "Categoría \"" + categoria.getNombre() + "\" agregada");
                return "redirect:/admin/categorias-gasto";
            } catch (CategoriaGastoDuplicadaException e) {
                result.rejectValue("nombre", "duplicada", e.getMessage());
            }
        }
        model.addAttribute("categorias", categoriaService.listar());
        return "admin/categorias-gasto/lista";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            categoriaService.eliminar(id);
            redirect.addFlashAttribute("exito", "Categoría eliminada");
        } catch (CategoriaGastoEnUsoException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/categorias-gasto";
    }
}