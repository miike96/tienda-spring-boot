package com.miguel.tienda.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// @Entity: Hibernate creará y gestionará la tabla "pedidos" para esta clase.
@Entity

// @Table: nombre explícito de la tabla en la base de datos.
@Table(name = "pedidos")
public class Pedido {

    // @Id + @GeneratedValue: clave primaria autoincremental.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre del cliente que realiza el pedido. Obligatorio, máximo 200 caracteres.
    @Column(nullable = false, length = 200)
    private String clienteNombre;

    // Ciudad desde la que se realiza el pedido — se usa para el mapa de ventas del dashboard.
    @Column(length = 100)
    private String clienteCiudad;

    // Momento exacto en que se creó el pedido. Se asigna automáticamente en el constructor.
    // LocalDateTime es la clase moderna de Java 8+ para fecha y hora sin zona horaria.
    @Column(nullable = false)
    private LocalDateTime fechaPedido;

    // @Enumerated(EnumType.STRING): guarda el enum como texto en la BD ("PENDIENTE", "CONFIRMADO"...)
    // en lugar de como número (0, 1, 2...). EnumType.STRING es más seguro porque si reordenas
    // el enum los datos existentes no se corrompen.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPedido estado;

    // Total monetario del pedido. Se recalcula automáticamente cada vez que se añade una línea.
    // precision = 12 y scale = 2: permite totales de hasta 9999999999.99 euros.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    // @OneToMany: un pedido tiene muchas líneas de pedido.
    // cascade = ALL: cualquier operación sobre el Pedido (guardar, borrar) se propaga
    // automáticamente a sus LineaPedido — no tienes que guardarlas manualmente.
    // orphanRemoval = true: si eliminas una línea de la lista, Hibernate la borra de la BD.
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LineaPedido> lineas = new ArrayList<>();

    // Constructor requerido por JPA para reconstruir objetos desde la base de datos.
    protected Pedido() {}

    // Constructor de negocio: al crear un pedido, la fecha se establece ahora mismo
    // y el estado inicial es PENDIENTE. El total empieza en cero y crece con las líneas.
    public Pedido(String clienteNombre, String clienteCiudad) {
        this.clienteNombre = clienteNombre;
        this.clienteCiudad = clienteCiudad;
        this.fechaPedido = LocalDateTime.now();
        this.estado = EstadoPedido.PENDIENTE;
        this.total = BigDecimal.ZERO;
    }

    // Añade una línea al pedido y recalcula el total automáticamente.
    // La lógica de negocio está aquí dentro de la entidad, no dispersa en el service.
    // Esto sigue el principio de "Tell, Don't Ask" — le dices al pedido que añada la línea,
    // no le pides su lista y la modificas desde fuera.
    public void agregarLinea(LineaPedido linea) {
        lineas.add(linea);
        recalcularTotal();
    }

    // Cambia el estado a CONFIRMADO cuando el pedido ha sido procesado correctamente.
    public void confirmar() {
        this.estado = EstadoPedido.CONFIRMADO;
    }

    // Cambia el estado a CANCELADO. En un sistema real también devolvería el stock.
    public void cancelar() {
        this.estado = EstadoPedido.CANCELADO;
    }

    // Método privado de utilidad — suma el precio de todas las líneas para obtener el total.
    // Usa Stream de Java 8+: itera la lista, mapea cada línea a su subtotal (precio × cantidad)
    // y los reduce sumándolos todos, empezando desde ZERO.
    private void recalcularTotal() {
        this.total = lineas.stream()
            .map(l -> l.getPrecioUnitario().multiply(BigDecimal.valueOf(l.getCantidad())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Getters de solo lectura para acceder a los campos privados.
    public Long getId() { return id; }
    public String getClienteNombre() { return clienteNombre; }
    public String getClienteCiudad() { return clienteCiudad; }
    public LocalDateTime getFechaPedido() { return fechaPedido; }
    public EstadoPedido getEstado() { return estado; }
    public BigDecimal getTotal() { return total; }
    public List<LineaPedido> getLineas() { return lineas; }
}
