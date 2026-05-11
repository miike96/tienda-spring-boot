package com.miguel.tienda.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

// DTO de entrada para crear un pedido.
// Contiene el nombre del cliente y la lista de líneas (productos + cantidades).
// Es un record inmutable — los datos recibidos no deben modificarse.
public record PedidoRequest(

    // @NotBlank: el nombre del cliente es obligatorio y no puede ser solo espacios.
    @NotBlank(message = "El nombre del cliente es obligatorio")
    String clienteNombre,

    // Ciudad del cliente — opcional, se usa para el mapa de ventas del dashboard.
    String clienteCiudad,

    // @NotEmpty: la lista debe tener al menos un elemento.
    // No tiene sentido crear un pedido sin ningún producto.
    // @Valid: activa la validación en cascada sobre cada LineaRequest de la lista.
    // Sin @Valid, las anotaciones dentro de LineaRequest (@NotNull, @Min) serían ignoradas.
    @NotEmpty(message = "El pedido debe tener al menos una línea")
    @Valid
    List<LineaRequest> lineas

) {}
