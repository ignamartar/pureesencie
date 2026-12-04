package com.pureesencie.service;

import java.nio.file.Path;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import com.pureesencie.model.Pedido;

@Service
public class AvisosPedidoService {

    private static final Locale URUGUAY = Locale.of("es", "UY");

    private final EmailService emailService;
    private final ITemplateEngine plantillas;
    private final ConfiguracionService configuracionService;
    private final String urlBase;
    private final String remitente;

    public AvisosPedidoService(EmailService emailService,
            ITemplateEngine plantillas,
            ConfiguracionService configuracionService,
            @Value("${app.url-base}") String urlBase,
            @Value("${spring.mail.username}") String remitente) {
        this.emailService = emailService;
        this.plantillas = plantillas;
        this.configuracionService = configuracionService;
        this.urlBase = urlBase;
        this.remitente = remitente;
    }

    public void pedidoNuevo(Pedido pedido) {
        Context contexto = contexto(pedido);

        emailService.enviarHtml(pedido.getEmail(),
                "Recibimos tu pedido #" + pedido.getId() + " · Pure Esencie",
                plantillas.process("mail/pedido-cliente", contexto));

        emailService.enviarHtml(mailDeLaTienda(),
                "Nuevo pedido #" + pedido.getId() + " · " + pedido.getNombre() + " " + pedido.getApellido(),
                plantillas.process("mail/pedido-tienda", contexto));
    }

    public void comprobanteRecibido(Pedido pedido, Path archivo) {
        emailService.enviarHtml(mailDeLaTienda(),
                "Comprobante del pedido #" + pedido.getId(),
                plantillas.process("mail/comprobante-tienda", contexto(pedido)),
                archivo,
                pedido.getNombreComprobante());
    }

    private Context contexto(Pedido pedido) {
        Context contexto = new Context(URUGUAY);
        contexto.setVariable("pedido", pedido);
        contexto.setVariable("tienda", configuracionService.obtener());
        contexto.setVariable("link", urlBase + "/pedido/" + pedido.getCodigo());
        return contexto;
    }

    private String mailDeLaTienda() {
        String configurado = configuracionService.obtener().getEmailNotificaciones();
        return configurado == null || configurado.isBlank() ? remitente : configurado;
    }
}