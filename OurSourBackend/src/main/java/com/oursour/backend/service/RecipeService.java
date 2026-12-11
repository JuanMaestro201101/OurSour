package com.oursour.backend.service;

import com.oursour.backend.dto.MissingIngredientDto;
import com.oursour.backend.dto.RecommendationResponse;
import com.oursour.backend.dto.RecommendedRecipeDto;
import com.oursour.backend.model.Category;
import com.oursour.backend.model.Product;
import com.oursour.backend.model.Recipe;
import com.oursour.backend.model.RecipeIngredient;
import com.oursour.backend.repository.ProductRepository;
import com.oursour.backend.repository.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final ProductRepository productRepository;
    private final MetricsService metricsService;

    public RecipeService(RecipeRepository recipeRepository, ProductRepository productRepository, MetricsService metricsService) {
        this.recipeRepository = recipeRepository;
        this.productRepository = productRepository;
        this.metricsService = metricsService;
    }

    public List<Recipe> findAll() {
        return recipeRepository.findAll();
    }

    public Optional<Recipe> findById(Long id) {
        Optional<Recipe> recipe = recipeRepository.findById(id);
        recipe.ifPresent(r -> metricsService.recordRecipeView(r.getTitle()));
        return recipe;
    }

    public boolean exists(Long id) {
        return recipeRepository.existsById(id);
    }

    public Recipe save(Recipe recipe) {
        return recipeRepository.save(recipe);
    }

    public void delete(Long id) {
        recipeRepository.deleteById(id);
    }

    public RecommendationResponse recommendRecipes(List<Long> userIngredientIds) {
        List<Recipe> allRecipes = recipeRepository.findAll();
        Set<Long> userIngredients = userIngredientIds != null ? new HashSet<>(userIngredientIds) : Collections.emptySet();

        metricsService.recordIngredientSearches(userIngredients);

        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p, (p1, p2) -> p1));

        List<RecommendedRecipeDto> recommendations = new ArrayList<>();

        for (Recipe recipe : allRecipes) {
            List<RecipeIngredient> recipeIngredients = recipe.getIngredients();
            if (recipeIngredients == null || recipeIngredients.isEmpty()) {
                continue;
            }

            int totalRequired = 0;
            int matches = 0;
            List<MissingIngredientDto> missingList = new ArrayList<>();
            boolean missingOurSour = false;

            for (RecipeIngredient ri : recipeIngredients) {
                if (Boolean.TRUE.equals(ri.getIsOptional())) {
                    continue;
                }
                totalRequired++;

                Long ingId = ri.getIngredient().getId();
                if (userIngredients.contains(ingId)) {
                    matches++;
                } else {
                    boolean isOurSour = ri.getIngredient().getCategory() == Category.PRODUCTO_OUR_SOUR;
                    if (isOurSour) {
                        missingOurSour = true;
                    }

                    Long ourSourProdId = recipe.getOurSourProductId();
                    Double prodPrice = null;
                    if (ourSourProdId != null && productMap.containsKey(ourSourProdId)) {
                        prodPrice = productMap.get(ourSourProdId).getPrice();
                    }

                    missingList.add(new MissingIngredientDto(
                            ingId,
                            ri.getIngredient().getName(),
                            ri.getIngredient().getCategory(),
                            ri.getAmount(),
                            ri.getUnit(),
                            isOurSour,
                            ourSourProdId,
                            prodPrice
                    ));
                }
            }

            if (totalRequired == 0) totalRequired = 1;
            int percentage = (int) Math.round(((double) matches / totalRequired) * 100);

            RecommendedRecipeDto dto = new RecommendedRecipeDto();
            dto.setRecipeId(recipe.getId());
            dto.setTitle(recipe.getTitle());
            dto.setDescription(recipe.getDescription());
            dto.setDifficulty(recipe.getDifficulty());
            dto.setPrepTimeMinutes(recipe.getPrepTimeMinutes());
            dto.setInstructions(recipe.getInstructions());
            dto.setImageUrl(recipe.getImageUrl());
            dto.setOurSourProductId(recipe.getOurSourProductId());
            dto.setMatchPercentage(percentage);
            dto.setMatchingIngredientsCount(matches);
            dto.setTotalRequiredIngredients(totalRequired);
            dto.setMissingIngredients(missingList);
            dto.setMissingOurSourProduct(missingOurSour);

            recommendations.add(dto);
        }

        recommendations.sort((a, b) -> Integer.compare(b.getMatchPercentage(), a.getMatchPercentage()));

        return new RecommendationResponse(recommendations.size(), recommendations);
    }
}
