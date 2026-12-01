package pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import datos.Usuario
import datos.rolesDisponibles
import androidx.compose.material3.Text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenFormUsuario(
    esEdicion: Boolean,
    usuario: Usuario?,                 // null cuando es un usuario nuevo
    usuarios: List<Usuario>,           // para revisar que el nombre no se repita
    esUsuarioActual: Boolean,          // true si estas editando tu propia cuenta
    onGuardar: (Usuario) -> Unit,
    onVolver: () -> Unit
) {
    var nombre by remember(usuario?.nombre) { mutableStateOf(usuario?.nombre ?: "") }
    var contrasena by remember(usuario?.nombre) { mutableStateOf(usuario?.contrasena ?: "") }
    var rol by remember(usuario?.nombre) { mutableStateOf(usuario?.rol ?: rolesDisponibles.first()) }
    var mostrarPwd by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (esEdicion) "Editar usuario" else "Nuevo usuario",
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

        //Editando un usuario que ya no existe
        if (esEdicion && usuario == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                contentAlignment = Alignment.Center
            ) {
                Text("No se encontró el usuario")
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
                label = { Text("Nombre de usuario") },
                singleLine = true,
                enabled = !esUsuarioActual,     // tu propio nombre no se cambia
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                label = { Text("Contraseña") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (mostrarPwd) VisualTransformation.None
                else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { mostrarPwd = !mostrarPwd }) {
                        Icon(
                            imageVector = if (mostrarPwd) Icons.Default.Visibility
                            else Icons.Default.VisibilityOff,
                            contentDescription = "Mostrar u ocultar contraseña"
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            //---------- ROL ----------
            Text(
                text = "Rol",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
            rolesDisponibles.forEach { opcion ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = rol == opcion,
                            enabled = !esUsuarioActual,
                            onClick = { rol = opcion },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = rol == opcion,
                        onClick = null,
                        enabled = !esUsuarioActual
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(opcion)
                }
            }
            if (esUsuarioActual) {
                Text(
                    text = "Tu propio nombre y rol no se pueden cambiar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            //Mensaje de error (solo se ve si hay algo que mostrar)
            if (mensajeError.isNotEmpty()) {
                Text(text = mensajeError, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    //El nombre solo se revisa si cambio respecto al original
                    val nombreCambio = !nombre.trim().equals(usuario?.nombre, ignoreCase = true)

                    mensajeError = when {
                        nombre.isBlank() ->
                            "Escribe el nombre de usuario"
                        nombreCambio &&
                                usuarios.any { it.nombre.equals(nombre.trim(), ignoreCase = true) } ->
                            "Ya existe un usuario con ese nombre"
                        !esEdicion && contrasena.isBlank() ->
                            "Escribe la contraseña"
                        else -> {
                            onGuardar(Usuario(nombre.trim(), contrasena, rol))
                            ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (esEdicion) "Guardar cambios" else "Registrar usuario")
            }
        }
    }
}