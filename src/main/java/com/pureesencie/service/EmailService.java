package com.pureesencie.service;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String remitente;

    public EmailService(JavaMailSender mailSender,
            @Value("${spring.mail.username}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    // Texto plano, en el momento (lo usan "Olvidé mi contraseña", las invitaciones
    // y el mail de prueba)
    public void enviar(String para, String asunto, String texto) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom("Pure Esencie <" + remitente + ">");
        mensaje.setTo(para);
        mensaje.setSubject(asunto);
        mensaje.setText(texto);
        mailSender.send(mensaje);
    }

    // HTML, en segundo plano (avisos de pedidos)
    @Async
    public void enviarHtml(String para, String asunto, String html) {
        enviarHtml(para, asunto, html, null, null);
    }

    @Async
    public void enviarHtml(String para, String asunto, String html, Path adjunto, String nombreAdjunto) {
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, adjunto != null, "UTF-8");
            helper.setFrom(remitente, "Pure Esencie");
            helper.setTo(para);
            helper.setSubject(asunto);
            helper.setText(html, true);
            if (adjunto != null) {
                helper.addAttachment(nombreAdjunto, new FileSystemResource(adjunto));
            }
            mailSender.send(mensaje);
        } catch (Exception e) {
            log.error("No se pudo enviar el mail \"{}\" a {}", asunto, para, e);
        }
    }
}