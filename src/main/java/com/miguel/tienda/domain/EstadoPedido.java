package com.miguel.tienda.domain;

// Enum: tipo especial de clase que define un conjunto fijo de constantes.
// En lugar de usar Strings sueltos como "PENDIENTE" o números mágicos como 1, 2, 3,
// usamos un enum para que los valores sean claros y seguros en tiempo de compilación.
// Si escribes EstadoPedido.PEPITO el compilador te avisará — con un String no lo haría.
public enum EstadoPedido {
    PENDIENTE,    // el pedido ha sido creado pero aún no procesado
    CONFIRMADO,   // el pedido ha sido aceptado y el stock reducido
    CANCELADO     // el pedido fue cancelado
}
