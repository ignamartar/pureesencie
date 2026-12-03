package com.pureesencie.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.exception.MarcaDuplicadaException;
import com.pureesencie.exception.MarcaEnUsoException;
import com.pureesencie.model.Marca;
import com.pureesencie.model.TipoPerfume;
import com.pureesencie.repository.MarcaRepository;
import com.pureesencie.repository.PerfumeRepository;

@Service
@Transactional
public class MarcaService {

    private final MarcaRepository marcaRepository;
    private final PerfumeRepository perfumeRepository;

    public MarcaService(MarcaRepository marcaRepository, PerfumeRepository perfumeRepository) {
        this.marcaRepository = marcaRepository;
        this.perfumeRepository = perfumeRepository;
    }

    @Transactional(readOnly = true)
    public List<Marca> listar() {
        return marcaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Marca> listarConPerfumes() {
        return marcaRepository.findConPerfumesActivos();
    }

    @Transactional(readOnly = true)
    public Map<String, List<Marca>> agruparPorLetra() {
        return marcaRepository.findConPerfumesActivos().stream()
                .collect(Collectors.groupingBy(
                        m -> m.getNombre().substring(0, 1).toUpperCase(),
                        TreeMap::new,
                        Collectors.toList()));
    }

    public Marca crear(Marca marca) {
        String nombre = marca.getNombre().trim();
        if (marcaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new MarcaDuplicadaException(nombre);
        }
        marca.setNombre(nombre);
        return marcaRepository.save(marca);
    }

        public String cambiarTipo(Long id, TipoPerfume tipo) {
        Marca marca = marcaRepository.findById(id).orElseThrow();
        marca.setTipo(tipo);
        return marca.getNombre();
    }

    public void eliminar(Long id) {
        Marca marca = marcaRepository.findById(id).orElse(null);
        if (marca == null) {
            return;
        }

        long cantidad = perfumeRepository.countByMarcaId(id);
        if (cantidad > 0) {
            throw new MarcaEnUsoException(marca.getNombre(), cantidad);
        }

        marcaRepository.delete(marca);
    }
}