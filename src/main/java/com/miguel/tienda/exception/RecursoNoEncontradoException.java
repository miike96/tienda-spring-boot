package com.miguel.tienda.exception;

// Excepción personalizada que se lanza cuando se busca algo que no existe en la BD.
// Por ejemplo: buscar el producto con id=99 y no existe.
//
// Extiende RuntimeException (excepción no comprobada) en lugar de Exception (comprobada).
// Con RuntimeException NO es obligatorio declarar "throws" en el método ni usar try-catch.
// En Spring Boot es la práctica estándar — las excepciones de negocio son RuntimeException.
// El GlobalExceptionHandler las captura automáticamente y devuelve el HTTP 404.
public class RecursoNoEncontradoException extends RuntimeException {

    // Constructor que recibe el mensaje de error descriptivo.
    // Se pasa al padre (RuntimeException) con super() para que quede registrado
    // en la excepción y sea accesible con ex.getMessage() en el handler.
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
