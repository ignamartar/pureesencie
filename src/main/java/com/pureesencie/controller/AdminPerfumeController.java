package com.pureesencie.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.exception.ImagenInvalidaException;
import com.pureesencie.exception.NotaYaAsignadaException;
import com.pureesencie.exception.PresentacionConVentasException;
import com.pureesencie.model.CapaOlfativa;
import com.pureesencie.model.Estacion;
import com.pureesencie.model.Genero;
import com.pureesencie.model.Marca;
import com.pureesencie.model.Nota;
import com.pureesencie.model.Perfume;
import com.pureesencie.model.Presentacion;
import com.pureesencie.model.TipoPerfume;
import com.pureesencie.model.TipoPresentacion;
import com.pureesencie.service.MarcaService;
import com.pureesencie.service.NotaService;
import com.pureesencie.service.PerfumeService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/perfumes")
public class AdminPerfumeController {

    private final PerfumeService perfumeService;
    private final MarcaService marcaService;
    private final NotaService notaService;

    public AdminPerfumeController(PerfumeService perfumeService,
            MarcaService marcaService,
            NotaService notaService) {
        this.perfumeService = perfumeService;
        this.marcaService = marcaService;
        this.notaService = notaService;
    }

    // ===== Datos para los formularios =====

    @ModelAttribute("marcas")
    public List<Marca> marcas() {
        return marcaService.listar();
    }

    @ModelAttribute("generos")
    public Genero[] generos() {
        return Genero.values();
    }

    @ModelAttribute("tiposPerfume")
    public TipoPerfume[] tiposPerfume() {
        return TipoPerfume.values();
    }

    @ModelAttribute("todasLasEstaciones")
    public Estacion[] todasLasEstaciones() {
        return Estacion.values();
    }

    @ModelAttribute("todasLasNotas")
    public List<Nota> todasLasNotas() {
        return notaService.listar();
    }

    @ModelAttribute("capas")
    public CapaOlfativa[] capas() {
        return CapaOlfativa.values();
    }

    // ===== Perfumes =====

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("perfumes", perfumeService.buscarAdmin(q));
        model.addAttribute("q", q);
        return "admin/perfumes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("perfume", new Perfume());
        return "admin/perfumes/form";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("perfume") Perfume perfume,
            BindingResult result,
            @RequestParam(required = false) List<Long> notasSalida,
            @RequestParam(required = false) List<Long> notasCorazon,
            @RequestParam(required = false) List<Long> notasFondo,
            @RequestParam(required = false) List<MultipartFile> imagenes,
            Model model,
            RedirectAttributes redirect) {
        List<MultipartFile> archivos = imagenes == null
                ? List.of()
                : imagenes.stream().filter(archivo -> !archivo.isEmpty()).toList();

        boolean demasiadasImagenes = archivos.size() > Perfume.MAX_IMAGENES;
        if (demasiadasImagenes) {
            model.addAttribute("errorImagenes", "Podés subir hasta " + Perfume.MAX_IMAGENES + " imágenes");
        }
        if (result.hasErrors() || demasiadasImagenes) {
            return "admin/perfumes/form";
        }

        Perfume creado = perfumeService.crear(perfume, notasSalida, notasCorazon, notasFondo);

        List<String> fallidas = new ArrayList<>();
        for (MultipartFile archivo : archivos) {
            try {
                perfumeService.agregarImagen(creado.getId(), archivo);
            } catch (ImagenInvalidaException e) {
                fallidas.add(archivo.getOriginalFilename() + " (" + e.getMessage() + ")");
            }
        }

        redirect.addFlashAttribute("exito",
                "Perfume \"" + creado.getNombre() + "\" creado. Ahora agregale presentaciones.");
        if (!fallidas.isEmpty()) {
            redirect.addFlashAttribute("errorImagen",
                    "El perfume se creó, pero no se pudieron subir: " + String.join(", ", fallidas));
        }
        return "redirect:/admin/perfumes/" + creado.getId();
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("perfume", perfumeService.buscarPorId(id));
        model.addAttribute("editandoId", id);
        return "admin/perfumes/form";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
            @Valid @ModelAttribute("perfume") Perfume datos,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("editandoId", id);
            return "admin/perfumes/form";
        }
        perfumeService.actualizar(id, datos);
        redirect.addFlashAttribute("exito", "Perfume \"" + datos.getNombre() + "\" actualizado");
        return "redirect:/admin/perfumes";
    }

    @PostMapping("/{id}/cambiar-visibilidad")
    public String cambiarVisibilidad(@PathVariable Long id, RedirectAttributes redirect) {
        perfumeService.cambiarVisibilidad(id);
        redirect.addFlashAttribute("exito", "Visibilidad actualizada");
        return "redirect:/admin/perfumes";
    }

    @PostMapping("/{id}/cambiar-destacado")
    public String cambiarDestacado(@PathVariable Long id, RedirectAttributes redirect) {
        perfumeService.cambiarDestacado(id);
        redirect.addFlashAttribute("exito", "Destacado actualizado");
        return "redirect:/admin/perfumes";
    }

    // ===== Gestionar: presentaciones =====

    @GetMapping("/{id}")
    public String gestionar(@PathVariable Long id, Model model) {
        model.addAttribute("perfume", perfumeService.buscarPorId(id));
        model.addAttribute("nuevaPresentacion", new Presentacion());
        model.addAttribute("tipos", TipoPresentacion.values());
        return "admin/perfumes/detalle";
    }

    @PostMapping("/{id}/presentaciones")
    public String agregarPresentacion(@PathVariable Long id,
            @Valid @ModelAttribute("nuevaPresentacion") Presentacion presentacion,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("perfume", perfumeService.buscarPorId(id));
            model.addAttribute("tipos", TipoPresentacion.values());
            return "admin/perfumes/detalle";
        }
        perfumeService.agregarPresentacion(id, presentacion);
        redirect.addFlashAttribute("exito", "Presentación de " + presentacion.getMililitros() + " ml agregada");
        return "redirect:/admin/perfumes/" + id;
    }

    @PostMapping("/{id}/presentaciones/{presentacionId}/eliminar")
    public String eliminarPresentacion(@PathVariable Long id,
            @PathVariable Long presentacionId,
            RedirectAttributes redirect) {
        try {
            perfumeService.eliminarPresentacion(id, presentacionId);
            redirect.addFlashAttribute("exito", "Presentación eliminada");
        } catch (PresentacionConVentasException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/perfumes/" + id;
    }

    @PostMapping("/{id}/presentaciones/{presentacionId}/cambiar-visibilidad")
    public String cambiarVisibilidadPresentacion(@PathVariable Long id,
            @PathVariable Long presentacionId,
            RedirectAttributes redirect) {
        perfumeService.cambiarVisibilidadPresentacion(id, presentacionId);
        redirect.addFlashAttribute("exito", "Visibilidad de la presentación actualizada");
        return "redirect:/admin/perfumes/" + id;
    }

    @PostMapping("/{id}/presentaciones/{presentacionId}/precio")
    public String cambiarPrecio(@PathVariable Long id,
            @PathVariable Long presentacionId,
            @RequestParam BigDecimal precio,
            RedirectAttributes redirect) {
        perfumeService.cambiarPrecio(id, presentacionId, precio);
        redirect.addFlashAttribute("exito", "Precio actualizado");
        return "redirect:/admin/perfumes/" + id;
    }

    // ===== Gestionar: imágenes =====

    @PostMapping("/{id}/imagenes")
    public String agregarImagen(@PathVariable Long id,
            @RequestParam("archivo") MultipartFile archivo,
            RedirectAttributes redirect) {
        try {
            perfumeService.agregarImagen(id, archivo);
            redirect.addFlashAttribute("exito", "Imagen subida");
        } catch (ImagenInvalidaException e) {
            redirect.addFlashAttribute("errorImagen", e.getMessage());
        }
        return "redirect:/admin/perfumes/" + id;
    }

    @PostMapping("/{id}/imagenes/{imagenId}/eliminar")
    public String eliminarImagen(@PathVariable Long id,
            @PathVariable Long imagenId,
            RedirectAttributes redirect) {
        perfumeService.eliminarImagen(id, imagenId);
        redirect.addFlashAttribute("exito", "Imagen eliminada");
        return "redirect:/admin/perfumes/" + id;
    }

    @PostMapping("/{id}/imagenes/{imagenId}/mover")
    public String moverImagen(@PathVariable Long id,
            @PathVariable Long imagenId,
            @RequestParam String direccion,
            RedirectAttributes redirect) {
        perfumeService.moverImagen(id, imagenId, "izquierda".equals(direccion));
        redirect.addFlashAttribute("exito", "Orden de las imágenes actualizado");
        return "redirect:/admin/perfumes/" + id;
    }

    // ===== Gestionar: notas =====

    @PostMapping("/{id}/notas")
    public String agregarNota(@PathVariable Long id,
            @RequestParam(required = false) Long notaId,
            @RequestParam CapaOlfativa capa,
            RedirectAttributes redirect) {
        if (notaId == null) {
            redirect.addFlashAttribute("errorNota", "Elegí una nota de la lista");
            return "redirect:/admin/perfumes/" + id;
        }
        try {
            perfumeService.agregarNota(id, notaId, capa);
            redirect.addFlashAttribute("exito", "Nota agregada");
        } catch (NotaYaAsignadaException e) {
            redirect.addFlashAttribute("errorNota", e.getMessage());
        }
        return "redirect:/admin/perfumes/" + id;
    }

    @PostMapping("/{id}/notas/{perfumeNotaId}/eliminar")
    public String quitarNota(@PathVariable Long id,
            @PathVariable Long perfumeNotaId,
            RedirectAttributes redirect) {
        perfumeService.quitarNota(id, perfumeNotaId);
        redirect.addFlashAttribute("exito", "Nota quitada");
        return "redirect:/admin/perfumes/" + id;
    }
}