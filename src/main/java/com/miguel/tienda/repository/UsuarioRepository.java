package com.miguel.tienda.repository;

import com.miguel.tienda.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// JpaRepository genera automáticamente las queries como sentencias preparadas (PreparedStatement).
// Nunca hay concatenación de strings con datos del usuario → imposible SQL injection.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // SELECT * FROM usuarios WHERE username = ? — parámetro siempre escapado por JPA.
    Optional<Usuario> findByUsername(String username);

    // SELECT COUNT(*) > 0 FROM usuarios WHERE username = ?
    boolean existsByUsername(String username);
}
