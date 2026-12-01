
package ventas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun ScreenRealizarVenta(
    productos: List<Producto>,
    usuario: String,
    onRealizarVenta: suspend (List<CarritoItem>, String) -> String?,
    onTerminar: () -> Unit,
    onVolver: () -> Unit
) {

    val scope = rememberCoroutineScope()

    // Cantidad seleccionada de cada producto
    val cantidades = remember {
        mutableStateMapOf<String, Int>()
    }

    val metodos = listOf(
        "Efectivo",
        "Tarjeta",
        "Transferencia"
    )

    var metodoPago by remember {
        mutableStateOf(metodos[0])
    }

    var procesando by remember {
        mutableStateOf(false)
    }

    var mensajeError by remember {
        mutableStateOf("")
    }

    var ventaExitosa by remember {
        mutableStateOf(false)
    }

    var totalPagado by remember {
        mutableStateOf(0.0)
    }

    var metodoUsado by remember {
        mutableStateOf("")
    }

    // Productos seleccionados para la venta
    val itemsVenta = productos.mapNotNull { producto ->
        val cantidad = cantidades[producto.codigo] ?: 0

        if (cantidad > 0) {
            CarritoItem(
                codigo = producto.codigo,
                cantidad = cantidad
            )
        } else {
            null
        }
    }

    // Calcular total de la venta
    val total = productos.sumOf { producto ->
        producto.precio * (cantidades[producto.codigo] ?: 0)
    }

    // Validar existencias
    val hayProblema = productos.any { producto ->
        (cantidades[producto.codigo] ?: 0) > producto.existencia
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Realizar venta",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                navigationIcon = {
                    if (!ventaExitosa) {
                        IconButton(onClick = onVolver) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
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
            if (!ventaExitosa && itemsVenta.isNotEmpty()) {
                Surface(
                    tonalElevation = 4.dp
                ) {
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
                            Text(
                                "Total de la venta",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "$${"%.2f".format(total)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (hayProblema) {
                            Text(
                                "Hay productos con existencia insuficiente.",
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (mensajeError.isNotEmpty()) {
                            Text(
                                mensajeError,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                procesando = true
                                mensajeError = ""

                                val totalVenta = total
                                val metodo = metodoPago
                                val productosVenta = itemsVenta

                                scope.launch {
                                    val error = onRealizarVenta(
                                        productosVenta,
                                        metodo
                                    )

                                    procesando = false

                                    if (error == null) {
                                        totalPagado = totalVenta
                                        metodoUsado = metodo
                                        ventaExitosa = true
                                    } else {
                                        mensajeError = error
                                    }
                                }
                            },
                            enabled = !hayProblema &&
                                    !procesando &&
                                    itemsVenta.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                if (procesando) "Procesando venta..."
                                else "Registrar venta"
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValores ->

        when {

            // VENTA EXITOSA
            ventaExitosa -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValores)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(85.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "¡Venta realizada!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Atendió: $usuario")

                    Text(
                        "Total recibido: $${"%.2f".format(totalPagado)}"
                    )

                    Text("Método de pago: $metodoUsado")

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = onTerminar,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Finalizar")
                    }
                }
            }

            // NO HAY PRODUCTOS
            productos.isEmpty() -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValores),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay productos registrados")
                }
            }

            // LISTA DE PRODUCTOS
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
                            "Selecciona los productos",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Selecciona las cantidades que desea comprar el cliente.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    items(
                        productos,
                        key = { it.codigo }
                    ) { producto ->

                        val cantidad = cantidades[producto.codigo] ?: 0

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 3.dp
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    producto.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    "Código: ${producto.codigo}"
                                )

                                Text(
                                    "Precio: $${"%.2f".format(producto.precio)}",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    "Existencias: ${producto.existencia}"
                                )

                                HorizontalDivider()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Text(
                                        "Cantidad",
                                        fontWeight = FontWeight.Medium
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        IconButton(
                                            onClick = {
                                                if (cantidad > 0) {
                                                    cantidades[producto.codigo] =
                                                        cantidad - 1
                                                }
                                            },
                                            enabled = cantidad > 0
                                        ) {
                                            Icon(
                                                Icons.Default.Remove,
                                                contentDescription = "Disminuir"
                                            )
                                        }

                                        Text(
                                            cantidad.toString(),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        IconButton(
                                            onClick = {
                                                if (cantidad < producto.existencia) {
                                                    cantidades[producto.codigo] =
                                                        cantidad + 1
                                                }
                                            },
                                            enabled = cantidad < producto.existencia
                                        ) {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = "Aumentar"
                                            )
                                        }
                                    }
                                }

                                if (cantidad > 0) {
                                    Text(
                                        "Subtotal: $${"%.2f".format(producto.precio * cantidad)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // METODO DE PAGO
                    item {

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Método de pago",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        metodos.forEach { metodo ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = metodoPago == metodo,
                                        onClick = {
                                            metodoPago = metodo
                                        },
                                        role = Role.RadioButton
                                    )
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                RadioButton(
                                    selected = metodoPago == metodo,
                                    onClick = null
                                )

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
