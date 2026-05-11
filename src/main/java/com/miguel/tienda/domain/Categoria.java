package com.miguel.tienda.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

// @Entity le dice a JPA/Hibernate que esta clase representa una tabla en la base de datos.
// Hibernate leerá esta clase y creará automáticamente la tabla correspondiente.
@Entity

// @Table permite personalizar el nombre de la tabla en la BD.
// Sin esta anotación, Hibernate usaría el nombre de la clase ("Categoria").
// Con ella, la tabla se llama "categorias" (plural, en minúsculas — convención SQL).
@Table(name = "categorias")
public class Categoria {

    // @Id indica que este campo es la clave primaria (PRIMARY KEY) de la tabla.
    @Id

    // @GeneratedValue indica cómo se genera el valor del ID.
    // IDENTITY significa que la propia base de datos lo genera de forma autoincremental (1, 2, 3...).
    // No tienes que asignarlo tú manualmente al crear un objeto.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column permite configurar las restricciones de la columna en la base de datos.
    // nullable = false → equivale a NOT NULL en SQL, el campo es obligatorio.
    // unique = true → no pueden existir dos categorías con el mismo nombre.
    // length = 100 → el VARCHAR tendrá máximo 100 caracteres.
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    // Sin restricciones especiales, el campo puede ser nulo y tendrá longitud por defecto.
    // length = 500 limita la descripción a 500 caracteres.
    @Column(length = 500)
    private String descripcion;

    // @OneToMany define una relación de uno a muchos:
    // una Categoria puede tener muchos Productos.
    // mappedBy = "categoria" indica que la relación está gestionada por el campo "categoria"
    // que existe en la clase Producto — Hibernate buscará la FK allí, no en esta tabla.
    // fetch = LAZY significa que los productos NO se cargan de la BD hasta que los pidas.
    // Esto es importante para el rendimiento: no traes 1000 productos si solo quieres el nombre.
    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<Producto> productos = new ArrayList<>();

    // Constructor sin argumentos requerido por JPA/Hibernate para poder crear instancias
    // mediante reflexión cuando carga datos de la base de datos.
    // Es "protected" para que nadie lo use desde fuera, solo Hibernate internamente.
    protected Categoria() {}

    // Constructor público que usamos nosotros al crear una nueva categoría desde código.
    public Categoria(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    // Getters — encapsulación: los campos son private, solo se accede a ellos
    // a través de estos métodos. No hay setters porque una categoría no se modifica
    // una vez creada en este proyecto.
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public List<Producto> getProductos() { return productos; }
}
