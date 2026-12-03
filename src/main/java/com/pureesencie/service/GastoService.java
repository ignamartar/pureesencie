package com.pureesencie.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.model.Gasto;
import com.pureesencie.repository.GastoRepository;

@Service
@Transactional
public class GastoService {

    private final GastoRepository gastoRepository;

    public GastoService(GastoRepository gastoRepository) {
        this.gastoRepository = gastoRepository;
    }

    @Transactional(readOnly = true)
    public List<Gasto> listar() {
        return gastoRepository.findAllByOrderByFechaDescIdDesc();
    }

    public Gasto crear(Gasto gasto) {
        if (gasto.getDescripcion() != null) {
            gasto.setDescripcion(gasto.getDescripcion().trim());
        }
        return gastoRepository.save(gasto);
    }

    public void eliminar(Long id) {
        gastoRepository.deleteById(id);
    }
}