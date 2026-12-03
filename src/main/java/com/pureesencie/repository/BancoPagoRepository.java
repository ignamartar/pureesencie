package com.pureesencie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pureesencie.model.BancoPago;

public interface BancoPagoRepository extends JpaRepository<BancoPago, Long> {

    List<BancoPago> findAllByOrderByNombreAsc();

    List<BancoPago> findByActivoTrueOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}