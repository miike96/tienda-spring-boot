package com.miguel.tienda.repository;

import com.miguel.tienda.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// No necesita @Repository — Spring Data lo detecta automáticamente porque extiende JpaRepository.
// JpaRepository<Categoria, Long>:
//   - Categoria: la entidad que gestiona este repositorio.
//   - Long: el tipo del campo @Id de esa entidad.
// Al extenderlo, heredas gratis: findAll(), findById(), save(), deleteById(), existsById(), count()...
// No hay ninguna implementación que escribir — Spring genera el código en tiempo de ejecución.
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // Query derivada: Spring lee el nombre del método y genera el SQL automáticamente.
    // "findBy" + "Nombre" → SELECT * FROM categorias WHERE nombre = ?
    // Devuelve Optional porque puede existir o no. Es mejor que devolver null.
    // El llamador debe gestionar el caso vacío con .orElseThrow() u .orElse().
    Optional<Categoria> findByNombre(String nombre);
}
