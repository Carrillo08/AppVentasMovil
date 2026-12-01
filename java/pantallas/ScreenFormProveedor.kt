package pantallas

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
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
import datos.Proveedor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenFormProveedor(
    esEdicion: Boolean,
    proveedor: Proveedor?,                 // null cuando es un registro nuevo
    onGuardar: (Proveedor) -> Unit,
    onVolver: () -> Unit
) {
    //Si es edicion, los campos arrancan con los datos del proveedor
    var nombre by remember(proveedor?.id) { mutableStateOf(proveedor?.nombre ?: "") }
    var direccion by remember(proveedor?.id) { mutableStateOf(proveedor?.direccion ?: "") }
    var correo by remember(proveedor?.id) { mutableStateOf(proveedor?.correo ?: "") }
    var telefono by remember(proveedor?.id) { mutableStateOf(proveedor?.telefono ?: "") }
    var mensajeError by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (esEdicion) "Editar proveedor" else "Nuevo proveedor",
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

        //Editando un proveedor que ya no existe
        if (esEdicion && proveedor == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                contentAlignment = Alignment.Center
            ) {
                Text("No se encontró el proveedor")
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
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del proveedor") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = direccion,
                onValueChange = { direccion = it },
                label = { Text("Dirección") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = telefono,
                //Solo digitos, maximo 10
                onValueChange = { nuevo ->
                    if (nuevo.length <= 10 && nuevo.all { it.isDigit() }) {
                        telefono = nuevo
                    }
                },
                label = { Text("Teléfono (10 dígitos)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            //Mensaje de error (solo se ve si hay algo que mostrar)
            if (mensajeError.isNotEmpty()) {
                Text(text = mensajeError, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    //Validamos campo por campo
                    mensajeError = when {
                        nombre.isBlank() ->
                            "Escribe el nombre del proveedor"
                        direccion.isBlank() ->
                            "Escribe la dirección"
                        !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() ->
                            "Escribe un correo válido"
                        telefono.length != 10 ->
                            "El teléfono debe tener 10 dígitos"
                        else -> {
                            onGuardar(
                                Proveedor(
                                    id = proveedor?.id ?: 0,   // 0 = nuevo, Room genera el id
                                    nombre = nombre.trim(),
                                    direccion = direccion.trim(),
                                    correo = correo.trim(),
                                    telefono = telefono
                                )
                            )
                            ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (esEdicion) "Guardar cambios" else "Registrar proveedor")
            }
        }
    }
}