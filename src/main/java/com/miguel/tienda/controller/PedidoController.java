package com.miguel.tienda.controller;

import com.miguel.tienda.dto.PedidoRequest;
import com.miguel.tienda.dto.PedidoResponse;
import com.miguel.tienda.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// @RestController: controller que devuelve JSON automáticamente en todos sus métodos.
@RestController

// @RequestMapping: URL base para todos los endpoints de pedidos.
@RequestMapping("/api/pedidos")
public class PedidoController {

    // Solo el servicio — el controller no conoce ni el repositorio ni la base de datos.
    private final PedidoService pedidoService;

    // Inyección por constructor.
    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // GET /api/pedidos — devuelve todos los pedidos.
    @GetMapping
    public List<PedidoResponse> listar() {
        return pedidoService.listarTodos();
    }

    // GET /api/pedidos/3 — devuelve el pedido con id=3.
    // @PathVariable extrae el {id} de la URL.
    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id) {
        return pedidoService.buscarPorId(id);
    }

    // POST /api/pedidos — crea un nuevo pedido completo con sus líneas.
    // @Valid activa la validación en cascada: valida el PedidoRequest y,
    // gracias a @Valid sobre la lista, también cada LineaRequest dentro.
    // Si el cliente envía una lista vacía o sin nombre, devuelve HTTP 400 con los errores.
    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest request) {
        // HTTP 201 Created al crear un nuevo pedido exitosamente.
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(request));
    }

    // @PatchMapping: responde a PATCH /api/pedidos/3/cancelar.
    // PATCH es el verbo HTTP para modificaciones parciales (solo cambiamos el estado, no todo el pedido).
    // Es más correcto que PUT aquí porque no estamos reemplazando el pedido completo.
    @PatchMapping("/{id}/cancelar")
    public PedidoResponse cancelar(@PathVariable Long id) {
        return pedidoService.cancelar(id);
    }
}
