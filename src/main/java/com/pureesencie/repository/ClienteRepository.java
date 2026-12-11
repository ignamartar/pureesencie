package com.pureesencie.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pureesencie.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByEmail(String email);

    Optional<Cliente> findByVerificacionHash(String verificacionHash);

    Optional<Cliente> findByRecuperacionHash(String recuperacionHash);
}