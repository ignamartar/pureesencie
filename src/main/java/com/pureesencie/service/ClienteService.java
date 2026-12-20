package com.pureesencie.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import com.pureesencie.dto.CheckoutForm;
import com.pureesencie.dto.DatosClienteForm;
import com.pureesencie.dto.DireccionForm;
import com.pureesencie.dto.RegistroForm;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.model.Cliente;
import com.pureesencie.model.TipoEntrega;
import com.pureesencie.repository.CarritoItemRepository;
import com.pureesencie.repository.ClienteRepository;
import com.pureesencie.repository.PedidoRepository;
import com.pureesencie.util.Tokens;

@Service
@Transactional
public class ClienteService {

    private static final Duration VIGENCIA_VERIFICACION = Duration.ofHours(24);
    private static final Duration VIGENCIA_RECUPERACION = Duration.ofHours(1);

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final CarritoItemRepository carritoItemRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final ITemplateEngine plantillas;
    private final String urlBase;

    public ClienteService(ClienteRepository clienteRepository,
            PedidoRepository pedidoRepository,
            CarritoItemRepository carritoItemRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            ITemplateEngine plantillas,
            @Value("${app.url-base}") String urlBase) {
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.carritoItemRepository = carritoItemRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.plantillas = plantillas;
        this.urlBase = urlBase;
    }

    public void registrar(RegistroForm form) {
        String email = form.getEmail().trim().toLowerCase();
        String hash = passwordEncoder.encode(form.getContrasenia());

        Cliente cliente = clienteRepository.findByEmail(email).orElse(null);
        if (cliente != null && cliente.isVerificado()) {
            throw new OperacionNoPermitidaException("Ya hay una cuenta con ese mail. Probá ingresar.");
        }

        if (cliente == null) {
            cliente = new Cliente(form.getNombre(), form.getApellido(), email, hash);
        } else {
            // Se había registrado pero nunca verificó: actualizamos y reenviamos
            cliente.actualizarRegistro(form.getNombre(), form.getApellido(), hash);
        }
        enviarVerificacion(clienteRepository.save(cliente));
    }

    /** Devuelve true si el link era válido */
    public boolean verificar(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        return clienteRepository.findByVerificacionHash(Tokens.hashear(token))
                .filter(Cliente::verificacionVigente)
                .map(cliente -> {
                    cliente.marcarVerificado();
                    pedidoRepository.vincularPorEmail(cliente, cliente.getEmail());
                    return true;
                })
                .orElse(false);
    }

    public void reenviarVerificacion(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        clienteRepository.findByEmail(email.trim().toLowerCase())
                .filter(cliente -> !cliente.isVerificado())
                .ifPresent(this::enviarVerificacion);
    }

    // ===== Mi cuenta =====

    @Transactional(readOnly = true)
    public Cliente buscarPorEmail(String email) {
        return clienteRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("No existe el cliente " + email));
    }

    public Cliente actualizarDatos(String email, DatosClienteForm form) {
        Cliente cliente = buscarPorEmail(email);
        cliente.actualizarDatos(form.getNombre(), form.getApellido(), form.getTelefono());
        return cliente;
    }

    public void actualizarDireccion(String email, DireccionForm form) {
        Cliente cliente = buscarPorEmail(email);
        cliente.actualizarDireccion(form.getCalle(), form.getNumeroPuerta(), form.getApartamento(),
                form.getLocalidad(), form.getDepartamento(), form.getIndicaciones());
    }

    public void cambiarContrasenia(String email, String actual, String nueva) {
        Cliente cliente = buscarPorEmail(email);
        if (!passwordEncoder.matches(actual, cliente.getContrasenia())) {
            throw new OperacionNoPermitidaException("La contraseña actual no es correcta");
        }
        cliente.cambiarContrasenia(passwordEncoder.encode(nueva));
    }

    public void completarDesdeCompra(String email, CheckoutForm form) {
        Cliente cliente = buscarPorEmail(email);
        if (cliente.getTelefono() == null) {
            cliente.actualizarDatos(cliente.getNombre(), cliente.getApellido(), form.getTelefono());
        }
        if (!cliente.tieneDireccion() && form.getEntrega() == TipoEntrega.ENVIO) {
            cliente.actualizarDireccion(form.getCalle(), form.getNumeroPuerta(), form.getApartamento(),
                    form.getLocalidad(), form.getDepartamento(), form.getIndicaciones());
        }
    }

    private void enviarVerificacion(Cliente cliente) {
        String token = Tokens.generar();
        cliente.nuevaVerificacion(Tokens.hashear(token), LocalDateTime.now().plus(VIGENCIA_VERIFICACION));

        Context contexto = new Context(Locale.of("es", "UY"));
        contexto.setVariable("nombre", cliente.getNombre());
        contexto.setVariable("link", urlBase + "/verificar?token=" + token);

        emailService.enviarHtml(cliente.getEmail(),
                "Confirmá tu cuenta · Pure Esencie",
                plantillas.process("mail/verificar-cuenta", contexto));
    }

    // ===== Olvidé mi contraseña =====

    public void enviarRecuperacion(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        clienteRepository.findByEmail(email.trim().toLowerCase()).ifPresent(cliente -> {
            String token = Tokens.generar();
            cliente.nuevaRecuperacion(Tokens.hashear(token), LocalDateTime.now().plus(VIGENCIA_RECUPERACION));

            Context contexto = new Context(Locale.of("es", "UY"));
            contexto.setVariable("nombre", cliente.getNombre());
            contexto.setVariable("link", urlBase + "/restablecer?token=" + token);

            emailService.enviarHtml(cliente.getEmail(),
                    "Restablecer tu contraseña · Pure Esencie",
                    plantillas.process("mail/restablecer-cliente", contexto));
        });
    }

    @Transactional(readOnly = true)
    public boolean recuperacionValida(String token) {
        return buscarPorRecuperacion(token).isPresent();
    }

    /** Devuelve false si el link no es válido o venció */
    public boolean restablecer(String token, String nueva) {
        return buscarPorRecuperacion(token)
                .map(cliente -> {
                    cliente.restablecerContrasenia(passwordEncoder.encode(nueva));
                    pedidoRepository.vincularPorEmail(cliente, cliente.getEmail());
                    return true;
                })
                .orElse(false);
    }

    private Optional<Cliente> buscarPorRecuperacion(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return clienteRepository.findByRecuperacionHash(Tokens.hashear(token))
                .filter(Cliente::recuperacionVigente);
    }

    // ===== Borrar cuenta =====

    public void eliminarCuenta(String email, String contrasenia) {
        Cliente cliente = buscarPorEmail(email);
        if (contrasenia == null || !passwordEncoder.matches(contrasenia, cliente.getContrasenia())) {
            throw new OperacionNoPermitidaException("La contraseña no es correcta");
        }
        pedidoRepository.desvincularCliente(cliente);
        carritoItemRepository.borrarDeCliente(cliente);
        clienteRepository.delete(cliente);
    }
}