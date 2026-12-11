package com.oursour.backend.controller;

import com.oursour.backend.model.Category;
import com.oursour.backend.model.Ingredient;
import com.oursour.backend.service.IngredientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
@Tag(name = "Ingredientes", description = "Catálogo de ingredientes para coctelería")
public class IngredientController {

    private final IngredientService ingredientService;

    public IngredientController(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los ingredientes")
    public ResponseEntity<List<Ingredient>> getAllIngredients() {
        return ResponseEntity.ok(ingredientService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener ingrediente por ID")
    public ResponseEntity<Ingredient> getIngredientById(@PathVariable Long id) {
        return ingredientService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Filtrar ingredientes por categoría")
    public ResponseEntity<List<Ingredient>> getByCategory(@PathVariable Category category) {
        return ResponseEntity.ok(ingredientService.findByCategory(category));
    }

    @GetMapping("/categories")
    @Operation(summary = "Listar todas las categorías disponibles")
    public ResponseEntity<List<Category>> getCategories() {
        return ResponseEntity.ok(Arrays.asList(Category.values()));
    }

    @PostMapping
    @Operation(summary = "Crear nuevo ingrediente")
    public ResponseEntity<Ingredient> createIngredient(@RequestBody Ingredient ingredient) {
        return ResponseEntity.ok(ingredientService.save(ingredient));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar ingrediente (solo ADMIN)")
    public ResponseEntity<Ingredient> updateIngredient(@PathVariable Long id, @RequestBody Ingredient ingredient) {
        if (ingredientService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        ingredient.setId(id);
        return ResponseEntity.ok(ingredientService.save(ingredient));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar ingrediente (solo ADMIN)")
    public ResponseEntity<Void> deleteIngredient(@PathVariable Long id) {
        if (ingredientService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        ingredientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
