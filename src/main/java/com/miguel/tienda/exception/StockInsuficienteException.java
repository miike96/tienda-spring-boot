package com.miguel.tienda.exception;

// Excepción personalizada que se lanza cuando un cliente intenta comprar más
// unidades de las disponibles en stock.
// Por ejemplo: hay 5 unidades y se piden 10.
//
// Extiende RuntimeException — no comprobada, Spring la capturará en el GlobalExceptionHandler
// y devolverá un HTTP 409 Conflict (conflicto con el estado actual del recurso).
public class StockInsuficienteException extends RuntimeException {

    // Constructor con mensaje descriptivo que incluye el nombre del producto,
    // el stock disponible y las unidades solicitadas para facilitar el diagnóstico.
    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
