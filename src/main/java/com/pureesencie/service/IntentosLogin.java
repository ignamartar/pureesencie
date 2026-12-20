package com.pureesencie.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/** Cuenta los intentos fallidos de login por mail y bloquea temporalmente */
@Component
public class IntentosLogin {

    private static final int MAXIMO_FALLOS = 5;
    private static final Duration BLOQUEO = Duration.ofMinutes(15);

    private record Registro(int fallos, Instant ultimo) {
    }

    private final Map<String, Registro> registros = new ConcurrentHashMap<>();

    public void registrarFallo(String usuario) {
        String clave = normalizar(usuario);
        if (clave == null) {
            return;
        }
        registros.merge(clave, new Registro(1, Instant.now()),
                (anterior, nuevo) -> vencido(anterior)
                        ? nuevo
                        : new Registro(anterior.fallos() + 1, Instant.now()));
    }

    public boolean estaBloqueado(String usuario) {
        String clave = normalizar(usuario);
        if (clave == null) {
            return false;
        }
        Registro registro = registros.get(clave);
        if (registro == null) {
            return false;
        }
        if (vencido(registro)) {
            registros.remove(clave);
            return false;
        }
        return registro.fallos() >= MAXIMO_FALLOS;
    }

    public void limpiar(String usuario) {
        String clave = normalizar(usuario);
        if (clave != null) {
            registros.remove(clave);
        }
    }

    private boolean vencido(Registro registro) {
        return registro.ultimo().plus(BLOQUEO).isBefore(Instant.now());
    }

    private String normalizar(String usuario) {
        return usuario == null || usuario.isBlank() ? null : usuario.trim().toLowerCase();
    }
}