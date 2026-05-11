package com.miguel.tienda.service;

import com.miguel.tienda.domain.*;
import com.miguel.tienda.dto.*;
import com.miguel.tienda.exception.RecursoNoEncontradoException;
import com.miguel.tienda.repository.PedidoRepository;
import com.miguel.tienda.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

// @Service: bean de la capa de negocio para la gestión de pedidos.
// Spring lo detecta, lo instancia y lo inyecta donde sea necesario.
@Service
public class PedidoService {

    // Campos final con inyección por constructor — mismo patrón que ProductoService.
    // ProductoRepository es necesario aquí porque crear un pedido reduce el stock.
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    // Constructor: Spring inyecta ambos repositorios automáticamente al crear el servicio.
    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    // Lectura optimizada con readOnly = true.
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        // Convierte cada entidad Pedido a su DTO de respuesta usando el método factory from().
        return pedidoRepository.findAll().stream()
            .map(PedidoResponse::from)
            .toList();
    }

    // Busca un pedido por ID o lanza 404 si no existe.
    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        return PedidoResponse.from(
            pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado: " + id))
        );
    }

    // Crea un pedido completo: valida stock, reduce unidades y persiste todo en una sola transacción.
    // @Transactional garantiza atomicidad: si algo falla en el proceso (producto no existe,
    // stock insuficiente, error al guardar), TODOS los cambios se revierten automáticamente.
    // Nunca quedará el stock reducido sin el pedido guardado, ni viceversa.
    @Transactional
    public PedidoResponse crear(PedidoRequest request) {
        // Creamos el pedido en estado PENDIENTE con total en cero.
        Pedido pedido = new Pedido(request.clienteNombre(), request.clienteCiudad());

        // Procesamos cada línea del pedido (cada producto que el cliente quiere comprar).
        for (LineaRequest lr : request.lineas()) {

            // Buscamos el producto — si no existe lanzamos excepción y toda la transacción hace rollback.
            Producto producto = productoRepository.findById(lr.productoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + lr.productoId()));

            // reducirStock() valida que haya suficiente stock antes de reducirlo.
            // Si no hay stock, lanza StockInsuficienteException → rollback de toda la transacción.
            // El stock del producto queda modificado en memoria — JPA lo persistirá al final.
            producto.reducirStock(lr.cantidad());

            // Creamos la línea del pedido: captura el precio actual del producto como snapshot.
            LineaPedido linea = new LineaPedido(pedido, producto, lr.cantidad());

            // agregarLinea añade la línea a la lista y recalcula el total del pedido automáticamente.
            pedido.agregarLinea(linea);
        }

        // Marcamos el pedido como CONFIRMADO — todas las líneas se han procesado correctamente.
        pedido.confirmar();

        // save() persiste el pedido y, gracias a cascade = ALL en @OneToMany,
        // también persiste todas las LineaPedido automáticamente.
        // La modificación del stock de los productos también se persiste (dirty checking de JPA).
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    // Cancela un pedido cambiando su estado a CANCELADO.
    // En un sistema real también devolvería el stock de cada producto.
    @Transactional
    public PedidoResponse cancelar(Long id) {
        // Buscamos el pedido o lanzamos 404.
        Pedido pedido = pedidoRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado: " + id));

        // cancelar() cambia el estado del pedido en memoria.
        // JPA detectará el cambio (dirty checking) y ejecutará el UPDATE al cerrar la transacción.
        pedido.cancelar();
        return PedidoResponse.from(pedido);
    }
}
