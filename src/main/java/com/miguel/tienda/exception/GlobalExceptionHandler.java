package com.miguel.tienda.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

// @RestControllerAdvice: interceptor global de excepciones para todos los controllers.
// Combina @ControllerAdvice (intercepta excepciones de todos los controllers)
// con @ResponseBody (las respuestas se serializan automáticamente a JSON).
// Sin esta clase, Spring devolvería páginas HTML de error genéricas.
// Con esta clase, TODOS los errores de la API devuelven siempre JSON estructurado.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // @ExceptionHandler: indica qué tipo de excepción captura este método.
    // Cuando cualquier controller o service lanza RecursoNoEncontradoException,
    // Spring intercepta la excepción y ejecuta este método en lugar de propagarla.
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(RecursoNoEncontradoException ex) {
        // ResponseEntity permite controlar el código de estado HTTP de la respuesta.
        // .status(HttpStatus.NOT_FOUND) → devuelve HTTP 404.
        // .body(...) → el cuerpo de la respuesta en JSON.
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            new ErrorResponse(404, "No encontrado", ex.getMessage(), LocalDateTime.now(), List.of())
        );
    }

    // Captura StockInsuficienteException y devuelve HTTP 409 Conflict.
    // 409 es el código correcto cuando hay un conflicto con el estado actual del recurso
    // (el estado actual del stock impide completar la operación).
    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<ErrorResponse> handleStock(StockInsuficienteException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            new ErrorResponse(409, "Stock insuficiente", ex.getMessage(), LocalDateTime.now(), List.of())
        );
    }

    // Captura MethodArgumentNotValidException: excepción que lanza Spring automáticamente
    // cuando un @RequestBody con @Valid falla la validación (campos en blanco, precios negativos...).
    // Devuelve HTTP 400 Bad Request con la lista de todos los campos que fallaron.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        // getBindingResult().getFieldErrors() devuelve todos los errores de validación.
        // Cada error tiene: el nombre del campo y el mensaje configurado en la anotación.
        // Los concatenamos como "nombreCampo: mensaje de error".
        List<String> errores = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .toList();

        return ResponseEntity.badRequest().body(
            new ErrorResponse(400, "Validación fallida", "Revisa los campos enviados", LocalDateTime.now(), errores)
        );
    }
}
