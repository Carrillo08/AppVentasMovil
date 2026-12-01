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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import datos.CarritoItem
import datos.Producto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenCarrito(
    productos: List<Producto>,
    carrito: SnapshotStateList<CarritoItem>,
    onIrAPagar: () -> Unit,
    onVolver: () -> Unit
) {
    //Unimos cada item del carrito con su producto (si el admin lo borró, no se muestra)
    val lineas = carrito.mapNotNull { item ->
        productos.find { it.codigo == item.codigo }?.let { producto -> item to producto }
    }
    val total = lineas.sumOf { it.second.precio * it.first.cantidad }
    //Si alguna cantidad ya supera la existencia, no se deja pagar
    val hayProblema = lineas.any { it.first.cantidad > it.second.existencia }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Mi carrito", fontWeight = FontWeight.Bold, fontSize = 22.sp)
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
        },
        //Barra inferior con el total y el boton para ir a pagar
        bottomBar = {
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
                            text = "Ajusta las cantidades marcadas en rojo antes de pagar",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Button(
                        onClick = onIrAPagar,
                        enabled = lineas.isNotEmpty() && !hayProblema,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Ir a pagar")
                    }
                }
            }
        }
    ) { paddingValores ->

        if (lineas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tu carrito está vacío",
                    color = Color.Gray,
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
                items(lineas, key = { it.first.codigo }) { (item, producto) ->
                    TarjetaCarrito(
                        producto = producto,
                        cantidad = item.cantidad,
                        onMenos = {
                            val i = carrito.indexOfFirst { it.codigo == item.codigo }
                            if (i >= 0 && item.cantidad > 1) {
                                carrito[i] = item.copy(cantidad = item.cantidad - 1)
                            }
                        },
                        onMas = {
                            val i = carrito.indexOfFirst { it.codigo == item.codigo }
                            if (i >= 0 && item.cantidad < producto.existencia) {
                                carrito[i] = item.copy(cantidad = item.cantidad + 1)
                            }
                        },
                        onQuitar = { carrito.removeAll { it.codigo == item.codigo } }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaCarrito(
    producto: Producto,
    cantidad: Int,
    onMenos: () -> Unit,
    onMas: () -> Unit,
    onQuitar: () -> Unit
) {
    val excede = cantidad > producto.existencia

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        text = "$${"%.2f".format(producto.precio)} c/u",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                IconButton(onClick = onQuitar) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Quitar del carrito",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = onMenos, enabled = cantidad > 1) {
                        Text("−", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = cantidad.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (excede) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    FilledTonalIconButton(
                        onClick = onMas,
                        enabled = cantidad < producto.existencia
                    ) {
                        Text("+", fontSize = 20.sp)
                    }
                }
                Text(
                    text = "$${"%.2f".format(producto.precio * cantidad)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            //Aviso si la existencia bajó y ya no alcanza
            if (excede) {
                Text(
                    text = if (producto.existencia > 0) "Solo hay ${producto.existencia} disponibles"
                    else "Producto agotado",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}