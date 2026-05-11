package com.miguel.tienda.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

// @Entity: representa la tabla "lineas_pedido" en la base de datos.
// Esta tabla es la tabla intermedia que resuelve la relación muchos-a-muchos
// entre pedidos y productos, añadiendo además datos propios (cantidad, precio).
@Entity

// @Table: nombre de la tabla en la BD.
@Table(name = "lineas_pedido")
public class LineaPedido {

    // @Id + @GeneratedValue: clave primaria propia de cada línea.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne: muchas líneas pertenecen al mismo pedido.
    // fetch = LAZY: no carga el pedido completo cuando cargas una línea (evita ciclos infinitos).
    @ManyToOne(fetch = FetchType.LAZY)

    // @JoinColumn: nombre de la columna FK en la tabla "lineas_pedido" que referencia a "pedidos".
    // nullable = false: una línea siempre debe pertenecer a un pedido, no puede ser huérfana.
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    // @ManyToOne: muchas líneas pueden referenciar al mismo producto.
    // fetch = LAZY: el producto se carga solo cuando se necesita.
    @ManyToOne(fetch = FetchType.LAZY)

    // @JoinColumn: columna FK que referencia a la tabla "productos".
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    // Cantidad de unidades pedidas de ese producto en esta línea.
    @Column(nullable = false)
    private Integer cantidad;

    // Precio del producto EN EL MOMENTO de la compra.
    // Guardamos el precio aquí porque el precio del producto puede cambiar en el futuro,
    // pero el histórico del pedido debe mantenerse intacto.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    // Constructor requerido por JPA.
    protected LineaPedido() {}

    // Constructor de negocio: recibe el pedido, el producto y la cantidad.
    // El precioUnitario se copia del producto en este momento — snapshot del precio actual.
    public LineaPedido(Pedido pedido, Producto producto, int cantidad) {
        this.pedido = pedido;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio(); // captura el precio actual del producto
    }

    // Getters de solo lectura — esta entidad es inmutable una vez creada.
    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public Producto getProducto() { return producto; }
    public Integer getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
}
