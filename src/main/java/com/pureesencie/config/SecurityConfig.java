package com.pureesencie.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import com.pureesencie.service.ClienteDetailsService;
import com.pureesencie.service.UsuarioDetailsService;

@Configuration
public class SecurityConfig {

        public static final String SESION_CLIENTE = "SPRING_SECURITY_CONTEXT_CLIENTE";

        @Bean
        @Order(1)
        public SecurityFilterChain adminFilterChain(HttpSecurity http, UsuarioDetailsService usuarios)
                        throws Exception {
                http
                                .securityMatcher("/admin/**")
                                .userDetailsService(usuarios)
                                .securityContext(contexto -> contexto.securityContextRepository(
                                                repositorioDeSesion("SPRING_SECURITY_CONTEXT_ADMIN")))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/admin/login", "/admin/recuperar",
                                                                "/admin/restablecer", "/admin/invitacion")
                                                .permitAll()
                                                .requestMatchers("/admin/usuarios", "/admin/usuarios/**")
                                                .hasRole("PROPIETARIO")
                                                .anyRequest().hasRole("ADMIN"))
                                .formLogin(form -> form
                                                .loginPage("/admin/login")
                                                .defaultSuccessUrl("/admin/perfumes")
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/admin/logout")
                                                .logoutSuccessUrl("/admin/login?logout")
                                                .invalidateHttpSession(false));

                return http.build();
        }

        // ===== Tienda (clientes) =====
        @Bean
        @Order(2)
        public SecurityFilterChain tiendaFilterChain(HttpSecurity http, ClienteDetailsService clientes)
                        throws Exception {
                http
                                .userDetailsService(clientes)
                                .securityContext(contexto -> contexto.securityContextRepository(
                                                repositorioDeSesion(SESION_CLIENTE)))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/mi-cuenta", "/mi-cuenta/**").hasRole("CLIENTE")
                                                .anyRequest().permitAll())
                                .formLogin(form -> form
                                                .loginPage("/ingresar")
                                                .defaultSuccessUrl("/mi-cuenta")
                                                .failureHandler((request, response, error) -> {
                                                        String destino = error instanceof DisabledException
                                                                        ? "/ingresar?sinVerificar"
                                                                        : "/ingresar?error";
                                                        response.sendRedirect(request.getContextPath() + destino);
                                                })
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/salir")
                                                .logoutSuccessUrl("/")
                                                .invalidateHttpSession(false));

                return http.build();
        }

        private static HttpSessionSecurityContextRepository repositorioDeSesion(String clave) {
                HttpSessionSecurityContextRepository repositorio = new HttpSessionSecurityContextRepository();
                repositorio.setSpringSecurityContextKey(clave);
                return repositorio;
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }
}