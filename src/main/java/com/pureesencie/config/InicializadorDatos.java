package com.pureesencie.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.pureesencie.service.PerfumeService;
import com.pureesencie.service.UsuarioService;

@Component
public class InicializadorDatos implements ApplicationRunner {

    private final PerfumeService perfumeService;
    private final UsuarioService usuarioService;
    private final String adminEmail;
    private final String adminContrasenia;

    public InicializadorDatos(PerfumeService perfumeService,
            UsuarioService usuarioService,
            @Value("${admin.email}") String adminEmail,
            @Value("${admin.password}") String adminContrasenia) {
        this.perfumeService = perfumeService;
        this.usuarioService = usuarioService;
        this.adminEmail = adminEmail;
        this.adminContrasenia = adminContrasenia;
    }

    @Override
    public void run(ApplicationArguments args) {
        perfumeService.completarSlugsFaltantes();
        usuarioService.crearAdminInicialSiNoHay(adminEmail, adminContrasenia);
    }
}