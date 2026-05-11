package com.miguel.tienda.dto;

import com.miguel.tienda.domain.Producto;
import java.math.BigDecimal;

// ProductoResponse es el DTO de salida: representa cómo se devuelve un producto al cliente.
// Es un record (inmutable) porque una respuesta que ya se construyó no debe modificarse.
// Solo incluye los campos que el cliente necesita ver — no expone la entidad JPA directa
// para evitar exponer detalles internos (como las relaciones lazy que causarían errores).
public record ProductoResponse(
    Long id,
    String nombre,
    String descripcion,
    BigDecimal precio,
    Integer stock,
    String categoriaNombre  // solo el nombre de la categoría, no el objeto completo
) {

    // Método factory estático: convierte una entidad Producto en este DTO.
    // Al ser estático, se llama sin instanciar la clase: ProductoResponse.from(producto).
    // Centraliza la lógica de conversión aquí para no repetirla en cada service o controller.
    // El operador ternario comprueba si la categoría es null antes de acceder a su nombre,
    // porque un producto puede no tener categoría asignada.
    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(
            p.getId(),
            p.getNombre(),
            p.getDescripcion(),
            p.getPrecio(),
            p.getStock(),
            p.getCategoria() != null ? p.getCategoria().getNombre() : null
        );
    }
}
