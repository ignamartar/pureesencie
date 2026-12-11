package com.pureesencie.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.pureesencie.exception.ComprobanteInvalidoException;

@Service
public class AlmacenamientoComprobantesService {

    private static final Map<String, String> TIPOS_PERMITIDOS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "application/pdf", ".pdf");

    private final Path directorio;

    public AlmacenamientoComprobantesService(@Value("${app.comprobantes.directorio}") String directorio) {
        this.directorio = Paths.get(directorio).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.directorio);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear la carpeta de comprobantes", e);
        }
    }

    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ComprobanteInvalidoException("Elegí el archivo del comprobante");
        }
        String extension = TIPOS_PERMITIDOS.get(archivo.getContentType());
        if (extension == null) {
            throw new ComprobanteInvalidoException(
                    "El comprobante tiene que ser una imagen (JPG, PNG o WEBP) o un PDF");
        }

        String nombre = UUID.randomUUID() + extension;
        try (InputStream contenido = archivo.getInputStream()) {
            Files.copy(contenido, directorio.resolve(nombre));
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el comprobante", e);
        }
        return nombre;
    }

    public Path ruta(String nombre) {
        return directorio.resolve(nombre).normalize();
    }

    public String tipo(String nombre) {
        return TIPOS_PERMITIDOS.entrySet().stream()
                .filter(tipo -> nombre.endsWith(tipo.getValue()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse("application/octet-stream");
    }

}