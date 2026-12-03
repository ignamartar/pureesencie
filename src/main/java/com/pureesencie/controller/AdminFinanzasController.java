package com.pureesencie.controller;

import java.time.Year;
import java.time.YearMonth;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pureesencie.dto.Periodo;
import com.pureesencie.dto.PuntoGrafico;
import com.pureesencie.service.FinanzasService;

@Controller
@RequestMapping("/admin/finanzas")
public class AdminFinanzasController {

    private final FinanzasService finanzasService;

    public AdminFinanzasController(FinanzasService finanzasService) {
        this.finanzasService = finanzasService;
    }

    @GetMapping
    public String dashboard(@RequestParam(defaultValue = "mes") String vista,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
            @RequestParam(required = false) Integer anio,
            Model model) {
        int primerAnio = finanzasService.primerAnio();
        int anioActual = Year.now().getValue();

        Periodo periodo = switch (vista) {
            case "anio" -> Periodo.delAnio(anio == null
                    ? anioActual
                    : Math.max(primerAnio, Math.min(anio, anioActual)));
            case "todo" -> Periodo.todo(primerAnio);
            default -> {
                YearMonth actual = YearMonth.now();
                yield Periodo.delMes(mes == null || mes.isAfter(actual) ? actual : mes);
            }
        };

        List<PuntoGrafico> serie = finanzasService.serie(periodo);

        model.addAttribute("periodo", periodo);
        model.addAttribute("primerAnio", primerAnio);
        model.addAttribute("resumen", finanzasService.resumen(periodo.desde(), periodo.hasta()));
        model.addAttribute("porCanal", finanzasService.ventasPorCanal(periodo.desde(), periodo.hasta()));
        model.addAttribute("masVendidos", finanzasService.masVendidos(periodo.desde(), periodo.hasta()));
        model.addAttribute("porCategoria", finanzasService.gastosPorCategoria(periodo.desde(), periodo.hasta()));

        model.addAttribute("etiquetas", serie.stream().map(PuntoGrafico::etiqueta).toList());
        model.addAttribute("serieIngresos", serie.stream().map(PuntoGrafico::ingresos).toList());
        model.addAttribute("serieGastos", serie.stream().map(PuntoGrafico::gastos).toList());

        return "admin/finanzas";
    }
}