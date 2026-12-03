package com.pureesencie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.pureesencie.model.Marca;

public interface MarcaRepository extends JpaRepository<Marca, Long> {

    List<Marca> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    @Query("SELECT DISTINCT m FROM Perfume p JOIN p.marca m WHERE p.activo = true ORDER BY m.nombre")
    List<Marca> findConPerfumesActivos();
}