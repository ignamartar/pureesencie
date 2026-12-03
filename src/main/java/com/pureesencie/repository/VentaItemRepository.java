package com.pureesencie.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pureesencie.dto.TotalPorNombre;
import com.pureesencie.model.VentaItem;

public interface VentaItemRepository extends JpaRepository<VentaItem, Long> {

    boolean existsByPresentacionId(Long presentacionId);

    @Query("""
            SELECT SUM(i.precioUnitario * i.cantidad)
            FROM VentaItem i
            WHERE i.venta.fecha BETWEEN :desde AND :hasta
            """)
    BigDecimal sumarSubtotal(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("""
            SELECT new com.pureesencie.dto.TotalPorNombre(
                v.canal.nombre, SUM(i.precioUnitario * i.cantidad), COUNT(DISTINCT v.id))
            FROM VentaItem i JOIN i.venta v
            WHERE v.fecha BETWEEN :desde AND :hasta
            GROUP BY v.canal.nombre
            ORDER BY SUM(i.precioUnitario * i.cantidad) DESC
            """)
    List<TotalPorNombre> totalesPorCanal(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("""
            SELECT new com.pureesencie.dto.TotalPorNombre(
                i.perfumeNombre, SUM(i.precioUnitario * i.cantidad), SUM(i.cantidad))
            FROM VentaItem i
            WHERE i.venta.fecha BETWEEN :desde AND :hasta
            GROUP BY i.perfumeNombre
            ORDER BY SUM(i.cantidad) DESC
            """)
    List<TotalPorNombre> masVendidos(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta,
            Pageable pageable);
}