package com.miguel.tienda.dto;

import com.miguel.tienda.domain.LineaPedido;
import com.miguel.tienda.domain.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// DTO de salida que representa un pedido completo tal como lo ve el cliente.
// Es un record de nivel superior que contiene otro record anidado (LineaResponse).
// No exponemos la entidad Pedido directamente para evitar ciclos de serialización JSON
// (Pedido → LineaPedido → Pedido → ...) que causarían un StackOverflowError.
public record PedidoResponse(
    Long id,
    String clienteNombre,
    String clienteCiudad,
    LocalDateTime fechaPedido,
    String estado,        // el enum EstadoPedido se convierte a String para el JSON
    BigDecimal total,
    List<LineaResponse> lineas
) {

    // Record anidado: representa cada línea dentro de la respuesta del pedido.
    // Al ser static no necesita una instancia de PedidoResponse para existir.
    public record LineaResponse(
        Long productoId,
        String productoNombre,
        int cantidad,
        BigDecimal precioUnitario
    ) {
        // Método factory que convierte una entidad LineaPedido en este DTO.
        // Accede al producto de la línea para extraer su ID y nombre.
        public static LineaResponse from(LineaPedido l) {
            return new LineaResponse(
                l.getProducto().getId(),
                l.getProducto().getNombre(),
                l.getCantidad(),
                l.getPrecioUnitario()
            );
        }
    }

    // Método factory principal: convierte la entidad Pedido (con todas sus líneas)
    // en este DTO de respuesta.
    // Usa stream + map para convertir cada LineaPedido en un LineaResponse.
    // .toList() es el método compacto de Java 16+ (equivale a .collect(Collectors.toList())).
    public static PedidoResponse from(Pedido p) {
        return new PedidoResponse(
            p.getId(),
            p.getClienteNombre(),
            p.getClienteCiudad(),
            p.getFechaPedido(),
            p.getEstado().name(),   // .name() devuelve el nombre del enum como String
            p.getTotal(),
            p.getLineas().stream().map(LineaResponse::from).toList()
        );
    }
}
