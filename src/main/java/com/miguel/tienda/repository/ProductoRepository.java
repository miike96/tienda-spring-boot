package com.miguel.tienda.repository;

import com.miguel.tienda.domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

// Repositorio de Producto. Spring Data JPA genera toda la implementación en tiempo de ejecución.
// No hay ninguna clase que implemente esta interfaz — Spring crea un proxy dinámicamente.
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Query derivada: Spring genera → SELECT * FROM productos WHERE stock > ?
    // "findBy" + "Stock" + "GreaterThan" es vocabulario que Spring Data entiende.
    // Devuelve List porque pueden existir múltiples productos con stock disponible.
    List<Producto> findByStockGreaterThan(int stock);

    // Query derivada: SELECT * FROM productos WHERE categoria_id = ?
    // Spring navega la relación @ManyToOne y sabe que "CategoriaId" es el campo
    // "categoria_id" en la tabla. No necesitas hacer el JOIN manualmente.
    List<Producto> findByCategoriaId(Long categoriaId);

    // @Query: cuando el nombre del método no puede expresar la query, usamos JPQL.
    // JPQL es como SQL pero usa nombres de clases Java (Producto, p.nombre)
    // en lugar de nombres de tablas SQL (productos, nombre).
    // LOWER(...) hace la búsqueda insensible a mayúsculas.
    // CONCAT('%', :nombre, '%') es el equivalente de LIKE %valor% en SQL.
    // :nombre es el parámetro del método — Spring lo sustituye automáticamente.
    @Query("SELECT p FROM Producto p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Producto> buscarPorNombre(String nombre);
}
