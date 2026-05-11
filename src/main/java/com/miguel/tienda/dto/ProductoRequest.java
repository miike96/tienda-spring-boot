package com.miguel.tienda.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

// record: tipo especial de clase introducido en Java 16.
// Genera automáticamente: constructor con todos los campos, getters, equals, hashCode y toString.
// Es perfecto para DTOs de entrada porque son inmutables — una vez creados no cambian.
// Los campos se acceden como métodos sin "get": request.nombre(), request.precio()...
//
// ProductoRequest representa los datos que llegan en el cuerpo JSON cuando se crea o actualiza un producto.
// Al ser un DTO de entrada, nunca se persiste directamente — se convierte a entidad en el service.
public record ProductoRequest(

    // @NotBlank: el String no puede ser null, vacío "" ni solo espacios "   ".
    // message: mensaje personalizado que se devolverá en el JSON de error si la validación falla.
    // Esta validación la activa @Valid en el controller antes de llegar al service.
    @NotBlank(message = "El nombre es obligatorio")
    String nombre,

    // Sin anotación de validación: la descripción es opcional, puede llegar null o no llegar.
    String descripcion,

    // @NotNull: el precio debe estar presente en el JSON (no puede faltar el campo).
    // @Positive: el valor debe ser mayor que 0. No se admiten precios negativos ni cero.
    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser positivo")
    BigDecimal precio,

    // @NotNull: el campo stock debe venir en el JSON.
    // @Min(0): el stock no puede ser negativo. Cero es válido (producto agotado pero existente).
    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    Integer stock,

    // El ID de la categoría a la que pertenece el producto. Es opcional (puede ser null),
    // por eso no lleva @NotNull — un producto puede existir sin categoría asignada.
    Long categoriaId

) {}
