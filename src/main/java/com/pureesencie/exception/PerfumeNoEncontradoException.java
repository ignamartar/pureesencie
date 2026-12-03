package com.pureesencie.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class PerfumeNoEncontradoException extends RuntimeException {

    public PerfumeNoEncontradoException(Long id) {
        super("No se encontró el perfume con id " + id);
    }

    public PerfumeNoEncontradoException(String slug) {
        super("No se encontró el perfume \"" + slug + "\"");
    }
}