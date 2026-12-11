package com.pureesencie.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.dto.FiltroVentas;
import com.pureesencie.dto.ItemVentaForm;
import com.pureesencie.dto.VentaForm;
import com.pureesencie.exception.VentaInvalidaException;
import com.pureesencie.model.Canal;
import com.pureesencie.model.Perfume;
import com.pureesencie.model.Venta;
import com.pureesencie.service.CanalService;
import com.pureesencie.service.PerfumeService;
import com.pureesencie.service.VentaService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/ventas")
public class AdminVentaController {

    private final VentaService ventaService;
    private final CanalService canalService;
    private final PerfumeService perfumeService;

    public AdminVentaController(VentaService ventaService,
            CanalService canalService,
            PerfumeService perfumeService) {
        this.ventaService = ventaService;
        this.canalService = canalService;
        this.perfumeService = perfumeService;
    }

    @ModelAttribute("canales")
    public List<Canal> canales() {
        return canalService.listarParaVentaManual();
    }

    @ModelAttribute("perfumes")
    public List<Perfume> perfumes() {
        return perfumeService.listarTodos();
    }

    @GetMapping
    public String listar(@ModelAttribute("filtro") FiltroVentas filtro, Model model) {
        List<Venta> ventas = ventaService.buscar(filtro);

        BigDecimal total = ventas.stream()
                .map(Venta::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("ventas", ventas);
        model.addAttribute("totalFiltrado", total);
        model.addAttribute("todosLosCanales", canalService.listar());
        return "admin/ventas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        VentaForm form = new VentaForm();
        form.setFecha(LocalDate.now());
        form.getItems().add(new ItemVentaForm());
        model.addAttribute("ventaForm", form);
        return "admin/ventas/form";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("ventaForm") VentaForm form,
            BindingResult result,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/ventas/form";
        }
        try {
            ventaService.registrar(form);
        } catch (VentaInvalidaException e) {
            result.reject("ventaInvalida", e.getMessage());
            return "admin/ventas/form";
        }
        redirect.addFlashAttribute("exito", "Venta registrada");
        return "redirect:/admin/ventas";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            ventaService.eliminar(id);
            redirect.addFlashAttribute("exito", "Venta eliminada");
        } catch (VentaInvalidaException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/ventas";
    }
}