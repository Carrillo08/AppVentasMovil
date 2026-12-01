package ventas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import datos.CarritoItem
import datos.Producto
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenCompra(
    productos: List<Producto>,
    items: List<CarritoItem>,                     // lo que se va a comprar
    onComprar: suspend (String) -> String?,       // recibe el modo de pago, devuelve null o un error
    onTerminar: () -> Unit,                       // volver al catalogo despues de comprar
    onVolver: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val metodos = listOf("Efectivo", "Tarjeta", "Transferencia")

    var metodoPago by remember { mutableStateOf(metodos[0]) }
    var procesando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }
    var compraExitosa by remember { mutableStateOf(false) }
    var totalPagado by remember { mutableDoubleStateOf(0.0) }
    var metodoUsado by remember { mutableStateOf("") }

    val lineas = items.mapNotNull { item ->
        productos.find { it.codigo == item.codigo }?.let { producto -> item to producto }
    }
    val total = lineas.sumOf { it.second.precio * it.first.cantidad }

    val hayProblema = lineas.any { it.first.cantidad > it.second.existencia } ||
            lineas.size < items.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Confirmar compra", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                },
                navigationIcon = {
                    if (!compraExitosa) {
                        IconButton(onClick = onVolver) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            if (!compraExitosa && lineas.isNotEmpty()) {
                Surface(tonalElevation = 3.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$${"%.2f".format(total)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (hayProblema) {
                            Text(
                                text = "Hay productos sin existencia suficiente. Regresa al carrito y ajusta las cantidades.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (mensajeError.isNotEmpty()) {
                            Text(
                                text = mensajeError,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = {
                                procesando = true
                                mensajeError = ""
                                val totalCompra = total      // lo guardamos antes de que cambie
                                val metodo = metodoPago
                                scope.launch {
                                    val error = onComprar(metodo)
                                    procesando = false
                                    if (error == null) {
                                        totalPagado = totalCompra
                                        metodoUsado = metodo
                                        compraExitosa = true
                                    } else {
                                        mensajeError = error
                                    }
                                }
                            },
                            enabled = !hayProblema && !procesando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(if (procesando) "Procesando..." else "Comprar")
                        }
                    }
                }
            }
        }
    ) { paddingValores ->

        when {
            //---------- COMPRA REALIZADA ----------
            compraExitosa -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValores)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "¡Compra realizada!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Total pagado: $${"%.2f".format(totalPagado)}")
                    Text("Modo de pago: $metodoUsado")
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = onTerminar) {
                        Text("Volver al catálogo")
                    }
                }
            }

            //---------- NO HAY NADA QUE COMPRAR ----------
            lineas.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValores),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay productos para comprar")
                }
            }

            //---------- RESUMEN + MODO DE PAGO ----------
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValores),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Detalles de la compra",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    items(lineas, key = { it.first.codigo }) { (item, producto) ->
                        val excede = item.cantidad > producto.existencia
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = producto.nombre,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${item.cantidad} x $${"%.2f".format(producto.precio)}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (excede) {
                                        Text(
                                            text = "Solo hay ${producto.existencia} disponibles",
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                Text(
                                    text = "$${"%.2f".format(producto.precio * item.cantidad)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Modo de pago",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            metodos.forEach { metodo ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = metodoPago == metodo,
                                            onClick = { metodoPago = metodo },
                                            role = Role.RadioButton
                                        )
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = metodoPago == metodo, onClick = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(metodo)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}