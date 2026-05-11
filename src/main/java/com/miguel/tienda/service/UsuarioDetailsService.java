package com.miguel.tienda.service;

import com.miguel.tienda.domain.Usuario;
import com.miguel.tienda.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

// Implementación de UserDetailsService que carga los usuarios desde Oracle.
// Spring Security llama a loadUserByUsername() en cada intento de login.
// Al ser un @Service, Spring Security lo detecta automáticamente y lo usa
// en lugar del UserDetailsService definido en SecurityConfig.
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Spring Security llama a este método con el username introducido en el formulario.
    // Si el usuario no existe lanza UsernameNotFoundException → Spring devuelve 401.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        // Convertimos nuestra entidad Usuario en el UserDetails que entiende Spring Security.
        // La contraseña ya está hasheada en BD — Spring Security la comparará con BCrypt.
        return new org.springframework.security.core.userdetails.User(
            usuario.getUsername(),
            usuario.getPassword(),
            usuario.isActivo(),   // cuenta activa
            true,                 // cuenta no expirada
            true,                 // credenciales no expiradas
            true,                 // cuenta no bloqueada
            List.of(new SimpleGrantedAuthority(usuario.getRol()))
        );
    }
}
