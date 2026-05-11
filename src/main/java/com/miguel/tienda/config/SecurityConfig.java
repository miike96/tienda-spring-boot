package com.miguel.tienda.config;

import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Tres niveles de acceso:
//   INVITADO  → puede ver el dashboard, mapa, productos y pedidos (solo lectura)
//   ROLE_USER → invitado + puede comprar (portal de pago y carrito)
//   ROLE_ADMIN → todo lo anterior + gestión completa de productos
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))

            .authorizeHttpRequests(auth -> auth
                // ── Recursos siempre públicos ──────────────────────────────────
                .requestMatchers("/login.html", "/index.html", "/", "/styles.css", "/js/**").permitAll()
                // Endpoints de autenticación (login, logout, registro, /me)
                .requestMatchers("/api/auth/**").permitAll()

                // ── INVITADO: lectura de la API sin autenticación ──────────────
                // Los invitados pueden ver estadísticas, productos, pedidos y mapa.
                .requestMatchers(HttpMethod.GET, "/api/stats").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/pedidos/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/categorias/**").permitAll()

                // ── ROLE_USER o ROLE_ADMIN: comprar ───────────────────────────
                // Solo usuarios autenticados pueden crear pedidos y procesar pagos.
                .requestMatchers(HttpMethod.POST, "/api/pedidos").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/pagos/**").hasAnyRole("USER", "ADMIN")

                // ── ROLE_ADMIN: gestión completa ──────────────────────────────
                // Crear, editar y borrar productos — solo administradores.
                .requestMatchers("/api/**").hasRole("ADMIN")

                // Cualquier otra ruta requiere estar autenticado
                .anyRequest().authenticated()
            )

            // Login con respuesta JSON para que login.html pueda redirigir al dashboard.
            .formLogin(form -> form
                .loginProcessingUrl("/api/auth/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler((req, res, auth) -> {
                    res.setContentType("application/json;charset=UTF-8");
                    String roles = auth.getAuthorities().stream()
                        .map(a -> a.getAuthority())
                        .collect(Collectors.joining(","));
                    res.getWriter().write(
                        "{\"username\":\"" + auth.getName() + "\",\"roles\":\"" + roles + "\"}"
                    );
                })
                .failureHandler((req, res, ex) -> {
                    res.setStatus(401);
                    res.setContentType("application/json;charset=UTF-8");
                    res.getWriter().write("{\"error\":\"Usuario o contraseña incorrectos\"}");
                })
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((req, res, auth) -> {
                    res.setStatus(200);
                    res.setContentType("application/json;charset=UTF-8");
                    res.getWriter().write("{\"message\":\"Sesión cerrada correctamente\"}");
                })
                .permitAll()
            )

            .exceptionHandling(ex -> ex
                // Peticiones a /api/** sin permisos → 401/403 JSON
                // Peticiones a páginas protegidas → redirigir al login
                .authenticationEntryPoint((req, res, authEx) -> {
                    if (req.getRequestURI().startsWith("/api/")) {
                        res.setStatus(401);
                        res.setContentType("application/json;charset=UTF-8");
                        res.getWriter().write("{\"error\":\"Se requiere autenticación\"}");
                    } else {
                        res.sendRedirect("/login.html");
                    }
                })
                .accessDeniedHandler((req, res, accessEx) -> {
                    res.setStatus(403);
                    res.setContentType("application/json;charset=UTF-8");
                    res.getWriter().write("{\"error\":\"Acceso denegado. Permisos insuficientes\"}");
                })
            );

        return http.build();
    }

    // BCryptPasswordEncoder con factor de coste 12 (más lento de romper por fuerza bruta).
    // Al ser un @Bean, Spring lo inyecta automáticamente en UsuarioService y DataInitializer.
    // NO definimos UserDetailsService aquí — Spring lo toma del @Service UsuarioDetailsService.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
