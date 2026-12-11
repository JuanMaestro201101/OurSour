package com.example.myapplication.view.products

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.ProductoOurSour
import com.example.myapplication.view.components.ErrorConexion
import com.example.myapplication.view.components.OurSourTopBar
import com.example.myapplication.viewmodel.CartViewModel
import com.example.myapplication.viewmodel.ProductoViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProductCatalogScreen(
    productoViewModel: ProductoViewModel,
    cartViewModel: CartViewModel,
    onVolver: () -> Unit,
    onSeleccionarProducto: (Int) -> Unit,
    onIrAlCarro: () -> Unit
) {
    val productos by productoViewModel.productos.collectAsState()
    val error by productoViewModel.error.collectAsState()
    val cantidadEnCarro by cartViewModel.cantidadTotalItems.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            OurSourTopBar(
                titulo = "Catálogo Our Sour",
                puedeRetroceder = true,
                alRetroceder = onVolver,
                acciones = {
                    IconButton(onClick = onIrAlCarro) {
                        BadgedBox(
                            badge = {
                                if (cantidadEnCarro > 0) {
                                    Badge { Text(cantidadEnCarro.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Carro")
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            if (productos.isEmpty() && error != null) {
                item { ErrorConexion(error ?: "", onReintentar = { productoViewModel.cargar() }) }
            }
            items(productos, key = { it.id }) { producto ->
                ProductoCard(
                    producto = producto,
                    onClick = { onSeleccionarProducto(producto.id) },
                    onAgregarAlCarro = {
                        cartViewModel.agregarProducto(producto, 1)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "${producto.nombre} añadido al carro",
                                actionLabel = "Ver Carro"
                            ).let { res ->
                                if (res == SnackbarResult.ActionPerformed) {
                                    onIrAlCarro()
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ProductoCard(
    producto: ProductoOurSour,
    onClick: () -> Unit,
    onAgregarAlCarro: () -> Unit
) {
    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "CL"))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = producto.badge,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalDrink,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${producto.volumenMl} ml",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = producto.nombre,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = producto.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatoMoneda.format(producto.precio),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Button(
                    onClick = onAgregarAlCarro,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Agregar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
