package com.miguel.tienda.controller;

import com.miguel.tienda.dto.RegistroRequest;
import com.miguel.tienda.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

// Controller de autenticación — solo delega en el service, sin lógica de negocio aquí.
// Spring Security gestiona el login/logout directamente (configurado en SecurityConfig).
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // GET /api/auth/me — devuelve el usuario autenticado actual.
    // Authentication lo inyecta Spring Security automáticamente desde la sesión HTTP.
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.ok(Map.of("authenticated", false, "rol", "INVITADO"));
        }

        String roles = auth.getAuthorities().stream()
            .map(a -> a.getAuthority())
            .collect(Collectors.joining(","));

        return ResponseEntity.ok(Map.of(
            "authenticated", true,
            "username",      auth.getName(),
            "roles",         roles
        ));
    }

    // POST /api/auth/registro — registra un nuevo usuario con rol ROLE_USER.
    // @Valid activa las validaciones del RegistroRequest antes de llegar al service.
    // Si la validación falla, el GlobalExceptionHandler devuelve HTTP 400 con detalles.
    @PostMapping("/registro")
    public ResponseEntity<Map<String, String>> registro(@Valid @RequestBody RegistroRequest request) {
        try {
            usuarioService.registrar(request);
            return ResponseEntity.ok(Map.of("mensaje", "Usuario registrado correctamente"));
        } catch (IllegalArgumentException ex) {
            // Username ya en uso — 409 Conflict
            return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
        }
    }
}
