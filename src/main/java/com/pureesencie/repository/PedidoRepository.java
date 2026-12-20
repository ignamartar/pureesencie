package com.pureesencie.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pureesencie.model.Cliente;
import com.pureesencie.model.EstadoPedido;
import com.pureesencie.model.MedioPago;
import com.pureesencie.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByCodigo(String codigo);

    @Query("""
            select p from Pedido p
            where p.estado in :estados
              and (:texto = ''
                   or lower(concat(p.nombre, ' ', p.apellido)) like :patron
                   or lower(p.email) like :patron)
            order by p.fecha desc
            """)
    List<Pedido> buscar(@Param("estados") Collection<EstadoPedido> estados,
            @Param("texto") String texto,
            @Param("patron") String patron);

    @Query("""
            select count(p) from Pedido p
            where p.estado in :estados
            or (p.estado = :pendiente and p.medioPago = :efectivo)
            """)
    long contarPorAtender(@Param("estados") Collection<EstadoPedido> estados,
            @Param("pendiente") EstadoPedido pendiente,
            @Param("efectivo") MedioPago efectivo);

    List<Pedido> findByClienteOrderByFechaDesc(Cliente cliente);

    @Modifying
    @Query("update Pedido p set p.cliente = :cliente where p.cliente is null and lower(p.email) = :email")
    int vincularPorEmail(@Param("cliente") Cliente cliente, @Param("email") String email);

    @Modifying
    @Query("update Pedido p set p.cliente = null where p.cliente = :cliente")
    void desvincularCliente(@Param("cliente") Cliente cliente);
}
