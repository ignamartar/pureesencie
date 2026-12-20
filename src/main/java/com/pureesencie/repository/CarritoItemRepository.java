package com.pureesencie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pureesencie.model.CarritoItem;
import com.pureesencie.model.Cliente;

public interface CarritoItemRepository extends JpaRepository<CarritoItem, Long> {

    List<CarritoItem> findByClienteEmail(String email);

    @Modifying
    @Query("delete from CarritoItem i where i.cliente = :cliente")
    void borrarDeCliente(@Param("cliente") Cliente cliente);
}