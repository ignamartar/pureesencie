package com.pureesencie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pureesencie.model.CuentaBancaria;

public interface CuentaBancariaRepository extends JpaRepository<CuentaBancaria, Long> {

    List<CuentaBancaria> findAllByOrderByBancoAsc();

    List<CuentaBancaria> findByActivaTrueOrderByBancoAsc();
}