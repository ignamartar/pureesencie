package com.pureesencie.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pureesencie.model.Canal;

public interface CanalRepository extends JpaRepository<Canal, Long> {

    List<Canal> findAllByOrderByNombreAsc();

    List<Canal> findBySistemaFalseOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    Optional<Canal> findFirstBySistemaTrue();
}