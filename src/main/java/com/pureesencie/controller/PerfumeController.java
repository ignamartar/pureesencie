package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.pureesencie.model.Perfume;
import com.pureesencie.service.PerfumeService;

@Controller
public class PerfumeController {

    private final PerfumeService perfumeService;

    public PerfumeController(PerfumeService perfumeService) {
        this.perfumeService = perfumeService;
    }

    @GetMapping("/perfume/{slug}")
    public String detalle(@PathVariable String slug, Model model) {
        if (slug.matches("\\d+")) {
            Perfume perfume = perfumeService.buscarActivo(Long.parseLong(slug));
            return "redirect:/perfume/" + perfume.getSlug();
        }
        model.addAttribute("perfume", perfumeService.buscarActivoPorSlug(slug));
        return "perfume";
    }
}