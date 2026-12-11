package com.oursour.backend;

import com.oursour.backend.dto.RecommendationResponse;
import com.oursour.backend.dto.RecommendedRecipeDto;
import com.oursour.backend.model.*;
import com.oursour.backend.repository.ProductRepository;
import com.oursour.backend.repository.RecipeRepository;
import com.oursour.backend.service.MetricsService;
import com.oursour.backend.service.RecipeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeRecommendationServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private MetricsService metricsService;

    private RecipeService recipeService;

    private Ingredient pisco;
    private Ingredient ourSourLimon;
    private Ingredient hielo;
    private Recipe piscoSour;

    @BeforeEach
    void setUp() {
        recipeService = new RecipeService(recipeRepository, productRepository, metricsService);

        pisco = new Ingredient("Pisco 40", Category.DESTILADO, "oz", "Pisco");
        pisco.setId(1L);

        ourSourLimon = new Ingredient("Our Sour Limon", Category.PRODUCTO_OUR_SOUR, "oz", "Mix sour");
        ourSourLimon.setId(2L);

        hielo = new Ingredient("Hielo", Category.OTRO, "cubos", "Hielo");
        hielo.setId(3L);

        piscoSour = new Recipe("Pisco Sour", "Clasico sour", "Facil", 3, "Batir y servir", 100L, "img.jpg");
        piscoSour.setId(10L);
        piscoSour.addIngredient(new RecipeIngredient(pisco, 2.5, "oz", false));
        piscoSour.addIngredient(new RecipeIngredient(ourSourLimon, 3.0, "oz", false));
        piscoSour.addIngredient(new RecipeIngredient(hielo, 4.0, "cubos", false));
    }

    @Test
    void test100PercentMatchWhenAllIngredientsArePresent() {
        when(recipeRepository.findAll()).thenReturn(List.of(piscoSour));
        when(productRepository.findAll()).thenReturn(Collections.emptyList());

        RecommendationResponse response = recipeService.recommendRecipes(List.of(1L, 2L, 3L));

        assertNotNull(response);
        assertEquals(1, response.getTotalMatches());
        RecommendedRecipeDto dto = response.getRecommendations().get(0);
        assertEquals(100, dto.getMatchPercentage());
        assertEquals(3, dto.getMatchingIngredientsCount());
        assertTrue(dto.getMissingIngredients().isEmpty());
        assertFalse(dto.isMissingOurSourProduct());
    }

    @Test
    void testPartialMatchAndMissingOurSourProduct() {
        when(recipeRepository.findAll()).thenReturn(List.of(piscoSour));
        Product sourProduct = new Product("Our Sour Limon", "Mix", 12990.0, 10, 1000, "img.jpg");
        sourProduct.setId(100L);
        when(productRepository.findAll()).thenReturn(List.of(sourProduct));

        RecommendationResponse response = recipeService.recommendRecipes(List.of(1L, 3L));

        assertNotNull(response);
        RecommendedRecipeDto dto = response.getRecommendations().get(0);
        assertEquals(67, dto.getMatchPercentage());
        assertEquals(1, dto.getMissingIngredients().size());
        assertTrue(dto.isMissingOurSourProduct());
        assertEquals("Our Sour Limon", dto.getMissingIngredients().get(0).getName());
        assertEquals(12990.0, dto.getMissingIngredients().get(0).getOurSourProductPrice());
    }
}
