package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.exception.MarcaDuplicadaException;
import com.pureesencie.exception.MarcaEnUsoException;
import com.pureesencie.model.Marca;
import com.pureesencie.model.TipoPerfume;
import com.pureesencie.service.MarcaService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/marcas")
public class AdminMarcaController {

    private final MarcaService marcaService;

    public AdminMarcaController(MarcaService marcaService) {
        this.marcaService = marcaService;
    }

    @ModelAttribute("tiposPerfume")
    public TipoPerfume[] tiposPerfume() {
        return TipoPerfume.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("marcas", marcaService.listar());
        model.addAttribute("marca", new Marca());
        return "admin/marcas/lista";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("marca") Marca marca,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                marcaService.crear(marca);
                redirect.addFlashAttribute("exito", "Marca \"" + marca.getNombre() + "\" agregada");
                return "redirect:/admin/marcas";
            } catch (MarcaDuplicadaException e) {
                result.rejectValue("nombre", "duplicada", e.getMessage());
            }
        }
        model.addAttribute("marcas", marcaService.listar());
        return "admin/marcas/lista";
    }

    @PostMapping("/{id}/tipo")
    public String cambiarTipo(@PathVariable Long id,
            @RequestParam(required = false) TipoPerfume tipo,
            RedirectAttributes redirect) {
        String nombre = marcaService.cambiarTipo(id, tipo);
        redirect.addFlashAttribute("exito", tipo == null
                ? "Se quitó el tipo de " + nombre
                : nombre + " ahora es " + tipo.getEtiqueta());
        return "redirect:/admin/marcas";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            marcaService.eliminar(id);
            redirect.addFlashAttribute("exito", "Marca eliminada");
        } catch (MarcaEnUsoException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/marcas";
    }
}