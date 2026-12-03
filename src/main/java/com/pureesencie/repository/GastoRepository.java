package com.pureesencie.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pureesencie.dto.TotalPorNombre;
import com.pureesencie.model.Gasto;

public interface GastoRepository extends JpaRepository<Gasto, Long> {

    List<Gasto> findAllByOrderByFechaDescIdDesc();

    long countByCategoriaId(Long categoriaId);

    @Query("SELECT SUM(g.monto) FROM Gasto g WHERE g.fecha BETWEEN :desde AND :hasta")
    BigDecimal sumarMontos(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("""
            SELECT new com.pureesencie.dto.TotalPorNombre(g.categoria.nombre, SUM(g.monto), COUNT(g))
            FROM Gasto g
            WHERE g.fecha BETWEEN :desde AND :hasta
            GROUP BY g.categoria.nombre
            ORDER BY SUM(g.monto) DESC
            """)
    List<TotalPorNombre> totalesPorCategoria(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    Optional<Gasto> findFirstByOrderByFechaAsc();
}