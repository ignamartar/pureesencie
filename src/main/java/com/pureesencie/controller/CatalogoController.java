package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.pureesencie.dto.FiltroCatalogo;
import com.pureesencie.model.Estacion;
import com.pureesencie.model.Genero;
import com.pureesencie.model.TipoPerfume;
import com.pureesencie.service.MarcaService;
import com.pureesencie.service.NotaService;
import com.pureesencie.service.PerfumeService;

@Controller
public class CatalogoController {

    private final PerfumeService perfumeService;
    private final MarcaService marcaService;
    private final NotaService notaService;

    public CatalogoController(PerfumeService perfumeService,
            MarcaService marcaService,
            NotaService notaService) {
        this.perfumeService = perfumeService;
        this.marcaService = marcaService;
        this.notaService = notaService;
    }

    @GetMapping("/catalogo")
    public String catalogo(@ModelAttribute("filtro") FiltroCatalogo filtro, Model model) {
        model.addAttribute("perfumes", perfumeService.buscarCatalogo(filtro));
        model.addAttribute("marcas", marcaService.listar());
        model.addAttribute("notas", notaService.listar());
        model.addAttribute("generos", Genero.values());
        model.addAttribute("tiposPerfume", TipoPerfume.values());
        model.addAttribute("estaciones", Estacion.values());
        return "catalogo";
    }

    @GetMapping("/marcas")
    public String marcas(Model model) {
        model.addAttribute("marcasPorLetra", marcaService.agruparPorLetra());
        return "marcas";
    }
}