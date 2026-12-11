package com.oursour.backend.dto;

import com.oursour.backend.model.Category;

public class MissingIngredientDto {
    private Long ingredientId;
    private String name;
    private Category category;
    private Double amount;
    private String unit;
    private Boolean isOurSourProduct;
    private Long ourSourProductId;
    private Double ourSourProductPrice;

    public MissingIngredientDto() {}

    public MissingIngredientDto(Long ingredientId, String name, Category category, Double amount, String unit, Boolean isOurSourProduct, Long ourSourProductId, Double ourSourProductPrice) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.category = category;
        this.amount = amount;
        this.unit = unit;
        this.isOurSourProduct = isOurSourProduct;
        this.ourSourProductId = ourSourProductId;
        this.ourSourProductPrice = ourSourProductPrice;
    }

    public Long getIngredientId() { return ingredientId; }
    public void setIngredientId(Long ingredientId) { this.ingredientId = ingredientId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Boolean getIsOurSourProduct() { return isOurSourProduct; }
    public void setIsOurSourProduct(Boolean ourSourProduct) { isOurSourProduct = ourSourProduct; }
    public Long getOurSourProductId() { return ourSourProductId; }
    public void setOurSourProductId(Long ourSourProductId) { this.ourSourProductId = ourSourProductId; }
    public Double getOurSourProductPrice() { return ourSourProductPrice; }
    public void setOurSourProductPrice(Double ourSourProductPrice) { this.ourSourProductPrice = ourSourProductPrice; }
}
