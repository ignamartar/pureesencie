package com.pureesencie.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.exception.TokenInvalidoException;
import com.pureesencie.model.Invitacion;
import com.pureesencie.model.Usuario;
import com.pureesencie.repository.InvitacionRepository;
import com.pureesencie.repository.UsuarioRepository;
import com.pureesencie.util.Tokens;

@Service
@Transactional
public class InvitacionService {

    private static final int HORAS_VIGENCIA = 48;

    private final InvitacionRepository invitacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final String urlBase;

    public InvitacionService(InvitacionRepository invitacionRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            @Value("${app.url-base}") String urlBase) {
        this.invitacionRepository = invitacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.urlBase = urlBase;
    }

    @Transactional(readOnly = true)
    public List<Invitacion> listar() {
        return invitacionRepository.findAllByOrderByIdDesc();
    }

    public void invitar(String nombre, String email) {
        String emailLimpio = email.trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailLimpio)) {
            throw new OperacionNoPermitidaException("Ya existe un usuario con ese mail");
        }

        Invitacion invitacion = invitacionRepository.findByEmailIgnoreCase(emailLimpio)
                .orElseGet(() -> new Invitacion(nombre.trim(), emailLimpio));
        invitacion.setNombre(nombre.trim());

        String token = Tokens.generar();
        invitacion.renovar(Tokens.hashear(token), vencimiento());
        invitacionRepository.save(invitacion);

        enviarMail(invitacion, token);
    }

    public void reenviar(Long id) {
        Invitacion invitacion = buscar(id);
        String token = Tokens.generar();
        invitacion.renovar(Tokens.hashear(token), vencimiento());
        enviarMail(invitacion, token);
    }

    public void cancelar(Long id) {
        invitacionRepository.delete(buscar(id));
    }

    @Transactional(readOnly = true)
    public Optional<Invitacion> buscarVigente(String token) {
        return invitacionRepository.findByTokenHash(Tokens.hashear(token))
                .filter(Invitacion::estaVigente);
    }

    public void aceptar(String token, String contrasenia) {
        Invitacion invitacion = buscarVigente(token).orElseThrow(TokenInvalidoException::new);
        if (usuarioRepository.existsByEmailIgnoreCase(invitacion.getEmail())) {
            throw new OperacionNoPermitidaException("Ya existe un usuario con ese mail");
        }
        usuarioRepository.save(new Usuario(invitacion.getNombre(), invitacion.getEmail(),
                passwordEncoder.encode(contrasenia)));
        invitacionRepository.delete(invitacion);
    }

    private Invitacion buscar(Long id) {
        return invitacionRepository.findById(id)
                .orElseThrow(() -> new OperacionNoPermitidaException("La invitación ya no existe"));
    }

    private LocalDateTime vencimiento() {
        return LocalDateTime.now().plusHours(HORAS_VIGENCIA);
    }

    private void enviarMail(Invitacion invitacion, String token) {
        String link = urlBase + "/admin/invitacion?token=" + token;
        String texto = """
                Hola %s,

                Te invitaron a administrar la tienda Pure Esencie.
                Entrá a este link para crear tu contraseña (vence en %d horas):

                %s

                Para entrar al panel vas a usar este mail: %s
                """.formatted(invitacion.getNombre(), HORAS_VIGENCIA, link, invitacion.getEmail());

        emailService.enviar(invitacion.getEmail(), "Invitación al panel de Pure Esencie", texto);
    }
}