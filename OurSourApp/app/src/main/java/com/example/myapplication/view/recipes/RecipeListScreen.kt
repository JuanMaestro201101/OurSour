package com.example.myapplication.view.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.repository.RecetaRecomendada
import com.example.myapplication.view.components.ErrorConexion
import com.example.myapplication.view.components.OurSourTopBar
import com.example.myapplication.viewmodel.IngredienteViewModel
import com.example.myapplication.viewmodel.RecetaViewModel

@Composable
fun RecipeListScreen(
    recetaViewModel: RecetaViewModel,
    ingredienteViewModel: IngredienteViewModel,
    onVolver: () -> Unit,
    onSeleccionarReceta: (Int) -> Unit
) {
    val despensaIds by ingredienteViewModel.despensaIds.collectAsState()
    val busqueda by recetaViewModel.busqueda.collectAsState()

    val todas by recetaViewModel.recomendaciones.collectAsState()
    val error by recetaViewModel.error.collectAsState()

    LaunchedEffect(despensaIds) {
        recetaViewModel.cargarRecomendaciones(despensaIds)
    }

    val recomendaciones = remember(todas, busqueda) {
        val q = busqueda.trim().lowercase()
        if (q.isEmpty()) todas else todas.filter { it.receta.titulo.lowercase().contains(q) }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(todas) { listState.scrollToItem(0) }

    Scaffold(
        topBar = {
            OurSourTopBar(
                titulo = "Recetas Recomendadas",
                puedeRetroceder = true,
                alRetroceder = onVolver
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = busqueda,
                onValueChange = { recetaViewModel.setBusqueda(it) },
                label = { Text("Buscar cóctel...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Mostrando ${recomendaciones.size} recetas ordenadas por compatibilidad",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (todas.isEmpty() && error != null) {
                    item { ErrorConexion(error ?: "", onReintentar = { recetaViewModel.cargarRecomendaciones(despensaIds) }) }
                }
                items(recomendaciones, key = { it.receta.id }) { item ->
                    RecetaRecomendadaCard(
                        item = item,
                        onClick = { onSeleccionarReceta(item.receta.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun RecetaRecomendadaCard(
    item: RecetaRecomendada,
    onClick: () -> Unit
) {
    val porcentaje = item.porcentajeCompatibilidad
    val colorBadge = when {
        porcentaje == 100 -> Color(0xFF10B981)
        porcentaje >= 60 -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }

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
                Text(
                    text = item.receta.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorBadge.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "$porcentaje% MATCH",
                        color = colorBadge,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.receta.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${item.ingredientesDisponibles.size} disponibles",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (item.ingredientesFaltantes.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${item.ingredientesFaltantes.size} faltantes",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (item.faltaProductoOurSour) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "¡Puedes adquirir la base Our Sour en la tienda!",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
