package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.pureesencie.service.PerfumeService;

@Controller
public class HomeController {

    private final PerfumeService perfumeService;

    public HomeController(PerfumeService perfumeService) {
        this.perfumeService = perfumeService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("destacados", perfumeService.destacados());
        model.addAttribute("ultimos", perfumeService.ultimosIngresos());
        return "index";
    }
}