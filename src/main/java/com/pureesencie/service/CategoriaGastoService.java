package com.pureesencie.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.exception.CategoriaGastoDuplicadaException;
import com.pureesencie.exception.CategoriaGastoEnUsoException;
import com.pureesencie.model.CategoriaGasto;
import com.pureesencie.repository.CategoriaGastoRepository;
import com.pureesencie.repository.GastoRepository;

@Service
@Transactional
public class CategoriaGastoService {

    private final CategoriaGastoRepository categoriaGastoRepository;
    private final GastoRepository gastoRepository;

    public CategoriaGastoService(CategoriaGastoRepository categoriaGastoRepository,
            GastoRepository gastoRepository) {
        this.categoriaGastoRepository = categoriaGastoRepository;
        this.gastoRepository = gastoRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaGasto> listar() {
        return categoriaGastoRepository.findAllByOrderByNombreAsc();
    }

    public CategoriaGasto crear(CategoriaGasto categoria) {
        String nombre = categoria.getNombre().trim();
        if (categoriaGastoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new CategoriaGastoDuplicadaException(nombre);
        }
        categoria.setNombre(nombre);
        return categoriaGastoRepository.save(categoria);
    }

    public void eliminar(Long id) {
        CategoriaGasto categoria = categoriaGastoRepository.findById(id).orElse(null);
        if (categoria == null) {
            return;
        }

        long cantidad = gastoRepository.countByCategoriaId(id);
        if (cantidad > 0) {
            throw new CategoriaGastoEnUsoException(
                    "No se puede eliminar \"" + categoria.getNombre() + "\": tiene " + cantidad
                            + " gasto(s) registrado(s)");
        }

        categoriaGastoRepository.delete(categoria);
    }
}