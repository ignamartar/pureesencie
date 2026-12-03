package com.pureesencie.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.model.BancoPago;
import com.pureesencie.repository.BancoPagoRepository;

@Service
@Transactional
public class BancoPagoService {

    private final BancoPagoRepository repository;

    public BancoPagoService(BancoPagoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<BancoPago> listar() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<BancoPago> listarActivos() {
        return repository.findByActivoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public boolean existe(String nombre) {
        return repository.existsByNombreIgnoreCase(nombre.trim());
    }

    public BancoPago crear(BancoPago banco) {
        banco.setNombre(banco.getNombre().trim());
        banco.setLink(banco.getLink().trim());
        return repository.save(banco);
    }

    public void cambiarEstado(Long id) {
        repository.findById(id).ifPresent(b -> b.setActivo(!b.isActivo()));
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}