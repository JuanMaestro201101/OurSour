package com.oursour.backend.service;

import com.oursour.backend.model.Ingredient;
import com.oursour.backend.model.SearchMetric;
import com.oursour.backend.repository.IngredientRepository;
import com.oursour.backend.repository.SearchMetricRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class MetricsService {

    private final SearchMetricRepository searchMetricRepository;
    private final IngredientRepository ingredientRepository;

    public MetricsService(SearchMetricRepository searchMetricRepository, IngredientRepository ingredientRepository) {
        this.searchMetricRepository = searchMetricRepository;
        this.ingredientRepository = ingredientRepository;
    }

    public void recordIngredientSearches(Set<Long> ingredientIds) {
        if (ingredientIds == null || ingredientIds.isEmpty()) return;

        for (Long id : ingredientIds) {
            Optional<Ingredient> ingredient = ingredientRepository.findById(id);
            if (ingredient.isPresent()) {
                String term = ingredient.get().getName();
                incrementCount(term, "INGREDIENT");
            }
        }
    }

    public void recordRecipeView(String recipeTitle) {
        if (recipeTitle != null && !recipeTitle.isBlank()) {
            incrementCount(recipeTitle, "RECIPE");
        }
    }

    private void incrementCount(String term, String type) {
        Optional<SearchMetric> existing = searchMetricRepository.findByTermIgnoreCaseAndType(term, type);
        SearchMetric metric;
        if (existing.isPresent()) {
            metric = existing.get();
            metric.setCount(metric.getCount() + 1);
            metric.setLastSearchedAt(LocalDateTime.now());
        } else {
            metric = new SearchMetric(term, type, 1L);
        }
        searchMetricRepository.save(metric);
    }

    public List<SearchMetric> getTopIngredients() {
        return searchMetricRepository.findByTypeOrderByCountDesc("INGREDIENT");
    }

    public List<SearchMetric> getTopRecipes() {
        return searchMetricRepository.findByTypeOrderByCountDesc("RECIPE");
    }

    public List<SearchMetric> getAllMetrics() {
        return searchMetricRepository.findAll();
    }
}
