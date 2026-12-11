package com.oursour.backend.dto;

import java.util.List;

public class RecommendationRequest {
    private List<Long> ingredientIds;

    public RecommendationRequest() {}

    public RecommendationRequest(List<Long> ingredientIds) {
        this.ingredientIds = ingredientIds;
    }

    public List<Long> getIngredientIds() { return ingredientIds; }
    public void setIngredientIds(List<Long> ingredientIds) { this.ingredientIds = ingredientIds; }
}
