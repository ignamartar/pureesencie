package com.pureesencie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pureesencie.model.CategoriaGasto;

public interface CategoriaGastoRepository extends JpaRepository<CategoriaGasto, Long> {

    List<CategoriaGasto> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}