package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.exception.ProductoNoDisponibleException;
import com.pureesencie.service.CarritoService;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("carrito", carritoService.resumen());
        return "carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Long presentacionId,
            @RequestParam(defaultValue = "1") int cantidad,
            RedirectAttributes redirect) {
        try {
            String slug = carritoService.agregar(presentacionId, cantidad);
            redirect.addFlashAttribute("agregadoAlCarrito", true);
            return "redirect:/perfume/" + slug + "?p=" + presentacionId;
        } catch (ProductoNoDisponibleException e) {
            redirect.addFlashAttribute("errorCarrito", e.getMessage());
            return "redirect:/carrito";
        }
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam Long presentacionId, @RequestParam int cantidad) {
        carritoService.cambiarCantidad(presentacionId, cantidad);
        return "redirect:/carrito";
    }

    @PostMapping("/quitar")
    public String quitar(@RequestParam Long presentacionId) {
        carritoService.quitar(presentacionId);
        return "redirect:/carrito";
    }
}