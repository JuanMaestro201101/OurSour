package com.oursour.backend.controller;

import com.oursour.backend.model.SearchMetric;
import com.oursour.backend.service.MetricsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/metrics")
@Tag(name = "Métricas y Tendencias", description = "Datos analíticos para el equipo de Our Sour")
public class MetricsController {

    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping
    @Operation(summary = "Obtener todas las métricas registradas")
    public ResponseEntity<List<SearchMetric>> getAllMetrics() {
        return ResponseEntity.ok(metricsService.getAllMetrics());
    }

    @GetMapping("/top-ingredients")
    @Operation(summary = "Ingredientes más buscados y seleccionados")
    public ResponseEntity<List<SearchMetric>> getTopIngredients() {
        return ResponseEntity.ok(metricsService.getTopIngredients());
    }

    @GetMapping("/top-recipes")
    @Operation(summary = "Recetas más consultadas")
    public ResponseEntity<List<SearchMetric>> getTopRecipes() {
        return ResponseEntity.ok(metricsService.getTopRecipes());
    }
}
