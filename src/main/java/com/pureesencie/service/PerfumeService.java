package com.pureesencie.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Comparator;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.pureesencie.dto.FiltroCatalogo;
import com.pureesencie.exception.ImagenInvalidaException;
import com.pureesencie.exception.NotaYaAsignadaException;
import com.pureesencie.exception.PerfumeNoEncontradoException;
import com.pureesencie.exception.PresentacionConVentasException;
import com.pureesencie.model.CapaOlfativa;
import com.pureesencie.model.ImagenPerfume;
import com.pureesencie.model.Nota;
import com.pureesencie.model.Perfume;
import com.pureesencie.model.Presentacion;
import com.pureesencie.repository.NotaRepository;
import com.pureesencie.repository.PerfumeRepository;
import com.pureesencie.repository.PerfumeSpecs;
import com.pureesencie.repository.VentaItemRepository;
import com.pureesencie.util.Slugs;

@Service
@Transactional
public class PerfumeService {

    private final PerfumeRepository perfumeRepository;
    private final AlmacenamientoImagenesService almacenamiento;
    private final NotaRepository notaRepository;
    private final VentaItemRepository ventaItemRepository;

    public PerfumeService(PerfumeRepository perfumeRepository,
            AlmacenamientoImagenesService almacenamiento, NotaRepository notaRepository,
            VentaItemRepository ventaItemRepository) {
        this.perfumeRepository = perfumeRepository;
        this.almacenamiento = almacenamiento;
        this.notaRepository = notaRepository;
        this.ventaItemRepository = ventaItemRepository;
    }

    // ===== Consultas =====

    @Transactional(readOnly = true)
    public List<Perfume> listarTodos() {
        return perfumeRepository.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public List<Perfume> buscarAdmin(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarTodos();
        }
        return perfumeRepository.findAll(PerfumeSpecs.buscarTexto(texto.trim()), Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public List<Perfume> listarActivos() {
        return perfumeRepository.findByActivoTrue();
    }

    @Transactional(readOnly = true)
    public Perfume buscarPorId(Long id) {
        return perfumeRepository.findById(id)
                .orElseThrow(() -> new PerfumeNoEncontradoException(id));
    }

    @Transactional(readOnly = true)
    public Perfume buscarActivo(Long id) {
        return perfumeRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new PerfumeNoEncontradoException(id));
    }

    @Transactional(readOnly = true)
    public Perfume buscarActivoPorSlug(String slug) {
        return perfumeRepository.findBySlugAndActivoTrue(slug)
                .orElseThrow(() -> new PerfumeNoEncontradoException(slug));
    }

    public void completarSlugsFaltantes() {
        for (Perfume perfume : perfumeRepository.findBySlugIsNull()) {
            asignarSlug(perfume);
        }
    }

    @Transactional(readOnly = true)
    public List<Perfume> buscarCatalogo(FiltroCatalogo filtro) {
        Specification<Perfume> spec = PerfumeSpecs.activos();

        if (filtro.tieneTexto()) {
            spec = spec.and(PerfumeSpecs.buscarTexto(filtro.getQ()));
        }
        if (filtro.getGenero() != null) {
            spec = spec.and(PerfumeSpecs.conGenero(filtro.getGenero()));
        }
        if (filtro.getTipo() != null) {
            spec = spec.and(PerfumeSpecs.conTipo(filtro.getTipo()));
        }
        if (filtro.getMarcaId() != null) {
            spec = spec.and(PerfumeSpecs.deMarca(filtro.getMarcaId()));
        }
        if (filtro.getEstacion() != null) {
            spec = spec.and(PerfumeSpecs.paraEstacion(filtro.getEstacion()));
        }
        if (filtro.getNotaId() != null) {
            spec = spec.and(PerfumeSpecs.conNota(filtro.getNotaId()));
        }

        List<Perfume> perfumes = perfumeRepository.findAll(spec);

        Comparator<Perfume> porPrecio = Comparator.comparing(
                Perfume::getPrecioDesde, Comparator.nullsLast(Comparator.naturalOrder()));

        Comparator<Perfume> comparador = switch (filtro.getOrden()) {
            case "precio-asc" -> porPrecio;
            case "precio-desc" -> porPrecio.reversed();
            case "nombre" -> Comparator.comparing(Perfume::getNombre, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparing(Perfume::getId).reversed();
        };

        return perfumes.stream().sorted(comparador).toList();
    }

    @Transactional(readOnly = true)
    public List<Perfume> ultimosIngresos() {
        return perfumeRepository.findTop8ByActivoTrueOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public List<Perfume> destacados() {
        return perfumeRepository.findByActivoTrueAndDestacadoTrueOrderByIdDesc();
    }

    // ===== Perfumes =====

    public Perfume crear(Perfume perfume, List<Long> notasSalida, List<Long> notasCorazon, List<Long> notasFondo) {
        asignarNotas(perfume, notasSalida, CapaOlfativa.SALIDA);
        asignarNotas(perfume, notasCorazon, CapaOlfativa.CORAZON);
        asignarNotas(perfume, notasFondo, CapaOlfativa.FONDO);
        asignarSlug(perfume);
        return perfumeRepository.save(perfume);
    }

    public void actualizar(Long id, Perfume datos) {
        Perfume perfume = buscarPorId(id);
        perfume.setNombre(datos.getNombre());
        perfume.setMarca(datos.getMarca());
        perfume.setDescripcion(datos.getDescripcion());
        perfume.setGenero(datos.getGenero());
        perfume.setTipo(datos.getTipo());
        perfume.getEstaciones().clear();
        perfume.getEstaciones().addAll(datos.getEstaciones());
        asignarSlug(perfume);
    }

    public void cambiarVisibilidad(Long id) {
        Perfume perfume = buscarPorId(id);
        perfume.setActivo(!perfume.isActivo());
    }

    public void cambiarDestacado(Long id) {
        Perfume perfume = buscarPorId(id);
        perfume.setDestacado(!perfume.isDestacado());
    }

    // ===== Presentaciones =====

    public void agregarPresentacion(Long perfumeId, Presentacion presentacion) {
        Perfume perfume = buscarPorId(perfumeId);
        perfume.agregarPresentacion(presentacion);
    }

    public void eliminarPresentacion(Long perfumeId, Long presentacionId) {
        if (ventaItemRepository.existsByPresentacionId(presentacionId)) {
            throw new PresentacionConVentasException(
                    "Esta presentación tiene ventas registradas y no se puede eliminar. Podés ocultarla.");
        }
        Perfume perfume = buscarPorId(perfumeId);
        perfume.quitarPresentacion(presentacionId);
    }

    public void cambiarVisibilidadPresentacion(Long perfumeId, Long presentacionId) {
        Presentacion presentacion = buscarPresentacion(perfumeId, presentacionId);
        presentacion.setActivo(!presentacion.isActivo());
    }

    public void cambiarPrecio(Long perfumeId, Long presentacionId, BigDecimal precio) {
        Presentacion presentacion = buscarPresentacion(perfumeId, presentacionId);
        presentacion.setPrecio(precio);
    }

    private Presentacion buscarPresentacion(Long perfumeId, Long presentacionId) {
        Perfume perfume = buscarPorId(perfumeId);
        return perfume.getPresentaciones().stream()
                .filter(p -> p.getId().equals(presentacionId))
                .findFirst()
                .orElseThrow(() -> new PerfumeNoEncontradoException(perfumeId));
    }

    // ===== Imágenes =====

    public void agregarImagen(Long perfumeId, MultipartFile archivo) {
        Perfume perfume = buscarPorId(perfumeId);

        if (!perfume.puedeAgregarImagen()) {
            throw new ImagenInvalidaException("Máximo " + Perfume.MAX_IMAGENES + " imágenes por perfume");
        }

        String nombre = almacenamiento.guardar(archivo);
        int orden = perfume.getImagenes().stream()
                .mapToInt(ImagenPerfume::getOrden)
                .max()
                .orElse(-1) + 1;

        perfume.agregarImagen(new ImagenPerfume(nombre, orden));
    }

    public void eliminarImagen(Long perfumeId, Long imagenId) {
        Perfume perfume = buscarPorId(perfumeId);
        ImagenPerfume imagen = perfume.getImagenes().stream()
                .filter(i -> i.getId().equals(imagenId))
                .findFirst()
                .orElseThrow(() -> new PerfumeNoEncontradoException(perfumeId));

        perfume.getImagenes().remove(imagen);
        almacenamiento.eliminar(imagen.getNombreArchivo());
    }

    public void moverImagen(Long perfumeId, Long imagenId, boolean haciaLaIzquierda) {
        Perfume perfume = buscarPorId(perfumeId);
        List<ImagenPerfume> imagenes = perfume.getImagenes();

        int actual = -1;
        for (int i = 0; i < imagenes.size(); i++) {
            if (imagenes.get(i).getId().equals(imagenId)) {
                actual = i;
            }
        }
        int vecina = haciaLaIzquierda ? actual - 1 : actual + 1;
        if (actual == -1 || vecina < 0 || vecina >= imagenes.size()) {
            return;
        }

        ImagenPerfume imagen = imagenes.get(actual);
        ImagenPerfume otra = imagenes.get(vecina);
        int ordenImagen = imagen.getOrden();
        imagen.setOrden(otra.getOrden());
        otra.setOrden(ordenImagen);
    }

    // ===== Notas =====

    public void agregarNota(Long perfumeId, Long notaId, CapaOlfativa capa) {
        Perfume perfume = buscarPorId(perfumeId);
        Nota nota = notaRepository.findById(notaId).orElseThrow();

        if (perfume.tieneNota(notaId, capa)) {
            throw new NotaYaAsignadaException(nota.getNombre(), capa.getEtiqueta());
        }
        perfume.agregarNota(nota, capa);
    }

    public void quitarNota(Long perfumeId, Long perfumeNotaId) {
        Perfume perfume = buscarPorId(perfumeId);
        perfume.quitarNota(perfumeNotaId);
    }

    private void asignarNotas(Perfume perfume, List<Long> idsNotas, CapaOlfativa capa) {
        if (idsNotas == null) {
            return;
        }
        for (Nota nota : notaRepository.findAllById(idsNotas)) {
            if (!perfume.tieneNota(nota.getId(), capa)) {
                perfume.agregarNota(nota, capa);
            }
        }
    }

    private void asignarSlug(Perfume perfume) {
        String base = Slugs.generar(perfume.getMarca().getNombre() + " " + perfume.getNombre());
        Long idActual = perfume.getId() == null ? -1L : perfume.getId();

        String slug = base;
        int numero = 2;
        while (perfumeRepository.existsBySlugAndIdNot(slug, idActual)) {
            slug = base + "-" + numero;
            numero++;
        }
        perfume.setSlug(slug);
    }
}