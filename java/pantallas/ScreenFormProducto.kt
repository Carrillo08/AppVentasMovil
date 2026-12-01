package pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner // ESCANER
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton // ESCANER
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
import androidx.compose.ui.platform.LocalContext // ESCANER
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import datos.Producto
import scanner.escanearCodigo // ESCANER


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenFormProducto(
    esEdicion: Boolean,
    producto: Producto?,                 // null cuando es un registro nuevo
    listaProductos: List<Producto>,      // para revisar que el codigo no se repita
    onGuardar: (Producto) -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current // ESCANER

    //Si es edicion, los campos arrancan con los datos del producto
    var codigo by remember(producto?.codigo) { mutableStateOf(producto?.codigo ?: "") }
    var nombre by remember(producto?.codigo) { mutableStateOf(producto?.nombre ?: "") }
    var descripcion by remember(producto?.codigo) { mutableStateOf(producto?.descripcion ?: "") }
    var precio by remember(producto?.codigo) { mutableStateOf(producto?.precio?.toString() ?: "") }
    var existencia by remember(producto?.codigo) { mutableStateOf(producto?.existencia?.toString() ?: "") }
    var mensajeError by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (esEdicion) "Editar producto" else "Nuevo producto",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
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

        //Editando un producto que ya no existe
        if (esEdicion && producto == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                contentAlignment = Alignment.Center
            ) {
                Text("No se encontró el producto")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValores)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                    enabled = !esEdicion,      // en edicion el codigo no se cambia
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                if (!esEdicion) {
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledIconButton( // ESCANER
                        onClick = {
                            escanearCodigo(
                                context = context,
                                onResultado = { texto ->
                                    if (Regex("^[A-Za-z0-9]{10,}$").matches(texto)) {
                                        codigo = texto
                                        mensajeError = ""
                                    } else {
                                        mensajeError = "El código escaneado debe tener 10 caracteres alfanuméricos"
                                    }
                                },
                                onError = { mensajeError = it }
                            )
                        },
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear código")
                    }
                }
            }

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
                Text(text = mensajeError, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val precioNum = precio.toDoubleOrNull()
                    val existenciaNum = existencia.toIntOrNull()

                    //Validamos campo por campo
                    mensajeError = when {
                        !esEdicion && !Regex("^[A-Za-z0-9]{10,}$").matches(codigo) ->
                            "El código debe tener exactamente 10 caracteres alfanuméricos"
                        !esEdicion && listaProductos.any { it.codigo.equals(codigo, ignoreCase = true) } ->
                            "Ya existe un producto con ese código"
                        nombre.isBlank() ->
                            "Escribe el nombre del producto"
                        precioNum == null || precioNum <= 0 ->
                            "El precio debe ser un número mayor a 0"
                        existenciaNum == null ->
                            "Escribe la existencia"
                        else -> {
                            onGuardar(
                                Producto(
                                    codigo = codigo,
                                    nombre = nombre.trim(),
                                    descripcion = descripcion.trim(),
                                    precio = precioNum,
                                    existencia = existenciaNum
                                )
                            )
                            ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (esEdicion) "Guardar cambios" else "Registrar producto")
            }
        }
    }
}