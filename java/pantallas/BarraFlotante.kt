package pantallas

import adaptable.esPantallaBaja
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import idioma.Text

data class OpcionBarra(
    val titulo: String,
    val ruta: String,
    val icono: ImageVector
)

// Opciones del administrador
val opcionesBarraAdmin = listOf(
    OpcionBarra("Inventario", "Inventario", Icons.Default.Inventory2),
    OpcionBarra("Añadir producto", "NuevoProducto", Icons.Default.Add),
    OpcionBarra("Reportes", "Reportes", Icons.Default.Assessment),
    OpcionBarra("Ecoweb", "Ecoweb", Icons.Default.Eco)
)

val opcionesBarraTrabajador = listOf(
    OpcionBarra("Inventario", "Inventario", Icons.Default.Inventory2),
    OpcionBarra("Añadir producto", "NuevoProducto", Icons.Default.Add),
    OpcionBarra("Realizar venta", "RealizarVenta", Icons.Default.PointOfSale),
    OpcionBarra("Ecoweb", "Ecoweb", Icons.Default.Eco)
)

// Envuelve una pantalla con la barra flotante inferior
@Composable
fun ConBarraFlotante(
    barra: List<OpcionBarra>?,
    rutaActual: String,
    onNavegar: (String) -> Unit,
    content: @Composable () -> Unit
) {
    if (barra == null) {
        content()
    } else {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                BarraFlotante(
                    opciones = barra,
                    rutaActual = rutaActual,
                    onNavegar = onNavegar
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .consumeWindowInsets(WindowInsets.navigationBars)
            ) {
                content()
            }
        }
    }
}

@Composable
fun BarraFlotante(
    opciones: List<OpcionBarra>,
    rutaActual: String,
    onNavegar: (String) -> Unit
) {
    val baja = esPantallaBaja()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                horizontal = 16.dp,
                vertical = if (baja) 6.dp else 12.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            tonalElevation = 6.dp,
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                opciones.forEach { opcion ->
                    ItemBarra(
                        opcion = opcion,
                        seleccionado = rutaActual == opcion.ruta,
                        horizontal = baja,
                        onClick = {
                            onNavegar(opcion.ruta)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemBarra(
    opcion: OpcionBarra,
    seleccionado: Boolean,
    horizontal: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorFondo = if (seleccionado) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }

    val colorContenido = if (seleccionado) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    val base = modifier
        .clip(RoundedCornerShape(22.dp))
        .background(colorFondo)
        .clickable(
            role = Role.Tab,
            onClick = onClick
        )

    if (horizontal) {
        Row(
            modifier = base.padding(
                horizontal = 8.dp,
                vertical = 8.dp
            ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = opcion.icono,
                contentDescription = opcion.titulo,
                tint = colorContenido
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = opcion.titulo,
                fontSize = 12.sp,
                color = colorContenido,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Column(
            modifier = base.padding(
                horizontal = 4.dp,
                vertical = 8.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = opcion.icono,
                contentDescription = opcion.titulo,
                tint = colorContenido
            )

            Text(
                text = opcion.titulo,
                fontSize = 12.sp,
                color = colorContenido,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
