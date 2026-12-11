package com.oursour.backend.dto;

import java.util.List;

public class RecommendationResponse {
    private int totalMatches;
    private List<RecommendedRecipeDto> recommendations;

    public RecommendationResponse() {}

    public RecommendationResponse(int totalMatches, List<RecommendedRecipeDto> recommendations) {
        this.totalMatches = totalMatches;
        this.recommendations = recommendations;
    }

    public int getTotalMatches() { return totalMatches; }
    public void setTotalMatches(int totalMatches) { this.totalMatches = totalMatches; }
    public List<RecommendedRecipeDto> getRecommendations() { return recommendations; }
    public void setRecommendations(List<RecommendedRecipeDto> recommendations) { this.recommendations = recommendations; }
}
