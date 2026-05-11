package com.miguel.tienda.controller;

import com.miguel.tienda.dto.StatsResponse;
import com.miguel.tienda.service.StatsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    // GET /api/stats — devuelve todas las estadísticas para el dashboard.
    @GetMapping
    public StatsResponse obtener() {
        return statsService.obtenerStats();
    }
}
