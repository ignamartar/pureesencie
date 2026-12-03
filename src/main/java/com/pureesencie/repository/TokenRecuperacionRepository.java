package com.pureesencie.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pureesencie.model.TokenRecuperacion;
import com.pureesencie.model.Usuario;

public interface TokenRecuperacionRepository extends JpaRepository<TokenRecuperacion, Long> {

    Optional<TokenRecuperacion> findByTokenHash(String tokenHash);

    void deleteByUsuario(Usuario usuario);
}