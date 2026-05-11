package com.miguel.tienda.dto;

import java.math.BigDecimal;
import java.util.List;

// DTO de respuesta para el endpoint de estadísticas del dashboard.
// Contiene todos los datos que necesitan los gráficos y el mapa.
public record StatsResponse(
    long totalProductos,
    long totalPedidos,
    BigDecimal totalVentas,
    long productosAgotados,
    long productosConStock,

    // Para el gráfico de barras: cantidad de productos por categoría.
    List<CategoriaStats> productosPorCategoria,

    // Para el mapa de ventas: pedidos e importe total por ciudad.
    List<CiudadStats> ventasPorCiudad,

    // Para la tabla del mapa: mismo contenido que ventasPorCiudad pero ordenado.
    List<VentaMensual> ventasPorMes
) {
    // Datos de una categoría para el gráfico de distribución de productos.
    public record CategoriaStats(String categoria, long cantidad) {}

    // Datos de una ciudad para el mapa de calor de ventas.
    public record CiudadStats(String ciudad, long totalPedidos, BigDecimal totalImporte) {}

    // Datos de un mes para el gráfico de línea de ventas históricas.
    public record VentaMensual(String mes, long totalPedidos, BigDecimal totalImporte) {}
}
