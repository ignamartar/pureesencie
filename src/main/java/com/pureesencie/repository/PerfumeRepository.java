package com.pureesencie.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.pureesencie.model.Perfume;

public interface PerfumeRepository extends JpaRepository<Perfume, Long>, JpaSpecificationExecutor<Perfume> {
    List<Perfume> findByActivoTrue();

    List<Perfume> findTop8ByActivoTrueOrderByIdDesc();

    List<Perfume> findByActivoTrueAndDestacadoTrueOrderByIdDesc();

    Optional<Perfume> findByIdAndActivoTrue(Long id);

    Optional<Perfume> findBySlugAndActivoTrue(String slug);

    List<Perfume> findBySlugIsNull();

    boolean existsBySlugAndIdNot(String slug, Long id);

    long countByMarcaId(Long marcaId);

    long countByNotasNotaId(Long notaId);
}