package com.example.myapplication.view.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.viewmodel.CartViewModel
import com.example.myapplication.viewmodel.IngredienteViewModel
import com.example.myapplication.viewmodel.UsuarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    usuarioViewModel: UsuarioViewModel,
    ingredienteViewModel: IngredienteViewModel,
    cartViewModel: CartViewModel,
    onIrAIngredientes: () -> Unit,
    onIrARecomendaciones: () -> Unit,
    onIrACatalogo: () -> Unit,
    onIrACarro: () -> Unit,
    onIrAFavoritos: () -> Unit,
    onIrAHistoricoPedidos: () -> Unit,
    onIrAQr: () -> Unit,
    onIrAUsuariosAdmin: () -> Unit
) {
    val despensa by ingredienteViewModel.despensaLocal.collectAsState()
    val cantidadEnCarro by cartViewModel.cantidadTotalItems.collectAsState()
    val usuarioActivo by usuarioViewModel.usuarioActivo.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalBar,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "OUR SOUR",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onIrAQr) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Escanear QR"
                        )
                    }
                    IconButton(onClick = onIrACarro) {
                        BadgedBox(
                            badge = {
                                if (cantidadEnCarro > 0) {
                                    Badge { Text(cantidadEnCarro.toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Carro"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Text(
                            text = "¡Hola, ${usuarioActivo?.nombre ?: "Bartender"}!",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "¿Qué tienes en tu barra hoy? Selecciona tus ingredientes y descubre qué cócteles premium puedes preparar al instante.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Kitchen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ingredientes en tu bar: ${despensa.size} (Guardados en Room)",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Módulos Principales",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                MenuCardItem(
                    titulo = "1. Seleccionar Ingredientes (Mi Bar)",
                    descripcion = "Marca licores, frutas y mixers disponibles en casa. Persistidos en BD local.",
                    icono = Icons.Default.Checklist,
                    badge = "${despensa.size} activos",
                    onClick = onIrAIngredientes
                )
            }

            item {
                MenuCardItem(
                    titulo = "2. Recomendador de Recetas",
                    descripcion = "Calcula compatibilidad (%) según los ingredientes de tu bar y detecta faltantes.",
                    icono = Icons.Default.AutoAwesome,
                    badge = "Recomendador",
                    onClick = onIrARecomendaciones
                )
            }

            item {
                MenuCardItem(
                    titulo = "3. Catálogo Our Sour",
                    descripcion = "Bases artesanales para Pisco, Gin y Maracuyá Sour. Compra directa.",
                    icono = Icons.Default.Storefront,
                    badge = "Tienda",
                    onClick = onIrACatalogo
                )
            }

            item {
                MenuCardItem(
                    titulo = "4. Escanear Botella / Código QR",
                    descripcion = "Lector de QR mediante cámara del dispositivo o simulación en vivo.",
                    icono = Icons.Default.QrCodeScanner,
                    badge = "Cámara",
                    onClick = onIrAQr
                )
            }

            item {
                MenuCardItem(
                    titulo = "5. Cócteles Favoritos",
                    descripcion = "Tus recetas preferidas con notas de preparación guardadas en Room.",
                    icono = Icons.Default.Favorite,
                    badge = "Room DB",
                    onClick = onIrAFavoritos
                )
            }

            item {
                MenuCardItem(
                    titulo = "6. Historial de Pedidos (Checkout)",
                    descripcion = "Resumen de compras simuladas con Sandbox y seguimiento de despacho.",
                    icono = Icons.Default.ReceiptLong,
                    badge = "Sandbox",
                    onClick = onIrAHistoricoPedidos
                )
            }

            item {
                MenuCardItem(
                    titulo = "7. Gestión de Usuarios (BD Room)",
                    descripcion = "Administración local de cuentas de usuario guardadas en Room.",
                    icono = Icons.Default.ManageAccounts,
                    badge = "Usuarios",
                    onClick = onIrAUsuariosAdmin
                )
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun MenuCardItem(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    badge: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = titulo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            ) {
                Text(
                    text = badge,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
