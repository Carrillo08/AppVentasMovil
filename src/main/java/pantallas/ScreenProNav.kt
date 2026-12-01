package pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import idioma.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import datos.Producto
import idioma.Text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenProNav(
    listaProductos: List<Producto>,
    onGuardar: (Producto) -> Unit,
    onEliminar: (Producto) -> Unit,
    onProductoClick: (String) -> Unit
) {
    //Variables mutables, una por cada campo del formulario
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var existencia by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Inventario",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValores ->
        //Usamos un solo LazyColumn para que el formulario y la lista se desplacen juntos
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValores),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //---------- FORMULARIO ----------
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = codigo,
                        //Solo permitimos letras y numeros, maximo 10 caracteres
                        onValueChange = { nuevo ->
                            if (nuevo.length <= 10 && nuevo.all { it.isLetterOrDigit() }) {
                                codigo = nuevo
                            }
                        },
                        label = { Text("Código de barras (10 caracteres)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre del producto") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = precio,
                            onValueChange = { precio = it },
                            label = { Text("Precio") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedTextField(
                            value = existencia,
                            onValueChange = { if (it.all { c -> c.isDigit() }) existencia = it },
                            label = { Text("Existencia") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    //Mensaje de error (solo se ve si hay algo que mostrar)
                    if (mensajeError.isNotEmpty()) {
                        Text(
                            text = mensajeError,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = {
                            val precioNum = precio.toDoubleOrNull()
                            val existenciaNum = existencia.toIntOrNull()

                            //Validamos campo por campo
                            mensajeError = when {
                                !Regex("^[A-Za-z0-9]{10}$").matches(codigo) ->
                                    "El código debe tener exactamente 10 caracteres alfanuméricos"
                                listaProductos.any { it.codigo.equals(codigo, ignoreCase = true) } ->
                                    "Ya existe un producto con ese código"
                                nombre.isBlank() ->
                                    "Escribe el nombre del producto"
                                precioNum == null || precioNum <= 0 ->
                                    "El precio debe ser un número mayor a 0"
                                existenciaNum == null ->
                                    "Escribe la existencia"
                                else -> {
                                    //Si todo esta bien, guardamos en la BD y limpiamos el formulario
                                    onGuardar(
                                        Producto(
                                            codigo = codigo,
                                            nombre = nombre.trim(),
                                            descripcion = descripcion.trim(),
                                            precio = precioNum,
                                            existencia = existenciaNum
                                        )
                                    )
                                    codigo = ""
                                    nombre = ""
                                    descripcion = ""
                                    precio = ""
                                    existencia = ""
                                    ""
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Registrar producto")
                    }
                }
            }

            //---------- TITULO DE LA LISTA ----------
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Productos registrados (${listaProductos.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            //---------- LISTA ----------
            if (listaProductos.isEmpty()) {
                item {
                    Text(
                        text = "No hay productos registrados",
                        color = MaterialTheme.colorScheme.outline,
                        fontSize = 16.sp
                    )
                }
            } else {
                items(listaProductos, key = { it.codigo }) { producto ->
                    TarjetaProducto(
                        producto = producto,
                        onDeleteClick = { onEliminar(producto) },
                        onClick = { onProductoClick(producto.codigo) }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaProducto(
    producto: Producto,
    onDeleteClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                    text = "Código: ${producto.codigo}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (producto.descripcion.isNotEmpty()) {
                    Text(
                        text = producto.descripcion,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = "Precio: $${"%.2f".format(producto.precio)}  |  Existencia: ${producto.existencia}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Borrar producto",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}