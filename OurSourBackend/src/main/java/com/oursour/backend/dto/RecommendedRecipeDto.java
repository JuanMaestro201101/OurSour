package com.oursour.backend.dto;

import java.util.List;

public class RecommendedRecipeDto {
    private Long recipeId;
    private String title;
    private String description;
    private String difficulty;
    private Integer prepTimeMinutes;
    private String instructions;
    private String imageUrl;
    private Long ourSourProductId;
    private Integer matchPercentage;
    private int matchingIngredientsCount;
    private int totalRequiredIngredients;
    private List<MissingIngredientDto> missingIngredients;
    private boolean missingOurSourProduct;

    public RecommendedRecipeDto() {}

    public Long getRecipeId() { return recipeId; }
    public void setRecipeId(Long recipeId) { this.recipeId = recipeId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public Integer getPrepTimeMinutes() { return prepTimeMinutes; }
    public void setPrepTimeMinutes(Integer prepTimeMinutes) { this.prepTimeMinutes = prepTimeMinutes; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Long getOurSourProductId() { return ourSourProductId; }
    public void setOurSourProductId(Long ourSourProductId) { this.ourSourProductId = ourSourProductId; }
    public Integer getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(Integer matchPercentage) { this.matchPercentage = matchPercentage; }
    public int getMatchingIngredientsCount() { return matchingIngredientsCount; }
    public void setMatchingIngredientsCount(int matchingIngredientsCount) { this.matchingIngredientsCount = matchingIngredientsCount; }
    public int getTotalRequiredIngredients() { return totalRequiredIngredients; }
    public void setTotalRequiredIngredients(int totalRequiredIngredients) { this.totalRequiredIngredients = totalRequiredIngredients; }
    public List<MissingIngredientDto> getMissingIngredients() { return missingIngredients; }
    public void setMissingIngredients(List<MissingIngredientDto> missingIngredients) { this.missingIngredients = missingIngredients; }
    public boolean isMissingOurSourProduct() { return missingOurSourProduct; }
    public void setMissingOurSourProduct(boolean missingOurSourProduct) { this.missingOurSourProduct = missingOurSourProduct; }
}
