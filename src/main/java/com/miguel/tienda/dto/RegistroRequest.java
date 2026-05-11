package com.miguel.tienda.dto;

import jakarta.validation.constraints.*;

// DTO de entrada para el registro de nuevos usuarios.
// Las validaciones se activan con @Valid en el controller antes de llegar al service.
// Toda validación de formato aquí → el controller nunca toca datos sin validar.
public record RegistroRequest(

    // @NotBlank: no puede ser null, vacío ni solo espacios.
    // @Size: entre 3 y 30 caracteres para el nombre de usuario.
    // @Pattern: solo letras, números y guión bajo — previene inyección de caracteres especiales.
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 30, message = "El usuario debe tener entre 3 y 30 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Solo se permiten letras, números y guión bajo")
    String username,

    // Mínimo 6 caracteres para la contraseña.
    // La contraseña se hashea con BCrypt en el service — nunca se almacena en texto plano.
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    String password

) {}
