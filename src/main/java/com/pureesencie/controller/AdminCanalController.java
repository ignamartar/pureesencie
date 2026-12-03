package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.exception.CanalDuplicadoException;
import com.pureesencie.exception.CanalEnUsoException;
import com.pureesencie.model.Canal;
import com.pureesencie.service.CanalService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/canales")
public class AdminCanalController {

    private final CanalService canalService;

    public AdminCanalController(CanalService canalService) {
        this.canalService = canalService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("canales", canalService.listar());
        model.addAttribute("canal", new Canal());
        return "admin/canales/lista";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("canal") Canal canal,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                canalService.crear(canal);
                redirect.addFlashAttribute("exito", "Canal \"" + canal.getNombre() + "\" agregado");
                return "redirect:/admin/canales";
            } catch (CanalDuplicadoException e) {
                result.rejectValue("nombre", "duplicado", e.getMessage());
            }
        }
        model.addAttribute("canales", canalService.listar());
        return "admin/canales/lista";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            canalService.eliminar(id);
            redirect.addFlashAttribute("exito", "Canal eliminado");
        } catch (CanalEnUsoException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/canales";
    }
}