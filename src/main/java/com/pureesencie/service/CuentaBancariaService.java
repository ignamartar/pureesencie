package com.pureesencie.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.model.CuentaBancaria;
import com.pureesencie.repository.CuentaBancariaRepository;

@Service
@Transactional
public class CuentaBancariaService {

    private final CuentaBancariaRepository repository;

    public CuentaBancariaService(CuentaBancariaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CuentaBancaria> listar() {
        return repository.findAllByOrderByBancoAsc();
    }

    @Transactional(readOnly = true)
    public List<CuentaBancaria> listarActivas() {
        return repository.findByActivaTrueOrderByBancoAsc();
    }

    public CuentaBancaria crear(CuentaBancaria cuenta) {
        cuenta.setBanco(cuenta.getBanco().trim());
        cuenta.setTitular(cuenta.getTitular().trim());
        cuenta.setNumero(cuenta.getNumero().trim());
        if (cuenta.getLinkEbanking() != null && cuenta.getLinkEbanking().isBlank()) {
            cuenta.setLinkEbanking(null);
        }
        return repository.save(cuenta);
    }

    public void cambiarEstado(Long id) {
        repository.findById(id).ifPresent(cuenta -> cuenta.setActiva(!cuenta.isActiva()));
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}