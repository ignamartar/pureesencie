package com.pureesencie.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.exception.NotaEnUsoException;
import com.pureesencie.exception.NotaDuplicadaException;
import com.pureesencie.model.Nota;
import com.pureesencie.repository.NotaRepository;
import com.pureesencie.repository.PerfumeRepository;

@Service
@Transactional
public class NotaService {

    private final PerfumeRepository perfumeRepository;
    private final NotaRepository notaRepository;

    public NotaService(PerfumeRepository perfumeRepository, NotaRepository notaRepository) {
        this.perfumeRepository = perfumeRepository;
        this.notaRepository = notaRepository;
    }

    @Transactional(readOnly = true)
    public List<Nota> listar() {
        return notaRepository.findAllByOrderByNombreAsc();
    }

    public Nota crear(Nota nota) {
        String nombre = nota.getNombre().trim();
        if (notaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new NotaDuplicadaException(nombre);
        }
        nota.setNombre(nombre);
        return notaRepository.save(nota);
    }

    public void eliminar(Long id) {
        Nota nota = notaRepository.findById(id).orElse(null);
        if (nota == null) {
            return;
        }

        long cantidad = perfumeRepository.countByNotasNotaId(id);
        if (cantidad > 0) {
            throw new NotaEnUsoException(nota.getNombre(), cantidad);
        }

        notaRepository.delete(nota);
    }
}