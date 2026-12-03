package com.pureesencie.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pureesencie.model.Invitacion;

public interface InvitacionRepository extends JpaRepository<Invitacion, Long> {

    Optional<Invitacion> findByTokenHash(String tokenHash);

    Optional<Invitacion> findByEmailIgnoreCase(String email);

    List<Invitacion> findAllByOrderByIdDesc();
}