package com.pureesencie.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.pureesencie.exception.ImagenInvalidaException;

@Service
public class AlmacenamientoImagenesService {

    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");

    private final Path directorio;

    public AlmacenamientoImagenesService(@Value("${app.imagenes.directorio}") String directorio) {
        this.directorio = Paths.get(directorio).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.directorio);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear la carpeta de imágenes", e);
        }
    }

    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ImagenInvalidaException("Seleccioná un archivo");
        }

        String tipo = archivo.getContentType();
        if (!TIPOS_PERMITIDOS.contains(tipo)) {
            throw new ImagenInvalidaException("Solo se permiten imágenes JPG, PNG o WEBP");
        }

        String extension = switch (tipo) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String nombre = UUID.randomUUID() + extension;

        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, directorio.resolve(nombre));
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la imagen", e);
        }
        return nombre;
    }

    public void eliminar(String nombreArchivo) {
        try {
            Files.deleteIfExists(directorio.resolve(nombreArchivo));
        } catch (IOException e) {
            // Si no se puede borrar el archivo, no frenamos la operación
        }
    }

    public Path getDirectorio() {
        return directorio;
    }
}