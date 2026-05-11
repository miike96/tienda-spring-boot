package com.miguel.tienda.service;

import com.miguel.tienda.domain.EstadoPedido;
import com.miguel.tienda.domain.Pedido;
import com.miguel.tienda.domain.Producto;
import com.miguel.tienda.dto.StatsResponse;
import com.miguel.tienda.repository.PedidoRepository;
import com.miguel.tienda.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsService {

    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;

    public StatsService(ProductoRepository productoRepository, PedidoRepository pedidoRepository) {
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public StatsResponse obtenerStats() {
        List<Producto> productos = productoRepository.findAll();
        List<Pedido> pedidos = pedidoRepository.findAll();

        // Totales generales
        long totalProductos = productos.size();
        long productosAgotados = productos.stream().filter(p -> p.getStock() == 0).count();
        long productosConStock = totalProductos - productosAgotados;
        long totalPedidos = pedidos.size();

        BigDecimal totalVentas = pedidos.stream()
            .filter(p -> p.getEstado() == EstadoPedido.CONFIRMADO)
            .map(Pedido::getTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Productos agrupados por categoría para el gráfico de barras
        Map<String, Long> porCategoria = productos.stream()
            .filter(p -> p.getCategoria() != null)
            .collect(Collectors.groupingBy(
                p -> p.getCategoria().getNombre(),
                Collectors.counting()
            ));

        List<StatsResponse.CategoriaStats> categoriaStats = porCategoria.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .map(e -> new StatsResponse.CategoriaStats(e.getKey(), e.getValue()))
            .toList();

        // Pedidos agrupados por ciudad para el mapa
        Map<String, List<Pedido>> porCiudad = pedidos.stream()
            .filter(p -> p.getClienteCiudad() != null && !p.getClienteCiudad().isBlank())
            .collect(Collectors.groupingBy(Pedido::getClienteCiudad));

        List<StatsResponse.CiudadStats> ciudadStats = porCiudad.entrySet().stream()
            .map(e -> {
                BigDecimal totalImporte = e.getValue().stream()
                    .map(Pedido::getTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                return new StatsResponse.CiudadStats(e.getKey(), e.getValue().size(), totalImporte);
            })
            .sorted(Comparator.comparingLong(StatsResponse.CiudadStats::totalPedidos).reversed())
            .toList();

        // Pedidos agrupados por mes (formato "MMM yyyy") para el gráfico de línea
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy", new Locale("es", "ES"));
        Map<String, List<Pedido>> porMes = pedidos.stream()
            .collect(Collectors.groupingBy(p -> p.getFechaPedido().format(formatter)));

        List<StatsResponse.VentaMensual> ventasMensuales = porMes.entrySet().stream()
            .map(e -> {
                BigDecimal totalMes = e.getValue().stream()
                    .map(Pedido::getTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                return new StatsResponse.VentaMensual(e.getKey(), e.getValue().size(), totalMes);
            })
            .toList();

        return new StatsResponse(
            totalProductos, totalPedidos, totalVentas,
            productosAgotados, productosConStock,
            categoriaStats, ciudadStats, ventasMensuales
        );
    }
}
