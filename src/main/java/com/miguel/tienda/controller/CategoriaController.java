package com.miguel.tienda.controller;

import com.miguel.tienda.repository.CategoriaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Expone las categorías como recurso de solo lectura.
// Usado principalmente por el panel de administración para poblar el selector
// de categorías al crear o editar un producto.
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // GET /api/categorias — lista todas las categorías.
    // Devolvemos un DTO mínimo (id + nombre) en lugar de la entidad completa
    // para evitar serializar la lista LAZY de productos y su posible LazyInitializationException.
    @GetMapping
    public List<CategoriaDto> listar() {
        return categoriaRepository.findAll().stream()
            .map(c -> new CategoriaDto(c.getId(), c.getNombre()))
            .toList();
    }

    // Record anidado como DTO de salida. Al ser privado del controller, no necesita
    // estar en el paquete dto/ — es un detalle de implementación de este endpoint.
    record CategoriaDto(Long id, String nombre) {}
}
