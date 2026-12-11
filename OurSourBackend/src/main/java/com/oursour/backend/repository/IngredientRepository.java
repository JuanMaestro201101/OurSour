package com.oursour.backend.repository;

import com.oursour.backend.model.Category;
import com.oursour.backend.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    List<Ingredient> findByCategory(Category category);
    Optional<Ingredient> findByNameIgnoreCase(String name);
    List<Ingredient> findByNameContainingIgnoreCase(String name);
}
