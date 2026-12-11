package com.example.myapplication.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Ingredients : Screen("ingredients")
    object Recommendations : Screen("recommendations")
    object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun crearRuta(recipeId: Int) = "recipe_detail/$recipeId"
    }
    object Favorites : Screen("favorites")
    object Products : Screen("products")
    object ProductDetail : Screen("product_detail/{productId}") {
        fun crearRuta(productId: Int) = "product_detail/$productId"
    }
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object Payment : Screen("payment")
    object OrderConfirmation : Screen("order_confirmation")
    object OrderHistory : Screen("order_history")
    object QrScanner : Screen("qr_scanner")
    object UsuarioLegacy : Screen("usuario_admin")
}
