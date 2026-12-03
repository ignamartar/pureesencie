package com.pureesencie.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.pureesencie.model.Usuario;
import com.pureesencie.repository.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String[] roles = usuario.isPropietario()
                ? new String[] { "ADMIN", "PROPIETARIO" }
                : new String[] { "ADMIN" };

        return User.withUsername(usuario.getEmail())
                .password(usuario.getContrasenia())
                .roles(roles)
                .disabled(!usuario.isActivo())
                .build();
    }
}