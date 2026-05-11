package com.miguel.tienda.domain;

import jakarta.persistence.*;

// Entidad que representa un usuario del sistema.
// Spring Security cargará los datos de esta tabla para autenticar las peticiones.
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre de usuario único — no puede repetirse en la tabla.
    // length = 50 evita nombres de usuario excesivamente largos.
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // Contraseña SIEMPRE almacenada como hash BCrypt, nunca en texto plano.
    // length = 100 porque un hash BCrypt tiene 60 caracteres, pero dejamos margen.
    @Column(nullable = false, length = 100)
    private String password;

    // Rol del usuario: "ROLE_ADMIN" o "ROLE_USER".
    // Spring Security requiere el prefijo "ROLE_" para usar hasRole().
    @Column(nullable = false, length = 20)
    private String rol;

    // Permite desactivar un usuario sin borrarlo de la BD.
    @Column(nullable = false)
    private boolean activo = true;

    // Constructor vacío requerido por JPA/Hibernate.
    protected Usuario() {}

    // Constructor para crear usuarios desde código (DataInitializer, registro).
    public Usuario(String username, String password, String rol) {
        this.username = username;
        this.password = password;
        this.rol      = rol;
    }

    public Long getId()       { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRol()    { return rol; }
    public boolean isActivo() { return activo; }
}
