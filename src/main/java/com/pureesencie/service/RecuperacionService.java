package com.pureesencie.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.exception.TokenInvalidoException;
import com.pureesencie.model.TokenRecuperacion;
import com.pureesencie.model.Usuario;
import com.pureesencie.repository.TokenRecuperacionRepository;
import com.pureesencie.repository.UsuarioRepository;
import com.pureesencie.util.Tokens;

@Service
@Transactional
public class RecuperacionService {

    private static final int MINUTOS_VIGENCIA = 30;

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacionRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final String urlBase;

    public RecuperacionService(UsuarioRepository usuarioRepository,
            TokenRecuperacionRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            @Value("${app.url-base}") String urlBase) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.urlBase = urlBase;
    }

    public void solicitar(String email) {
        Optional<Usuario> encontrado = usuarioRepository.findByEmailIgnoreCase(email.trim());
        if (encontrado.isEmpty() || !encontrado.get().isActivo()) {
            return;
        }
        Usuario usuario = encontrado.get();

        tokenRepository.deleteByUsuario(usuario);

        String token = Tokens.generar();
        tokenRepository.save(new TokenRecuperacion(Tokens.hashear(token), usuario,
                LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA)));

        String link = urlBase + "/admin/restablecer?token=" + token;
        String texto = """
                Hola %s,

                Pediste restablecer tu contraseña del panel de Pure Esencie.
                Entrá a este link para elegir una nueva (vence en %d minutos):

                %s

                Si no fuiste vos, ignorá este mail: tu contraseña no cambia.
                """.formatted(usuario.getNombre(), MINUTOS_VIGENCIA, link);

        emailService.enviar(usuario.getEmail(), "Restablecer contraseña - Pure Esencie", texto);
    }

    @Transactional(readOnly = true)
    public boolean esTokenValido(String token) {
        return buscarVigente(token).isPresent();
    }

    public void restablecer(String token, String nueva) {
        TokenRecuperacion tokenRecuperacion = buscarVigente(token)
                .orElseThrow(TokenInvalidoException::new);
        tokenRecuperacion.getUsuario().setContrasenia(passwordEncoder.encode(nueva));
        tokenRecuperacion.marcarUsado();
    }

    private Optional<TokenRecuperacion> buscarVigente(String token) {
        return tokenRepository.findByTokenHash(Tokens.hashear(token))
                .filter(TokenRecuperacion::estaVigente);
    }
}