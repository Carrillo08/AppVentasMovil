package pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import idioma.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import datos.Reporte
import datos.formatoFecha
import datos.tiposReporte
import androidx.compose.material3.Text

private fun etiquetaTipo(tipo: String): String = when (tipo) {
    "Ventas" -> "Reporte de ventas"
    "Compras" -> "Reporte de compras a proveedores"
    else -> "Inventario completo"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenReportes(
    reportes: List<Reporte>,
    onGenerar: (String) -> Unit,       // recibe el tipo: Ventas, Compras o Inventario
    onAbrir: (Int) -> Unit,
    onEliminar: (Reporte) -> Unit,
    onMenuClick: () -> Unit
) {
    var mostrarGenerar by remember { mutableStateOf(false) }
    var tipoElegido by remember { mutableStateOf(tiposReporte.first()) }
    var reporteAEliminar by remember { mutableStateOf<Reporte?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Reportes (${reportes.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarGenerar = true }) {
                Icon(Icons.Default.Add, contentDescription = "Generar reporte")
            }
        }
    ) { paddingValores ->
        if (reportes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay reportes. Toca + para generar uno.",
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reportes, key = { it.id }) { reporte ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAbrir(reporte.id) },
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = etiquetaTipo(reporte.tipo),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatoFecha(reporte.fecha),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { reporteAEliminar = reporte }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Borrar reporte",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    //---------- VENTANA PARA GENERAR ----------
    if (mostrarGenerar) {
        AlertDialog(
            onDismissRequest = { mostrarGenerar = false },
            title = { Text("Generar reporte") },
            text = {
                Column {
                    tiposReporte.forEach { tipo ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = tipoElegido == tipo,
                                    onClick = { tipoElegido = tipo },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = tipoElegido == tipo, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(etiquetaTipo(tipo))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onGenerar(tipoElegido)
                    mostrarGenerar = false
                }) {
                    Text("Generar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarGenerar = false }) { Text("Cancelar") }
            }
        )
    }

    //---------- CONFIRMACION PARA BORRAR ----------
    reporteAEliminar?.let { reporte ->
        AlertDialog(
            onDismissRequest = { reporteAEliminar = null },
            title = { Text("Borrar reporte") },
            text = { Text("¿Seguro que quieres borrar \"${reporte.titulo}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    onEliminar(reporte)
                    reporteAEliminar = null
                }) {
                    Text("Borrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { reporteAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}