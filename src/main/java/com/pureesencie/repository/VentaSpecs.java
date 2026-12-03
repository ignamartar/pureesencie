package com.pureesencie.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.pureesencie.model.Venta;
import com.pureesencie.model.VentaItem;

import jakarta.persistence.criteria.Join;

public class VentaSpecs {

    public static Specification<Venta> todas() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static Specification<Venta> desde(LocalDate fecha) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("fecha"), fecha);
    }

    public static Specification<Venta> hasta(LocalDate fecha) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("fecha"), fecha);
    }

    public static Specification<Venta> deCanal(Long canalId) {
        return (root, query, cb) -> cb.equal(root.get("canal").get("id"), canalId);
    }

    public static Specification<Venta> conId(Long id) {
        return (root, query, cb) -> cb.equal(root.get("id"), id);
    }

    public static Specification<Venta> buscarTexto(String texto) {
        return (root, query, cb) -> {
            String patron = "%" + texto.trim().toLowerCase() + "%";
            Join<Venta, VentaItem> items = root.join("items");
            query.distinct(true);
            return cb.or(
                    cb.like(cb.lower(items.get("perfumeNombre")), patron),
                    cb.like(cb.lower(root.get("nota")), patron));
        };
    }
}