package com.example.myapplication.view.ingredients

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.Ingrediente
import com.example.myapplication.view.components.ErrorConexion
import com.example.myapplication.view.components.OurSourTopBar
import com.example.myapplication.viewmodel.IngredienteViewModel

@Composable
fun IngredientSelectionScreen(
    ingredienteViewModel: IngredienteViewModel,
    onVolver: () -> Unit,
    onVerRecomendaciones: () -> Unit
) {
    val categoriaSeleccionada by ingredienteViewModel.categoriaSeleccionada.collectAsState()
    val despensaIds by ingredienteViewModel.despensaIds.collectAsState()

    val catalogo by ingredienteViewModel.catalogo.collectAsState()
    val error by ingredienteViewModel.error.collectAsState()

    val ingredientesFiltrados = remember(categoriaSeleccionada, catalogo) {
        if (categoriaSeleccionada == null) {
            catalogo
        } else {
            catalogo.filter { it.categoria == categoriaSeleccionada }
        }
    }

    Scaffold(
        topBar = {
            OurSourTopBar(
                titulo = "Mi Despensa / Ingredientes",
                puedeRetroceder = true,
                alRetroceder = onVolver,
                acciones = {
                    if (despensaIds.isNotEmpty()) {
                        IconButton(onClick = { ingredienteViewModel.vaciarDespensa() }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Vaciar despensa",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Seleccionados: ${despensaIds.size} de ${catalogo.size} (Almacenados en Room)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Button(
                        onClick = onVerRecomendaciones,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Calcular Recetas Posibles",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = categoriaSeleccionada == null,
                        onClick = { ingredienteViewModel.seleccionarCategoria(null) },
                        label = { Text("Todos") }
                    )
                }
                items(CategoriaIngrediente.values()) { cat ->
                    FilterChip(
                        selected = categoriaSeleccionada == cat,
                        onClick = { ingredienteViewModel.seleccionarCategoria(cat) },
                        label = { Text(cat.titulo) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                if (catalogo.isEmpty() && error != null) {
                    item { ErrorConexion(error ?: "", onReintentar = { ingredienteViewModel.cargar() }) }
                }
                items(ingredientesFiltrados, key = { it.id }) { ingrediente ->
                    val seleccionado = despensaIds.contains(ingrediente.id)
                    IngredienteItemCard(
                        ingrediente = ingrediente,
                        seleccionado = seleccionado,
                        onToggle = { ingredienteViewModel.alternarIngrediente(ingrediente) }
                    )
                }
            }
        }
    }
}

@Composable
fun IngredienteItemCard(
    ingrediente: Ingrediente,
    seleccionado: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (seleccionado) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (seleccionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ingrediente.nombre,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (ingrediente.descripcion.isNotEmpty()) {
                    Text(
                        text = ingrediente.descripcion,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = ingrediente.categoria.name.replace("_", " "),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
