package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.view.UsuarioScreen
import com.example.myapplication.view.auth.LoginScreen
import com.example.myapplication.view.auth.RegisterScreen
import com.example.myapplication.view.cart.CartScreen
import com.example.myapplication.view.checkout.CheckoutScreen
import com.example.myapplication.view.checkout.PaymentSandboxScreen
import com.example.myapplication.view.home.HomeScreen
import com.example.myapplication.view.ingredients.IngredientSelectionScreen
import com.example.myapplication.view.orders.OrderConfirmationScreen
import com.example.myapplication.view.orders.OrderHistoryScreen
import com.example.myapplication.view.products.ProductCatalogScreen
import com.example.myapplication.view.products.ProductDetailScreen
import com.example.myapplication.view.qr.QrScannerScreen
import com.example.myapplication.view.recipes.FavoritesScreen
import com.example.myapplication.view.recipes.RecipeDetailScreen
import com.example.myapplication.view.recipes.RecipeListScreen
import com.example.myapplication.viewmodel.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val usuarioViewModel: UsuarioViewModel = viewModel()
    val ingredienteViewModel: IngredienteViewModel = viewModel()
    val recetaViewModel: RecetaViewModel = viewModel()
    val productoViewModel: ProductoViewModel = viewModel()
    val cartViewModel: CartViewModel = viewModel()
    val checkoutViewModel: CheckoutViewModel = viewModel()
    val qrScannerViewModel: QrScannerViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                usuarioViewModel = usuarioViewModel,
                onLoginExitoso = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onIrARegistro = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                usuarioViewModel = usuarioViewModel,
                onRegistroExitoso = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onVolverALogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                usuarioViewModel = usuarioViewModel,
                ingredienteViewModel = ingredienteViewModel,
                cartViewModel = cartViewModel,
                onIrAIngredientes = { navController.navigate(Screen.Ingredients.route) },
                onIrARecomendaciones = { navController.navigate(Screen.Recommendations.route) },
                onIrACatalogo = { navController.navigate(Screen.Products.route) },
                onIrACarro = { navController.navigate(Screen.Cart.route) },
                onIrAFavoritos = { navController.navigate(Screen.Favorites.route) },
                onIrAHistoricoPedidos = { navController.navigate(Screen.OrderHistory.route) },
                onIrAQr = { navController.navigate(Screen.QrScanner.route) },
                onIrAUsuariosAdmin = { navController.navigate(Screen.UsuarioLegacy.route) }
            )
        }

        composable(Screen.Ingredients.route) {
            IngredientSelectionScreen(
                ingredienteViewModel = ingredienteViewModel,
                onVolver = { navController.popBackStack() },
                onVerRecomendaciones = { navController.navigate(Screen.Recommendations.route) }
            )
        }

        composable(Screen.Recommendations.route) {
            RecipeListScreen(
                recetaViewModel = recetaViewModel,
                ingredienteViewModel = ingredienteViewModel,
                onVolver = { navController.popBackStack() },
                onSeleccionarReceta = { id ->
                    navController.navigate(Screen.RecipeDetail.crearRuta(id))
                }
            )
        }

        composable(
            route = Screen.RecipeDetail.route,
            arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getInt("recipeId") ?: 1
            RecipeDetailScreen(
                recipeId = recipeId,
                recetaViewModel = recetaViewModel,
                ingredienteViewModel = ingredienteViewModel,
                productoViewModel = productoViewModel,
                cartViewModel = cartViewModel,
                onVolver = { navController.popBackStack() },
                onIrAlCarro = { navController.navigate(Screen.Cart.route) }
            )
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(
                recetaViewModel = recetaViewModel,
                onVolver = { navController.popBackStack() },
                onSeleccionarReceta = { id ->
                    navController.navigate(Screen.RecipeDetail.crearRuta(id))
                }
            )
        }

        composable(Screen.Products.route) {
            ProductCatalogScreen(
                productoViewModel = productoViewModel,
                cartViewModel = cartViewModel,
                onVolver = { navController.popBackStack() },
                onSeleccionarProducto = { id ->
                    navController.navigate(Screen.ProductDetail.crearRuta(id))
                },
                onIrAlCarro = { navController.navigate(Screen.Cart.route) }
            )
        }

        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 1
            ProductDetailScreen(
                productId = productId,
                productoViewModel = productoViewModel,
                cartViewModel = cartViewModel,
                onVolver = { navController.popBackStack() },
                onIrAlCarro = { navController.navigate(Screen.Cart.route) }
            )
        }

        composable(Screen.Cart.route) {
            CartScreen(
                cartViewModel = cartViewModel,
                onVolver = { navController.popBackStack() },
                onIrACheckout = { navController.navigate(Screen.Checkout.route) },
                onIrATienda = { navController.navigate(Screen.Products.route) }
            )
        }

        composable(Screen.Checkout.route) {
            CheckoutScreen(
                checkoutViewModel = checkoutViewModel,
                cartViewModel = cartViewModel,
                onVolver = { navController.popBackStack() },
                onIrAPago = { navController.navigate(Screen.Payment.route) }
            )
        }

        composable(Screen.Payment.route) {
            PaymentSandboxScreen(
                checkoutViewModel = checkoutViewModel,
                cartViewModel = cartViewModel,
                onVolver = { navController.popBackStack() },
                onPagoExitoso = {
                    navController.navigate(Screen.OrderConfirmation.route) {
                        popUpTo(Screen.Cart.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.OrderConfirmation.route) {
            OrderConfirmationScreen(
                checkoutViewModel = checkoutViewModel,
                onIrAInicio = {
                    checkoutViewModel.limpiarPedidoActual()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onIrAPedidos = {
                    checkoutViewModel.limpiarPedidoActual()
                    navController.navigate(Screen.OrderHistory.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }

        composable(Screen.OrderHistory.route) {
            OrderHistoryScreen(
                checkoutViewModel = checkoutViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Screen.QrScanner.route) {
            QrScannerScreen(
                qrScannerViewModel = qrScannerViewModel,
                onVolver = { navController.popBackStack() },
                onIrAProducto = { id ->
                    navController.navigate(Screen.ProductDetail.crearRuta(id))
                },
                onIrAReceta = { id ->
                    navController.navigate(Screen.RecipeDetail.crearRuta(id))
                }
            )
        }

        composable(Screen.UsuarioLegacy.route) {
            UsuarioScreen(
                usuarioViewModel = usuarioViewModel,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
