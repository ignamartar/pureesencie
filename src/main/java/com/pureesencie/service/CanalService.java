package com.pureesencie.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.exception.CanalDuplicadoException;
import com.pureesencie.exception.CanalEnUsoException;
import com.pureesencie.model.Canal;
import com.pureesencie.repository.CanalRepository;
import com.pureesencie.repository.VentaRepository;

@Service
@Transactional
public class CanalService {

    private final CanalRepository canalRepository;
    private final VentaRepository ventaRepository;

    public CanalService(CanalRepository canalRepository, VentaRepository ventaRepository) {
        this.canalRepository = canalRepository;
        this.ventaRepository = ventaRepository;
    }

    @Transactional(readOnly = true)
    public List<Canal> listar() {
        return canalRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Canal> listarParaVentaManual() {
        return canalRepository.findBySistemaFalseOrderByNombreAsc();
    }

    public Canal crear(Canal canal) {
        String nombre = canal.getNombre().trim();
        if (canalRepository.existsByNombreIgnoreCase(nombre)) {
            throw new CanalDuplicadoException(nombre);
        }
        canal.setNombre(nombre);
        return canalRepository.save(canal);
    }

    public void eliminar(Long id) {
        Canal canal = canalRepository.findById(id).orElse(null);
        if (canal == null) {
            return;
        }

        if (canal.isSistema()) {
            throw new CanalEnUsoException(
                    "El canal \"" + canal.getNombre() + "\" es del sistema y no se puede eliminar");
        }

        long cantidad = ventaRepository.countByCanalId(id);
        if (cantidad > 0) {
            throw new CanalEnUsoException(
                    "No se puede eliminar \"" + canal.getNombre() + "\": tiene " + cantidad
                            + " venta(s) registrada(s)");
        }
        canalRepository.delete(canal);
    }
}