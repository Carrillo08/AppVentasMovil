package pantallas

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appmensajewhats.R
import datos.Usuario
import idioma.Text
import kotlin.random.Random
import adaptable.ImagenTema
import androidx.compose.foundation.layout.size


// Genera un código de recuperación de exactamente 6 dígitos
fun generaCodigo(): String = Random.nextInt(100000, 1000000).toString()

// Abre WhatsApp con el mensaje ya escrito (la persona solo presiona "Enviar")
fun abrirWhatsApp(context: Context, numero: String, codigo: String) {
    val mensaje = "Tu código de recuperación es: $codigo"
    val url = "https://wa.me/$numero?text=${Uri.encode(mensaje)}"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        setPackage("com.whatsapp") // intenta abrir la app directamente
    }
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        // Si no hay WhatsApp instalado, lo abre en el navegador
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e2: Exception) {
            Toast.makeText(context, "No se pudo abrir WhatsApp ni el navegador", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun ScreenLogin(
    usuariosRegistrados: List<Usuario>,
    onIraRegistro: () -> Unit,
    onLoginExitoso: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var pwd by remember { mutableStateOf("") }
    var mostrarPwd by remember { mutableStateOf(false) }
    var errorLogin by remember { mutableStateOf(false) }

    // Aquí se guarda el código generado, por si después quieres verificarlo
    var codigoGenerado by remember { mutableStateOf<String?>(null) }

    // Colores del tema: cambian solos entre modo claro y oscuro
    val colores = MaterialTheme.colorScheme

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colores.onBackground,
        unfocusedTextColor = colores.onBackground,
        focusedBorderColor = colores.primary,
        unfocusedBorderColor = colores.outline,
        focusedLabelColor = colores.primary,
        unfocusedLabelColor = colores.onSurfaceVariant,
        cursorColor = colores.primary,
        focusedPlaceholderColor = colores.onSurfaceVariant,
        unfocusedPlaceholderColor = colores.onSurfaceVariant
    )

    // Box centra el contenido y el Column se desplaza si no cabe (telefono horizontal)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colores.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Imagen en la parte superior
            ImagenTema(
                claro = R.drawable.logo,
                oscuro = R.drawable.logo2,
                descripcion = "Logo",
            )
            Spacer(modifier = Modifier.height(16.dp))
            //Ponemos el titulo de la pantalla
            Text(
                text = "BIENVENIDO!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = colores.primary
            )
            Spacer(modifier = Modifier.height(10.dp))

            //Indicaciones
            Text(
                text = "Ingresa tus credenciales",
                color = colores.onSurfaceVariant,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(20.dp))

            //Caja de texto para ingresar el usuario
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Usuario") },
                placeholder = { Text("Usuario@gmail.com") },
                singleLine = true,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = pwd,
                onValueChange = { pwd = it },
                label = { Text("Password") },
                singleLine = true,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (mostrarPwd) VisualTransformation.None else PasswordVisualTransformation(),
                //Agrega el botón del ojo al final del campo
                trailingIcon = {
                    IconButton(onClick = { mostrarPwd = !mostrarPwd }) {
                        Icon(
                            imageVector = if (mostrarPwd) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Mostrar/Ocultar Contraseña",
                            tint = colores.onSurfaceVariant
                        )
                    }
                }
            )

            //Agregamos un texto pero solo si el Login es incorrecto
            if (errorLogin) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Usuario o contraseña incorrectos",
                    color = colores.error
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            //Vamos a obtener el contexto
            val context = LocalContext.current
            Button(
                onClick = {
                    val usuarioValido = usuariosRegistrados.find {
                        it.nombre.equals(email.trim(), ignoreCase = true) && it.contrasena == pwd
                    }
                    if (usuarioValido != null) {
                        onLoginExitoso(usuarioValido.nombre)   // el nombre tal como está guardado
                        Toast.makeText(context, "Bienvenido ", Toast.LENGTH_SHORT).show()
                    } else {
                        errorLogin = true
                        Toast.makeText(context, "Credenciales Incorrectas ", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colores.primary,
                    contentColor = colores.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(text = "Ingresar", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            //Texto para recuperar la contraseña: genera el código y abre WhatsApp
            TextButton(onClick = {
                val codigo = generaCodigo()
                codigoGenerado = codigo
                // Número con lada del país, sin "+" ni espacios (México: 52 + 10 dígitos)
                abrirWhatsApp(context, "527861006376", codigo)
            }) {
                Text("Olvidé mi contraseña", color = colores.onSurfaceVariant, fontSize = 13.sp)
            }

            //Boton para registrarse
            TextButton(onClick = onIraRegistro) {
                Text("Si no tienes cuenta, Registrate aquí", color = colores.primary)
            }
        }
    }
}