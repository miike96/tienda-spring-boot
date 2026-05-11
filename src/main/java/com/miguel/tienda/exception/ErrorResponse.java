package com.miguel.tienda.exception;

import java.time.LocalDateTime;
import java.util.List;

// DTO de respuesta de error: estructura JSON estándar que se devuelve al cliente
// cuando ocurre cualquier error en la API.
// Al ser un record es inmutable — una respuesta de error no necesita modificarse.
//
// Ejemplo del JSON que generará este record:
// {
//   "status": 404,
//   "error": "No encontrado",
//   "mensaje": "Producto no encontrado con id: 99",
//   "timestamp": "2026-05-11T15:30:00",
//   "detalles": []
// }
public record ErrorResponse(
    int status,               // código HTTP numérico (400, 404, 409...)
    String error,             // descripción corta del tipo de error
    String mensaje,           // mensaje explicativo del problema
    LocalDateTime timestamp,  // momento exacto en que ocurrió el error
    List<String> detalles     // lista de errores de validación (campo: mensaje), puede estar vacía
) {}
