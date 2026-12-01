package pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import idioma.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import datos.Producto
import datos.Proveedor
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenFormCompraProveedor(
    proveedores: List<Proveedor>,
    productos: List<Producto>,
    // recibe proveedor, codigo, cantidad y costo; devuelve null si salio bien o un error
    onGuardar: suspend (String, String, Int, Double) -> String?,
    onVolver: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var proveedorSel by remember { mutableStateOf<Proveedor?>(null) }
    var productoSel by remember { mutableStateOf<Producto?>(null) }
    var cantidad by remember { mutableStateOf("") }
    var costo by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    var verProveedores by remember { mutableStateOf(false) }
    var verProductos by remember { mutableStateOf(false) }

    //Total en vivo (solo si cantidad y costo son validos)
    val totalPrevio = (cantidad.toIntOrNull() ?: 0) * (costo.toDoubleOrNull() ?: 0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Registrar compra", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValores ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValores)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (proveedores.isEmpty()) {
                Text(
                    text = "Primero registra un proveedor.",
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (productos.isEmpty()) {
                Text(
                    text = "Primero registra un producto.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedButton(
                onClick = { verProveedores = true },
                enabled = proveedores.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(proveedorSel?.nombre ?: "Elegir proveedor")
            }

            OutlinedButton(
                onClick = { verProductos = true },
                enabled = productos.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(productoSel?.let { "${it.nombre} (existencia: ${it.existencia})" } ?: "Elegir producto")
            }

            OutlinedTextField(
                value = cantidad,
                onValueChange = { if (it.all { c -> c.isDigit() }) cantidad = it },
                label = { Text("Cantidad comprada") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = costo,
                onValueChange = { costo = it },
                label = { Text("Costo por pieza") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Total: $${"%.2f".format(totalPrevio)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (mensajeError.isNotEmpty()) {
                Text(text = mensajeError, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val cant = cantidad.toIntOrNull()
                    val costoNum = costo.toDoubleOrNull()
                    val prov = proveedorSel
                    val prod = productoSel

                    mensajeError = when {
                        prov == null -> "Elige un proveedor"
                        prod == null -> "Elige un producto"
                        cant == null || cant <= 0 -> "La cantidad debe ser mayor a 0"
                        costoNum == null || costoNum <= 0 -> "El costo debe ser mayor a 0"
                        else -> {
                            guardando = true
                            scope.launch {
                                val error = onGuardar(prov.nombre, prod.codigo, cant, costoNum)
                                guardando = false
                                if (error == null) onVolver() else mensajeError = error
                            }
                            ""
                        }
                    }
                },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (guardando) "Guardando..." else "Registrar compra")
            }
        }
    }

    //---------- VENTANAS DE SELECCION ----------
    if (verProveedores) {
        DialogoSeleccion(
            titulo = "Elegir proveedor",
            opciones = proveedores,
            etiqueta = { it.nombre },
            onElegir = { proveedorSel = it; verProveedores = false },
            onCerrar = { verProveedores = false }
        )
    }
    if (verProductos) {
        DialogoSeleccion(
            titulo = "Elegir producto",
            opciones = productos,
            etiqueta = { "${it.nombre} (${it.codigo})" },
            onElegir = { productoSel = it; verProductos = false },
            onCerrar = { verProductos = false }
        )
    }
}

@Composable
private fun <T> DialogoSeleccion(
    titulo: String,
    opciones: List<T>,
    etiqueta: (T) -> String,
    onElegir: (T) -> Unit,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(titulo) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                items(opciones) { opcion ->
                    Text(
                        text = etiqueta(opcion),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onElegir(opcion) }
                            .padding(vertical = 12.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar") }
        }
    )
}