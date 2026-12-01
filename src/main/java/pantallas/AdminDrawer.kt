package pantallas

import adaptable.esMenuFijo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import idioma.DialogoIdioma
import idioma.Text
import kotlinx.coroutines.launch

data class OpcionMenu(
    val titulo: String,
    val ruta: String,
    val icono: ImageVector
)

// Opciones del administrador
val opcionesAdmin = listOf(
    OpcionMenu("Inicio", "Inicio", Icons.Default.Home),
    OpcionMenu("Agregar producto", "NuevoProducto", Icons.Default.Add),
    OpcionMenu("Realizar venta", "VentaAdmin", Icons.Default.ShoppingCart),
    OpcionMenu("Inventario", "Inventario", Icons.Default.Inventory2),
    OpcionMenu("Compras", "ComprasProveedor", Icons.Default.LocalShipping),
    OpcionMenu("Reportes", "Reportes", Icons.Default.Assessment),
    OpcionMenu("Usuarios", "Usuarios", Icons.Default.Person),
    OpcionMenu("Proveedores", "Proveedores", Icons.Default.Groups)
)

// Opciones del trabajador: sin usuarios, proveedores, compras ni reportes
val opcionesTrabajador = listOf(
    OpcionMenu("Inicio", "Inicio", Icons.Default.Home),
    OpcionMenu("Agregar producto", "NuevoProducto", Icons.Default.Add),
    OpcionMenu("Realizar venta", "VentaAdmin", Icons.Default.ShoppingCart),
    OpcionMenu("Inventario", "InventarioTrabajador", Icons.Default.Inventory2)
)

@Composable
fun AdminDrawer(
    nombre: String,
    rutaActual: String,
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    correo: String = "usuario@gmail.com",
    content: @Composable (abrirMenu: () -> Unit) -> Unit
) {
    MenuLateral(
        nombre = nombre,
        correo = correo,
        opciones = opcionesAdmin,
        rutaActual = rutaActual,
        onNavegar = onNavegar,
        onCerrarSesion = onCerrarSesion,
        barra = opcionesBarraAdmin,      // el admin tiene la barra flotante
        content = content
    )
}

@Composable
fun TrabajadorDrawer(
    nombre: String,
    rutaActual: String,
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    correo: String = "usuario@gmail.com",
    content: @Composable (abrirMenu: () -> Unit) -> Unit
) {
    MenuLateral(
        nombre = nombre,
        correo = correo,
        opciones = opcionesTrabajador,
        rutaActual = rutaActual,
        onNavegar = onNavegar,
        onCerrarSesion = onCerrarSesion,
        barra = opcionesBarraTrabajador,                    // el trabajador no la tiene
        content = content
    )
}

// Candado: solo deja ver el contenido si el rol es Admin; si no, regresa a la pantalla anterior
@Composable
fun SoloAdmin(
    rol: String,
    onSinPermiso: () -> Unit,
    content: @Composable () -> Unit
) {
    if (rol == "Admin") {
        content()
    } else {
        LaunchedEffect(Unit) { onSinPermiso() }
    }
}

@Composable
fun MenuLateral(
    nombre: String,
    correo: String,
    opciones: List<OpcionMenu>,
    rutaActual: String,
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    barra: List<OpcionBarra>? = null,
    content: @Composable (abrirMenu: () -> Unit) -> Unit
) {
    val menuFijo = esMenuFijo()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var mostrarIdioma by remember { mutableStateOf(false) }
    var menuVisible by remember { mutableStateOf(true) }   // en modo fijo se puede ocultar

    // Contenido del menu, igual para los dos modos. "cerrar" cierra el menu (solo en modo deslizable)
    val contenidoMenu: @Composable (() -> Unit) -> Unit = { cerrar ->
        //Se desplaza si no cabe (por ejemplo, un telefono en horizontal)
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            //---------- ENCABEZADO: avatar, usuario y correo ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Usuario: $nombre",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(text = correo, style = MaterialTheme.typography.bodyMedium)
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(8.dp))

            //---------- OPCIONES ----------
            opciones.forEach { opcion ->
                NavigationDrawerItem(
                    label = { Text(opcion.titulo) },
                    icon = { Icon(opcion.icono, contentDescription = null) },
                    selected = rutaActual == opcion.ruta,
                    onClick = {
                        cerrar()
                        onNavegar(opcion.ruta)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }

            //---------- IDIOMA ----------
            NavigationDrawerItem(
                label = { Text("Idioma") },
                icon = { Icon(Icons.Default.Language, contentDescription = null) },
                selected = false,
                onClick = { mostrarIdioma = true },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            //---------- CERRAR SESION ----------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        cerrar()
                        onCerrarSesion()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Cerrar sesión")
                }
            }
        }
    }

    if (menuFijo) {
        //Tablet en horizontal: menu fijo a la izquierda; la hamburguesa lo oculta o lo muestra
        PermanentNavigationDrawer(
            drawerContent = {
                if (menuVisible) {
                    PermanentDrawerSheet {
                        contenidoMenu { }
                    }
                }
            }
        ) {
            ConBarraFlotante(barra, rutaActual, onNavegar) {
                content { menuVisible = !menuVisible }
            }
        }
    } else {
        //Telefono o tablet vertical: menu que se desliza
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    contenidoMenu { scope.launch { drawerState.close() } }
                }
            }
        ) {
            ConBarraFlotante(barra, rutaActual, onNavegar) {
                content { scope.launch { drawerState.open() } }
            }
        }
    }

    if (mostrarIdioma) {
        DialogoIdioma(onCerrar = { mostrarIdioma = false })
    }
}