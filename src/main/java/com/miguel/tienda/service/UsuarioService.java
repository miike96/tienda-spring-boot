package com.miguel.tienda.service;

import com.miguel.tienda.domain.Usuario;
import com.miguel.tienda.dto.RegistroRequest;
import com.miguel.tienda.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Service que contiene la lógica de negocio relacionada con usuarios.
// El controller delega aquí — nunca accede directamente al repositorio ni a la BD.
// Separación de capas: Controller → Service → Repository → BD.
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder   passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder   = passwordEncoder;
    }

    // Registra un nuevo usuario con rol ROLE_USER.
    // @Transactional garantiza que si falla el save() se hace rollback automático.
    @Transactional
    public void registrar(RegistroRequest request) {
        // Comprobamos si el username ya existe antes de intentar insertar.
        // existsByUsername() genera una query parametrizada → no hay SQL injection.
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("El nombre de usuario '" + request.username() + "' ya está en uso");
        }

        // BCrypt hashea la contraseña antes de guardarla.
        // Nunca almacenamos contraseñas en texto plano.
        String passwordHash = passwordEncoder.encode(request.password());

        // Los nuevos usuarios registrados obtienen siempre rol ROLE_USER.
        // Solo un admin puede elevar permisos manualmente en la BD.
        Usuario nuevoUsuario = new Usuario(request.username(), passwordHash, "ROLE_USER");
        usuarioRepository.save(nuevoUsuario);
    }
}
