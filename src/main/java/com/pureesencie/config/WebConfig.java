package com.pureesencie.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.pureesencie.service.AlmacenamientoImagenesService;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AlmacenamientoImagenesService almacenamiento;

    public WebConfig(AlmacenamientoImagenesService almacenamiento) {
        this.almacenamiento = almacenamiento;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/imagenes/**")
                .addResourceLocations(almacenamiento.getDirectorio().toUri().toString());
    }
}