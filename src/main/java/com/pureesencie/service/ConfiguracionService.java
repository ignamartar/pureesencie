package com.pureesencie.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.model.ConfiguracionTienda;
import com.pureesencie.repository.ConfiguracionTiendaRepository;

@Service
@Transactional
public class ConfiguracionService {

    private static final Long ID = 1L;

    private final ConfiguracionTiendaRepository repository;

    public ConfiguracionService(ConfiguracionTiendaRepository repository) {
        this.repository = repository;
    }

    public ConfiguracionTienda obtener() {
        return repository.findById(ID)
                .orElseGet(() -> repository.save(new ConfiguracionTienda()));
    }

    public void actualizar(ConfiguracionTienda datos) {
        ConfiguracionTienda config = obtener();
        config.setTextoRetiro(limpiar(datos.getTextoRetiro()));
        config.setCostoEnvio(datos.getCostoEnvio());
        config.setEnvioGratisDesde(datos.getEnvioGratisDesde());
        config.setEnvioGratisSoloDecants(datos.isEnvioGratisSoloDecants());
        config.setWhatsapp(limpiar(datos.getWhatsapp()));
        config.setEmailNotificaciones(limpiar(datos.getEmailNotificaciones()));
        config.setInstagram(limpiar(datos.getInstagram()));
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}