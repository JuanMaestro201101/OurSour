package com.oursour.backend.controller;

import com.oursour.backend.dto.RecommendationRequest;
import com.oursour.backend.dto.RecommendationResponse;
import com.oursour.backend.model.Recipe;
import com.oursour.backend.service.RecipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@Tag(name = "Recetas y Recomendador", description = "Motor de sugerencia de recetas e información de cócteles")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las recetas")
    public ResponseEntity<List<Recipe>> getAllRecipes() {
        return ResponseEntity.ok(recipeService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de receta por ID")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {
        return recipeService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/recommend")
    @Operation(summary = "Motor de recomendación: Obtener recetas recomendadas según ingredientes disponibles")
    public ResponseEntity<RecommendationResponse> recommendRecipes(@RequestBody RecommendationRequest request) {
        return ResponseEntity.ok(recipeService.recommendRecipes(request.getIngredientIds()));
    }

    @PostMapping
    @Operation(summary = "Crear nueva receta con sus ingredientes")
    public ResponseEntity<Recipe> createRecipe(@RequestBody Recipe recipe) {
        return ResponseEntity.ok(recipeService.save(recipe));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar receta (solo ADMIN)")
    public ResponseEntity<Recipe> updateRecipe(@PathVariable Long id, @RequestBody Recipe recipe) {
        if (!recipeService.exists(id)) return ResponseEntity.notFound().build();
        recipe.setId(id);
        return ResponseEntity.ok(recipeService.save(recipe));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar receta (solo ADMIN)")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id) {
        if (!recipeService.exists(id)) return ResponseEntity.notFound().build();
        recipeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
