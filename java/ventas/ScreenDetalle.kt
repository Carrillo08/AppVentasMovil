package ventas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import datos.CarritoItem
import datos.Producto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenDetalle(
    producto: Producto?,
    carrito: SnapshotStateList<CarritoItem>,
    favoritos: SnapshotStateList<String>,
    onComprar: (Int) -> Unit,
    onVolver: () -> Unit
) {
    var cantidad by remember { mutableStateOf(1) }
    var mensaje by remember { mutableStateOf("") }
    var mensajeEsError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Detalle del producto", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                //Boton de favoritos (solo si el producto existe)
                actions = {
                    if (producto != null) {
                        val esFavorito = favoritos.contains(producto.codigo)
                        IconButton(onClick = {
                            if (esFavorito) favoritos.remove(producto.codigo)
                            else favoritos.add(producto.codigo)
                        }) {
                            Icon(
                                imageVector = if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (esFavorito) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValores ->

        //Si el producto ya no existe (por ejemplo, el admin lo borró)
        if (producto == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(paddingValores),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Este producto ya no está disponible")
            }
            return@Scaffold
        }

        //Cuantas piezas de este producto ya hay en el carrito
        val enCarrito = carrito.find { it.codigo == producto.codigo }?.cantidad ?: 0
        val agotado = producto.existencia <= 0

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValores)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //---------- DATOS DEL PRODUCTO ----------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = producto.nombre,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Código: ${producto.codigo}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (producto.descripcion.isNotEmpty()) {
                        Text(text = producto.descripcion, style = MaterialTheme.typography.bodyLarge)
                    }
                    Text(
                        text = "$${"%.2f".format(producto.precio)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (agotado) "Agotado" else "Disponibles: ${producto.existencia}",
                        color = if (agotado) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface
                    )
                    if (enCarrito > 0) {
                        Text("Ya tienes $enCarrito en el carrito", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            //---------- SELECTOR DE CANTIDAD ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { if (cantidad > 1) cantidad-- },
                    enabled = !agotado && cantidad > 1
                ) {
                    Text("−", fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(24.dp))
                Text(
                    text = if (agotado) "0" else cantidad.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(24.dp))
                FilledTonalIconButton(
                    onClick = { if (cantidad < producto.existencia) cantidad++ },
                    enabled = !agotado && cantidad < producto.existencia
                ) {
                    Text("+", fontSize = 22.sp)
                }
            }

            //---------- MENSAJE (error o confirmacion) ----------
            if (mensaje.isNotEmpty()) {
                Text(
                    text = mensaje,
                    color = if (mensajeEsError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }

            //---------- BOTONES ----------
            Button(
                onClick = {
                    //Validamos disponibilidad ANTES de comprar
                    if (cantidad > producto.existencia) {
                        mensaje = "Solo hay ${producto.existencia} disponibles"
                        mensajeEsError = true
                    } else {
                        mensaje = ""
                        onComprar(cantidad)
                    }
                },
                enabled = !agotado,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Comprar ahora")
            }

            OutlinedButton(
                onClick = {
                    //Validamos que lo del carrito + lo nuevo no pase de la existencia
                    if (enCarrito + cantidad > producto.existencia) {
                        val disponibles = producto.existencia - enCarrito
                        mensaje = "Solo puedes agregar $disponibles más (ya tienes $enCarrito en el carrito)"
                        mensajeEsError = true
                    } else {
                        val indice = carrito.indexOfFirst { it.codigo == producto.codigo }
                        if (indice >= 0) {
                            carrito[indice] = carrito[indice].copy(cantidad = enCarrito + cantidad)
                        } else {
                            carrito.add(CarritoItem(producto.codigo, cantidad))
                        }
                        mensaje = "Agregado al carrito"
                        mensajeEsError = false
                        cantidad = 1
                    }
                },
                enabled = !agotado,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Agregar al carrito")
            }
        }
    }
}