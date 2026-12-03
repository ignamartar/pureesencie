package com.pureesencie.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Comparator;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "perfumes")
public class Perfume {

    public static final int MAX_IMAGENES = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 255, message = "El nombre no puede superar los 255 caracteres")
    @Column(nullable = false)
    private String nombre;

    @Column(unique = true, length = 160)
    private String slug;

    @NotNull(message = "Elegí una marca")
    @ManyToOne
    @JoinColumn(name = "marca_id", nullable = false)
    private Marca marca;

    @NotNull(message = "Elegí un género")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Genero genero;

    @NotNull(message = "Elegí un tipo")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPerfume tipo;

    @ElementCollection
    @CollectionTable(name = "perfume_estaciones", joinColumns = @JoinColumn(name = "perfume_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "estacion", length = 20, nullable = false)
    private Set<Estacion> estaciones = new HashSet<>();

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean activo = true;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean destacado = false;

    @OneToMany(mappedBy = "perfume", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("mililitros ASC")
    private List<Presentacion> presentaciones = new ArrayList<>();

    @OneToMany(mappedBy = "perfume", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    private List<ImagenPerfume> imagenes = new ArrayList<>();

    @OneToMany(mappedBy = "perfume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PerfumeNota> notas = new ArrayList<>();

    public Perfume() {
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Marca getMarca() {
        return marca;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public List<Presentacion> getPresentaciones() {
        return presentaciones;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean isDestacado() {
        return destacado;
    }

    public void setDestacado(boolean destacado) {
        this.destacado = destacado;
    }

    public void agregarPresentacion(Presentacion presentacion) {
        presentaciones.add(presentacion);
        presentacion.setPerfume(this);
    }

    public void quitarPresentacion(Long presentacionId) {
        presentaciones.removeIf(p -> p.getId().equals(presentacionId));
    }

    public List<Presentacion> getPresentacionesActivas() {
        return presentaciones.stream()
                .filter(Presentacion::isActivo)
                .toList();
    }

    public List<ImagenPerfume> getImagenes() {
        return imagenes;
    }

    public void agregarImagen(ImagenPerfume imagen) {
        imagenes.add(imagen);
        imagen.setPerfume(this);
    }

    public ImagenPerfume getImagenPrincipal() {
        return imagenes.isEmpty() ? null : imagenes.get(0);
    }

    public boolean puedeAgregarImagen() {
        return imagenes.size() < MAX_IMAGENES;
    }

    public BigDecimal getPrecioDesde() {
        return getPresentacionesActivas().stream()
                .map(Presentacion::getPrecio)
                .min(BigDecimal::compareTo)
                .orElse(null);
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public TipoPerfume getTipo() {
        return tipo;
    }

    public void setTipo(TipoPerfume tipo) {
        this.tipo = tipo;
    }

    public Set<Estacion> getEstaciones() {
        return estaciones;
    }

    public void setEstaciones(Set<Estacion> estaciones) {
        this.estaciones = estaciones;
    }

    public List<Estacion> getEstacionesOrdenadas() {
        return estaciones.stream().sorted().toList();
    }

    public List<PerfumeNota> getNotas() {
        return notas;
    }

    public void agregarNota(Nota nota, CapaOlfativa capa) {
        PerfumeNota perfumeNota = new PerfumeNota(nota, capa);
        notas.add(perfumeNota);
        perfumeNota.setPerfume(this);
    }

    public void quitarNota(Long perfumeNotaId) {
        notas.removeIf(n -> n.getId().equals(perfumeNotaId));
    }

    public boolean tieneNota(Long notaId, CapaOlfativa capa) {
        return notas.stream()
                .anyMatch(pn -> pn.getNota().getId().equals(notaId) && pn.getCapa() == capa);
    }

    public List<Nota> getNotasSalida() {
        return notasDeCapa(CapaOlfativa.SALIDA);
    }

    public List<Nota> getNotasCorazon() {
        return notasDeCapa(CapaOlfativa.CORAZON);
    }

    public List<Nota> getNotasFondo() {
        return notasDeCapa(CapaOlfativa.FONDO);
    }

    private List<Nota> notasDeCapa(CapaOlfativa capa) {
        return notas.stream()
                .filter(n -> n.getCapa() == capa)
                .map(PerfumeNota::getNota)
                .sorted(Comparator.comparing(Nota::getNombre))
                .toList();
    }
}