package com.pureesencie.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.exception.ContraseniaIncorrectaException;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.model.Usuario;
import com.pureesencie.repository.UsuarioRepository;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void crearAdminInicialSiNoHay(String email, String contrasenia) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        Usuario admin = new Usuario("Administrador", email, passwordEncoder.encode(contrasenia));
        admin.marcarComoPropietario();
        usuarioRepository.save(admin);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado: " + email));
    }

    public void cambiarContrasenia(String email, String actual, String nueva) {
        Usuario usuario = buscarPorEmail(email);
        if (!passwordEncoder.matches(actual, usuario.getContrasenia())) {
            throw new ContraseniaIncorrectaException();
        }
        usuario.setContrasenia(passwordEncoder.encode(nueva));
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAll(Sort.by("nombre"));
    }

    public void cambiarActivo(Long id, String emailActual) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new OperacionNoPermitidaException("El usuario no existe"));
        if (usuario.getEmail().equalsIgnoreCase(emailActual)) {
            throw new OperacionNoPermitidaException("No podés desactivar tu propio usuario");
        }
        if (usuario.isPropietario()) {
            throw new OperacionNoPermitidaException("No se puede desactivar al dueño de la tienda");
        }
        usuario.setActivo(!usuario.isActivo());
    }

    public void cambiarNombre(String email, String nombre) {
        buscarPorEmail(email).setNombre(nombre.trim());
    }
}