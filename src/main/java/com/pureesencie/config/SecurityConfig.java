package com.pureesencie.config;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

import com.pureesencie.service.Carrito;
import com.pureesencie.service.CarritoService;
import com.pureesencie.service.ClienteDetailsService;
import com.pureesencie.service.IntentosLogin;
import com.pureesencie.service.UsuarioDetailsService;

@Configuration
public class SecurityConfig {

        public static final String SESION_CLIENTE = "SPRING_SECURITY_CONTEXT_CLIENTE";

        /**
         * Qué puede cargar el navegador: lo nuestro y el CDN de jsDelivr (Tom Select,
         * Chart.js)
         */
        private static final String POLITICA_CONTENIDO = String.join("; ",
                        "default-src 'self'",
                        "script-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net",
                        "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net",
                        "img-src 'self' data:",
                        "font-src 'self' data: https://cdn.jsdelivr.net",
                        "connect-src 'self'",
                        "frame-ancestors 'none'",
                        "base-uri 'self'",
                        "form-action 'self'");

        // ===== Panel de administración =====
        @Bean
        @Order(1)
        public SecurityFilterChain adminFilterChain(HttpSecurity http, UsuarioDetailsService usuarios,
                        IntentosLogin intentos) throws Exception {
                SavedRequestAwareAuthenticationSuccessHandler exitoAdmin = new SavedRequestAwareAuthenticationSuccessHandler();
                exitoAdmin.setDefaultTargetUrl("/admin/perfumes");

                http
                                .securityMatcher("/admin/**")
                                .userDetailsService(conBloqueo(usuarios, intentos))
                                .securityContext(contexto -> contexto.securityContextRepository(
                                                repositorioDeSesion("SPRING_SECURITY_CONTEXT_ADMIN")))
                                .headers(SecurityConfig::headersDeSeguridad)
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/admin/login", "/admin/recuperar",
                                                                "/admin/restablecer", "/admin/invitacion")
                                                .permitAll()
                                                .requestMatchers("/admin/usuarios", "/admin/usuarios/**")
                                                .hasRole("PROPIETARIO")
                                                .anyRequest().hasRole("ADMIN"))
                                .formLogin(form -> form
                                                .loginPage("/admin/login")
                                                .successHandler((request, response, authentication) -> {
                                                        intentos.limpiar(authentication.getName());
                                                        exitoAdmin.onAuthenticationSuccess(request, response,
                                                                        authentication);
                                                })
                                                .failureHandler((request, response, error) -> {
                                                        String usuario = request.getParameter("username");
                                                        if (!(error instanceof LockedException)) {
                                                                intentos.registrarFallo(usuario);
                                                        }
                                                        String destino = intentos.estaBloqueado(usuario)
                                                                        ? "/admin/login?bloqueado"
                                                                        : "/admin/login?error";
                                                        response.sendRedirect(request.getContextPath() + destino);
                                                })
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
        public SecurityFilterChain tiendaFilterChain(HttpSecurity http, ClienteDetailsService clientes,
                        CarritoService carritoService, Carrito carrito,
                        IntentosLogin intentos) throws Exception {
                http
                                .userDetailsService(conBloqueo(clientes, intentos))
                                .securityContext(contexto -> contexto.securityContextRepository(
                                                repositorioDeSesion(SESION_CLIENTE)))
                                .headers(SecurityConfig::headersDeSeguridad)
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/mi-cuenta", "/mi-cuenta/**").hasRole("CLIENTE")
                                                .anyRequest().permitAll())
                                .formLogin(form -> form
                                                .loginPage("/ingresar")
                                                .successHandler(alIngresarCliente(carritoService, intentos))
                                                .failureHandler((request, response, error) -> {
                                                        String usuario = request.getParameter("username");
                                                        String destino;
                                                        if (error instanceof DisabledException) {
                                                                destino = "/ingresar?sinVerificar";
                                                        } else {
                                                                if (!(error instanceof LockedException)) {
                                                                        intentos.registrarFallo(usuario);
                                                                }
                                                                destino = intentos.estaBloqueado(usuario)
                                                                                ? "/ingresar?bloqueado"
                                                                                : "/ingresar?error";
                                                        }
                                                        String volver = request.getParameter("volver");
                                                        if (esDestinoSeguro(volver)) {
                                                                destino += "&volver=" + URLEncoder.encode(volver,
                                                                                StandardCharsets.UTF_8);
                                                        }
                                                        response.sendRedirect(request.getContextPath() + destino);
                                                })
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/salir")
                                                .addLogoutHandler(
                                                                (request, response, authentication) -> carrito.vaciar())
                                                .logoutSuccessUrl("/")
                                                .invalidateHttpSession(false));

                return http.build();
        }

        // ===== Auxiliares =====

        /**
         * Si el mail está bloqueado, Spring rechaza el login antes de revisar la
         * contraseña
         */
        private static UserDetailsService conBloqueo(UserDetailsService original, IntentosLogin intentos) {
                return username -> {
                        UserDetails usuario = original.loadUserByUsername(username);
                        if (intentos.estaBloqueado(username)) {
                                return User.withUserDetails(usuario).accountLocked(true).build();
                        }
                        return usuario;
                };
        }

        private static void headersDeSeguridad(
                        org.springframework.security.config.annotation.web.configurers.HeadersConfigurer<HttpSecurity> headers) {
                headers
                                .contentSecurityPolicy(csp -> csp.policyDirectives(POLITICA_CONTENIDO))
                                .referrerPolicy(referrer -> referrer
                                                .policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN));
        }

        private static AuthenticationSuccessHandler alIngresarCliente(CarritoService carritoService,
                        IntentosLogin intentos) {
                SavedRequestAwareAuthenticationSuccessHandler porDefecto = new SavedRequestAwareAuthenticationSuccessHandler();
                porDefecto.setDefaultTargetUrl("/mi-cuenta");

                return (request, response, authentication) -> {
                        intentos.limpiar(authentication.getName());
                        carritoService.alIngresar(authentication.getName());
                        String volver = request.getParameter("volver");
                        if (esDestinoSeguro(volver)) {
                                response.sendRedirect(request.getContextPath() + volver);
                        } else {
                                porDefecto.onAuthenticationSuccess(request, response, authentication);
                        }
                };
        }

        private static boolean esDestinoSeguro(String volver) {
                return volver != null
                                && volver.startsWith("/")
                                && !volver.startsWith("//")
                                && !volver.contains("\\");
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