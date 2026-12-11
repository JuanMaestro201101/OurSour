package com.example.myapplication.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val fullName: String, val email: String, val password: String)
data class AuthResponse(val token: String, val id: Long, val email: String, val fullName: String, val role: String)

data class ProductDto(
    val id: Long,
    val name: String,
    val description: String?,
    val price: Double,
    val stock: Int,
    val volumeMl: Int?
)

data class IngredientDto(
    val id: Long,
    val name: String,
    val category: String,
    val defaultUnit: String?,
    val description: String?
)

data class RecipeIngredientDto(
    val ingredient: IngredientDto,
    val amount: Double?,
    val unit: String?,
    val isOptional: Boolean?
)

data class RecipeDto(
    val id: Long,
    val title: String,
    val description: String?,
    val difficulty: String?,
    val prepTimeMinutes: Int?,
    val instructions: String?,
    val ourSourProductId: Long?,
    val ingredients: List<RecipeIngredientDto>
)

data class RecommendationRequest(val ingredientIds: List<Long>)
data class MissingIngredientDto(val ingredientId: Long)
data class RecommendedRecipeDto(
    val recipeId: Long,
    val matchPercentage: Int,
    val missingIngredients: List<MissingIngredientDto>,
    val missingOurSourProduct: Boolean
)
data class RecommendationResponse(val recommendations: List<RecommendedRecipeDto>)

data class OrderItemRequest(val productId: Long, val quantity: Int)
data class OrderRequest(
    val shippingAddress: String,
    val city: String,
    val paymentMethod: String,
    val items: List<OrderItemRequest>
)
data class OrderItemDto(val quantity: Int)
data class OrderDto(
    val id: Long,
    val orderDate: String?,
    val shippingAddress: String,
    val city: String,
    val total: Double,
    val status: String,
    val items: List<OrderItemDto>
)

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @GET("api/products")
    suspend fun productos(): List<ProductDto>

    @GET("api/ingredients")
    suspend fun ingredientes(): List<IngredientDto>

    @GET("api/recipes")
    suspend fun recetas(): List<RecipeDto>

    @POST("api/recipes/recommend")
    suspend fun recomendar(@Body body: RecommendationRequest): RecommendationResponse

    @POST("api/orders")
    suspend fun crearPedido(@Body body: OrderRequest): OrderDto

    @GET("api/orders/me")
    suspend fun misPedidos(): List<OrderDto>
}
