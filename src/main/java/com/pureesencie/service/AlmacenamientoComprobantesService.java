package com.pureesencie.service;

import java.io.IOException;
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
        String tipo = archivo.getContentType();
        String extension = TIPOS_PERMITIDOS.get(tipo);
        if (extension == null) {
            throw new ComprobanteInvalidoException(
                    "El comprobante tiene que ser una imagen (JPG, PNG o WEBP) o un PDF");
        }

        byte[] contenido;
        try {
            contenido = archivo.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el comprobante", e);
        }
        if (!contenidoCoincide(contenido, tipo)) {
            throw new ComprobanteInvalidoException("El archivo no parece ser una imagen o un PDF válido");
        }

        String nombre = UUID.randomUUID() + extension;
        try {
            Files.write(directorio.resolve(nombre), contenido);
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

    // ===== Revisar que el contenido coincida con el tipo =====

    /**
     * Cada formato empieza con unos bytes fijos ("firma"): así se reconoce el
     * archivo real
     */
    private static boolean contenidoCoincide(byte[] contenido, String tipo) {
        return switch (tipo) {
            case "image/jpeg" -> empiezaCon(contenido, 0xFF, 0xD8, 0xFF);
            case "image/png" -> empiezaCon(contenido, 0x89, 0x50, 0x4E, 0x47);
            case "application/pdf" -> empiezaCon(contenido, 0x25, 0x50, 0x44, 0x46); // "%PDF"
            case "image/webp" -> empiezaCon(contenido, 'R', 'I', 'F', 'F')
                    && contenido.length >= 12
                    && contenido[8] == 'W' && contenido[9] == 'E' && contenido[10] == 'B' && contenido[11] == 'P';
            default -> false;
        };
    }

    private static boolean empiezaCon(byte[] contenido, int... firma) {
        if (contenido.length < firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if ((contenido[i] & 0xFF) != firma[i]) {
                return false;
            }
        }
        return true;
    }

}