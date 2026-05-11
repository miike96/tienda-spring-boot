package com.miguel.tienda.dto;

import jakarta.validation.constraints.*;

// DTO de entrada que representa una línea dentro de un pedido.
// Contiene solo el producto que se quiere pedir y la cantidad.
// Es un record porque los datos de entrada son inmutables una vez recibidos.
public record LineaRequest(

    // @NotNull: el ID del producto es obligatorio — no tiene sentido una línea sin producto.
    @NotNull(message = "El productoId es obligatorio")
    Long productoId,

    // @Min(1): no se puede pedir 0 ni cantidades negativas.
    // Usamos int primitivo (no Integer) porque la cantidad siempre debe estar presente.
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    int cantidad

) {}
