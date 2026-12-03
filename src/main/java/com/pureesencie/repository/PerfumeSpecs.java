package com.pureesencie.repository;

import org.springframework.data.jpa.domain.Specification;

import com.pureesencie.model.*;

import jakarta.persistence.criteria.Join;

public class PerfumeSpecs {

    public static Specification<Perfume> activos() {
        return (root, query, cb) -> cb.isTrue(root.get("activo"));
    }

    public static Specification<Perfume> conGenero(Genero genero) {
        if (genero == Genero.UNISEX) {
            return (root, query, cb) -> cb.equal(root.get("genero"), Genero.UNISEX);
        }
        return (root, query, cb) -> root.get("genero").in(genero, Genero.UNISEX);
    }

    public static Specification<Perfume> conTipo(TipoPerfume tipo) {
        return (root, query, cb) -> cb.equal(root.get("tipo"), tipo);
    }

    public static Specification<Perfume> deMarca(Long marcaId) {
        return (root, query, cb) -> cb.equal(root.get("marca").get("id"), marcaId);
    }

    public static Specification<Perfume> paraEstacion(Estacion estacion) {
        return (root, query, cb) -> {
            Join<Perfume, Estacion> estaciones = root.join("estaciones");
            query.distinct(true);
            return cb.equal(estaciones, estacion);
        };
    }

    public static Specification<Perfume> conNota(Long notaId) {
        return (root, query, cb) -> {
            Join<Perfume, PerfumeNota> notas = root.join("notas");
            query.distinct(true);
            return cb.equal(notas.get("nota").get("id"), notaId);
        };
    }

    public static Specification<Perfume> buscarTexto(String texto) {
        return (root, query, cb) -> {
            String patron = "%" + texto.trim().toLowerCase() + "%";
            Join<Perfume, Marca> marca = root.join("marca");
            return cb.or(
                    cb.like(cb.lower(root.get("nombre")), patron),
                    cb.like(cb.lower(marca.get("nombre")), patron));
        };
    }
}