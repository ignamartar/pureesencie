package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.exception.NotaDuplicadaException;
import com.pureesencie.exception.NotaEnUsoException;
import com.pureesencie.model.Nota;
import com.pureesencie.service.NotaService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/notas")
public class AdminNotaController {

    private final NotaService notaService;

    public AdminNotaController(NotaService notaService) {
        this.notaService = notaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("notas", notaService.listar());
        model.addAttribute("nota", new Nota());
        return "admin/notas/lista";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("nota") Nota nota,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                notaService.crear(nota);
                redirect.addFlashAttribute("exito", "Nota \"" + nota.getNombre() + "\" agregada");
                return "redirect:/admin/notas";
            } catch (NotaDuplicadaException e) {
                result.rejectValue("nombre", "duplicada", e.getMessage());
            }
        }
        model.addAttribute("notas", notaService.listar());
        return "admin/notas/lista";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            notaService.eliminar(id);
            redirect.addFlashAttribute("exito", "Nota eliminada");
        } catch (NotaEnUsoException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/notas";
    }
}