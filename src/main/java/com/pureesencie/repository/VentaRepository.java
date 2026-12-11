package com.pureesencie.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pureesencie.model.Pedido;
import com.pureesencie.model.Venta;

public interface VentaRepository extends JpaRepository<Venta, Long>, JpaSpecificationExecutor<Venta> {
    List<Venta> findAllByOrderByFechaDescIdDesc();

    long countByCanalId(Long canalId);

    @Query("SELECT SUM(v.comision) FROM Venta v WHERE v.fecha BETWEEN :desde AND :hasta")
    BigDecimal sumarComisiones(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    long countByFechaBetween(LocalDate desde, LocalDate hasta);

    Optional<Venta> findFirstByOrderByFechaAsc();

    Optional<Venta> findByPedido(Pedido pedido);
}