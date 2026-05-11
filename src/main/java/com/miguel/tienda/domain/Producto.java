package com.miguel.tienda.domain;

import com.miguel.tienda.exception.StockInsuficienteException;
import jakarta.persistence.*;
import java.math.BigDecimal;

// @Entity: Hibernate mapeará esta clase a la tabla "productos" en la base de datos.
@Entity

// @Table: nombre explícito de la tabla en la BD para seguir la convención plural/minúsculas.
@Table(name = "productos")
public class Producto {

    // @Id + @GeneratedValue: clave primaria autoincremental gestionada por la BD.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nullable = false → campo obligatorio (NOT NULL en SQL).
    // length = 200 → máximo 200 caracteres para el nombre.
    @Column(nullable = false, length = 200)
    private String nombre;

    // La descripción es opcional (puede ser null) y permite hasta 1000 caracteres.
    @Column(length = 1000)
    private String descripcion;

    // BigDecimal en lugar de double/float para representar dinero.
    // Double tiene errores de precisión: 0.1 + 0.2 = 0.30000000000000004 en double.
    // BigDecimal es exacto. precision = 10 dígitos totales, scale = 2 decimales (ej: 99999999.99).
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    // El stock no puede ser null — si no hay datos, será 0, no ausente.
    @Column(nullable = false)
    private Integer stock;

    // @ManyToOne: muchos productos pueden pertenecer a una misma categoría.
    // fetch = LAZY: la categoría NO se carga automáticamente al cargar el producto.
    // Solo se carga cuando llamas a getCategoria() explícitamente.
    // Esto evita queries innecesarias si no necesitas la categoría.
    @ManyToOne(fetch = FetchType.LAZY)

    // @JoinColumn indica el nombre de la columna de clave foránea (FK) en esta tabla.
    // En la tabla "productos" habrá una columna "categoria_id" que apunta a "categorias.id".
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    // Constructor protegido requerido por JPA para la carga desde base de datos.
    protected Producto() {}

    // Constructor que usamos en el código para crear productos nuevos.
    public Producto(String nombre, String descripcion, BigDecimal precio, Integer stock, Categoria categoria) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.categoria = categoria;
    }

    // Método de negocio: reduce el stock de forma controlada.
    // Encapsulación en acción: el stock no se puede modificar directamente desde fuera
    // (no hay setStock libre). Solo se puede reducir a través de este método que
    // valida antes de modificar. Si no hay suficiente stock lanza una excepción.
    public void reducirStock(int cantidad) {
        if (this.stock < cantidad) {
            throw new StockInsuficienteException(
                "Stock insuficiente para '" + nombre + "'. Disponible: " + stock + ", solicitado: " + cantidad
            );
        }
        this.stock -= cantidad;
    }

    // Getters — acceso de solo lectura a los campos privados desde otras clases.
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public Integer getStock() { return stock; }
    public Categoria getCategoria() { return categoria; }

    // Setters controlados — solo exponemos los campos que pueden cambiar (precio y stock).
    // No exponemos setter de nombre o categoría para evitar modificaciones indeseadas.
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public void setStock(Integer stock) { this.stock = stock; }
}
