package com.miguel.tienda.repository;

import com.miguel.tienda.domain.EstadoPedido;
import com.miguel.tienda.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Repositorio de Pedido. Spring Data genera la implementación automáticamente.
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Query derivada: SELECT * FROM pedidos WHERE estado = ?
    // Spring sabe que EstadoPedido es un enum y lo compara correctamente.
    // Útil para filtrar pedidos por su estado actual.
    List<Pedido> findByEstado(EstadoPedido estado);

    // Query derivada con múltiples palabras clave:
    // "ContainingIgnoreCase" → LIKE %valor% sin distinguir mayúsculas/minúsculas.
    // Permite buscar pedidos por nombre de cliente aunque no se sepa cómo está escrito.
    // Genera: SELECT * FROM pedidos WHERE LOWER(cliente_nombre) LIKE LOWER('%?%')
    List<Pedido> findByClienteNombreContainingIgnoreCase(String nombre);
}
