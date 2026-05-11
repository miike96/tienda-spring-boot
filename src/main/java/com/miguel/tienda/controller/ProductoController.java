package com.miguel.tienda.controller;

import com.miguel.tienda.dto.ProductoRequest;
import com.miguel.tienda.dto.ProductoResponse;
import com.miguel.tienda.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// @RestController: combina dos anotaciones en una:
//   @Controller → registra esta clase como un controller de Spring MVC.
//   @ResponseBody → todos los métodos devuelven JSON automáticamente (Jackson lo serializa).
// Sin @ResponseBody tendríamos que poner @ResponseBody en cada método por separado.
@RestController

// @RequestMapping: URL base para todos los endpoints de este controller.
// Todos los métodos de esta clase responden a rutas que empiezan por /api/productos.
@RequestMapping("/api/productos")
public class ProductoController {

    // El controller no accede al repositorio directamente — solo habla con el service.
    // Esto respeta la separación de capas: el controller no contiene lógica de negocio.
    private final ProductoService productoService;

    // Inyección por constructor — Spring inyecta el ProductoService automáticamente.
    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // @GetMapping: este método responde a peticiones GET /api/productos
    // GET es el verbo HTTP para obtener/leer recursos, sin modificar nada.
    // Devuelve la lista completa de productos como JSON.
    @GetMapping
    public List<ProductoResponse> listar() {
        return productoService.listarTodos();
    }

    // GET /api/productos/disponibles — productos con stock > 0.
    // Este endpoint va ANTES de /{id} para que Spring no intente resolver "disponibles" como un ID.
    @GetMapping("/disponibles")
    public List<ProductoResponse> disponibles() {
        return productoService.listarConStock();
    }

    // GET /api/productos/buscar?nombre=java
    // @RequestParam: extrae el parámetro "nombre" de la query string de la URL (?nombre=...).
    @GetMapping("/buscar")
    public List<ProductoResponse> buscar(@RequestParam String nombre) {
        return productoService.buscarPorNombre(nombre);
    }

    // GET /api/productos/5
    // @PathVariable: extrae el valor {id} de la propia URL y lo asigna al parámetro Long id.
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }

    // @PostMapping: responde a POST /api/productos — crea un nuevo producto.
    // POST es el verbo HTTP para crear recursos nuevos.
    // @RequestBody: deserializa el JSON del cuerpo de la petición en un ProductoRequest.
    // @Valid: activa las validaciones de Bean Validation sobre el ProductoRequest
    //         (@NotBlank, @Positive, @Min...). Si algo falla, lanza MethodArgumentNotValidException
    //         que captura el GlobalExceptionHandler devolviendo HTTP 400.
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        // ResponseEntity permite controlar el código HTTP de la respuesta.
        // .status(HttpStatus.CREATED) → HTTP 201, que es el código correcto para "recurso creado".
        // .body(...) → el cuerpo de la respuesta con el producto creado (incluyendo su nuevo ID).
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    // @PutMapping: responde a PUT /api/productos/5 — actualiza el producto con id=5.
    // PUT reemplaza el recurso completo (en este caso actualizamos precio y stock).
    // @Valid activa las validaciones del ProductoRequest.
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        // Spring devuelve automáticamente HTTP 200 y el JSON del objeto retornado.
        return productoService.actualizar(id, request);
    }

    // @DeleteMapping: responde a DELETE /api/productos/5 — elimina el producto con id=5.
    // DELETE es el verbo HTTP para eliminar recursos.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        // HTTP 204 No Content: la operación fue exitosa pero no hay contenido que devolver.
        // Es el código correcto para DELETE — diferente a 200 que implica devolver algo.
        return ResponseEntity.noContent().build();
    }
}
