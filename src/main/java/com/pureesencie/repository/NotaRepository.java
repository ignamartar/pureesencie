package com.pureesencie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pureesencie.model.Nota;

public interface NotaRepository extends JpaRepository<Nota, Long> {

    List<Nota> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}