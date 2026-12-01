package navegacion

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import datos.CarritoItem
import datos.CompraProveedor
import datos.Producto
import datos.Proveedor
import datos.Reporte
import datos.Usuario
import ecoweb.pantallaCarrusel
import enviar_mensaje.LoginRegistro
import idioma.LocalCambiarIdioma
import idioma.LocalIdioma
import kotlinx.coroutines.launch
import network.ApiCliente
import network.CompraProveedorRequest
import network.ItemVenta
import network.LoginRequest
import network.RegistroRequest
import network.ReporteRequest
import network.Resultado
import network.UsuarioRequest
import network.VentaRequest
import network.aCompra
import network.aDto
import network.aProducto
import network.aProveedor
import network.aReporte
import network.aUsuario
import network.llamar
import pantallas.AdminDrawer
import pantallas.ConBarraFlotante
import pantallas.ScreenComprasProveedor
import pantallas.ScreenDetalleProducto
import pantallas.ScreenDetalleReporte
import pantallas.ScreenFormCompraProveedor
import pantallas.ScreenFormProducto
import pantallas.ScreenFormProveedor
import pantallas.ScreenFormUsuario
import pantallas.ScreenInicioAdmin
import pantallas.ScreenInicioTrabajador
import pantallas.ScreenInventarioConsulta
import pantallas.ScreenListaProductos
import pantallas.ScreenListaProveedores
import pantallas.ScreenLogin
import pantallas.ScreenReportes
import pantallas.ScreenUsuarios
import pantallas.SoloAdmin
import pantallas.TrabajadorDrawer
import pantallas.opcionesBarraAdmin
import pantallas.opcionesBarraTrabajador
import retrofit2.Response
import ventas.ScreenCarrito
import ventas.ScreenCatalogo
import ventas.ScreenCompra
import ventas.ScreenDetalle
import ventas.ScreenRealizarVenta

@Composable
fun configNavegacion() {
    val navControlador = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    //---------- DATOS QUE VIENEN DE LA API ----------
    var listaProductos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var listaProveedores by remember { mutableStateOf<List<Proveedor>>(emptyList()) }
    var listaUsuarios by remember { mutableStateOf<List<Usuario>>(emptyList()) }
    var listaCompras by remember { mutableStateOf<List<CompraProveedor>>(emptyList()) }
    var listaReportes by remember { mutableStateOf<List<Reporte>>(emptyList()) }

    //---------- DATOS DE LA SESION ----------
    val carrito = remember { mutableStateListOf<CarritoItem>() }
    val favoritos = remember { mutableStateListOf<String>() }
    var compraDirecta by remember { mutableStateOf<CarritoItem?>(null) }
    var usuarioActual by rememberSaveable { mutableStateOf("") }
    var rolActual by rememberSaveable { mutableStateOf("") }

    // Idioma: se guarda en el telefono para que no se pierda al cerrar la app
    val preferencias = remember { context.getSharedPreferences("config", Context.MODE_PRIVATE) }
    var idioma by remember { mutableStateOf(preferencias.getString("idioma", "es") ?: "es") }
    val cambiarIdioma: (String) -> Unit = { codigo ->
        idioma = codigo
        preferencias.edit().putString("idioma", codigo).apply()
    }

    // Cierra la sesion: avisa al servidor, borra el token y los datos, y regresa al login
    val cerrarSesion = {
        scope.launch {
            llamar { ApiCliente.api.logout() }
            ApiCliente.token = null
        }
        carrito.clear()
        favoritos.clear()
        compraDirecta = null
        usuarioActual = ""
        rolActual = ""
        listaProductos = emptyList()
        listaProveedores = emptyList()
        listaUsuarios = emptyList()
        listaCompras = emptyList()
        listaReportes = emptyList()
        navControlador.navigate("Login") {
            popUpTo(navControlador.graph.id) { inclusive = true }
        }
    }

    // Muestra el error; si la sesion ya no es valida (vencio o se reinicio la app), vuelve al login
    fun avisarError(mensaje: String) {
        Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
        if (mensaje.startsWith("Sesión")) cerrarSesion()
    }

    //---------- CARGAR LISTAS ----------
    fun cargarProductos() {
        scope.launch {
            when (val r = llamar { ApiCliente.api.productos() }) {
                is Resultado.Exito -> listaProductos = r.datos.map { it.aProducto() }
                is Resultado.Error -> avisarError(r.mensaje)
            }
        }
    }

    fun cargarProveedores() {
        scope.launch {
            when (val r = llamar { ApiCliente.api.proveedores() }) {
                is Resultado.Exito -> listaProveedores = r.datos.map { it.aProveedor() }
                is Resultado.Error -> avisarError(r.mensaje)
            }
        }
    }

    fun cargarUsuarios() {
        scope.launch {
            when (val r = llamar { ApiCliente.api.usuarios() }) {
                is Resultado.Exito -> listaUsuarios = r.datos.map { it.aUsuario() }
                is Resultado.Error -> avisarError(r.mensaje)
            }
        }
    }

    fun cargarCompras() {
        scope.launch {
            when (val r = llamar { ApiCliente.api.compras() }) {
                is Resultado.Exito -> listaCompras = r.datos.map { it.aCompra() }
                is Resultado.Error -> avisarError(r.mensaje)
            }
        }
    }

    fun cargarReportes() {
        scope.launch {
            when (val r = llamar { ApiCliente.api.reportes() }) {
                is Resultado.Exito -> listaReportes = r.datos.map { it.aReporte() }
                is Resultado.Error -> avisarError(r.mensaje)
            }
        }
    }

    // Despues de iniciar sesion: todos cargan productos; el admin ademas lo demas
    fun cargarTodo(rol: String) {
        cargarProductos()
        if (rol == "Admin") {
            cargarProveedores()
            cargarUsuarios()
            cargarCompras()
            cargarReportes()
        }
    }

    // Ejecuta una peticion; si sale bien recarga lo necesario y sigue; si no, avisa el error
    fun <T> accion(
        peticion: suspend () -> Response<T>,
        recargar: () -> Unit = {},
        alExito: () -> Unit = {}
    ) {
        scope.launch {
            when (val r = llamar(peticion)) {
                is Resultado.Exito -> {
                    recargar()
                    alExito()
                }
                is Resultado.Error -> avisarError(r.mensaje)
            }
        }
    }

    // Login contra la API. Devuelve null si salio bien o el mensaje de error.
    val iniciarSesion: suspend (String, String) -> String? = { nombre, contrasena ->
        when (val r = llamar { ApiCliente.api.login(LoginRequest(nombre, contrasena)) }) {
            is Resultado.Exito -> {
                ApiCliente.token = r.datos.token          // se envia solo en las siguientes peticiones
                usuarioActual = r.datos.usuario.nombre
                rolActual = r.datos.usuario.rol
                cargarTodo(rolActual)
                navControlador.navigate("Bienvenido/${Uri.encode(r.datos.usuario.nombre)}") {
                    popUpTo("Login") { inclusive = true }
                }
                null
            }
            is Resultado.Error -> r.mensaje
        }
    }

    // Si alguien sin permiso entra a una ruta de admin, regresa.
    // Si no hay sesion (se esta cerrando), no hace nada para no sacar al login.
    val sinPermiso: () -> Unit = {
        if (usuarioActual.isNotEmpty()) navControlador.popBackStack()
    }

    // Navegacion de los menus laterales (admin y trabajador)
    val irA: (String) -> Unit = { rutaPedida ->
        // El trabajador tiene su propio inventario (solo consulta): si le llega "Inventario", lo manda ahi
        val ruta = if (rutaPedida == "Inventario" && rolActual == "Trabajador") "InventarioTrabajador" else rutaPedida

        if (ruta == "Inicio") {
            navControlador.popBackStack("Bienvenido/{usuario}", false)
        } else {
            navControlador.navigate(ruta) {
                popUpTo("Bienvenido/{usuario}") { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    CompositionLocalProvider(
        LocalIdioma provides idioma,
        LocalCambiarIdioma provides cambiarIdioma
    ) {
        NavHost(navController = navControlador, startDestination = "Login") {

            //---------- LOGIN Y REGISTRO ----------
            composable("Login") {
                ScreenLogin(
                    onLogin = iniciarSesion,
                    onIraRegistro = { navControlador.navigate("Registro") }
                )
            }

            composable("Registro") {
                LoginRegistro(onUsuarioRegistrado = { nuevo ->
                    scope.launch {
                        when (val r = llamar {
                            ApiCliente.api.registro(RegistroRequest(nuevo.nombre, nuevo.contrasena))
                        }) {
                            is Resultado.Exito -> {
                                Toast.makeText(context, "Cuenta creada. Ya puedes iniciar sesión", Toast.LENGTH_LONG).show()
                                navControlador.popBackStack()
                            }
                            is Resultado.Error ->
                                Toast.makeText(context, r.mensaje, Toast.LENGTH_LONG).show()
                        }
                    }
                })
            }

            // Pantalla de entrada segun el rol: Admin, Trabajador o Cliente
            composable("Bienvenido/{usuario}") { backStackEntry ->
                val nombre = backStackEntry.arguments?.getString("usuario") ?: ""

                when (rolActual) {
                    "Admin" -> {
                        AdminDrawer(
                            nombre = nombre,
                            rutaActual = "Inicio",
                            onNavegar = irA,
                            onCerrarSesion = cerrarSesion
                        ) { abrirMenu ->
                            ScreenInicioAdmin(
                                nombre = nombre,
                                totalProductos = listaProductos.size,
                                totalProveedores = listaProveedores.size,
                                totalUsuarios = listaUsuarios.size,
                                onMenuClick = abrirMenu
                            )
                        }
                    }
                    "Trabajador" -> {
                        TrabajadorDrawer(
                            nombre = nombre,
                            rutaActual = "Inicio",
                            onNavegar = irA,
                            onCerrarSesion = cerrarSesion
                        ) { abrirMenu ->
                            ScreenInicioTrabajador(
                                nombre = nombre,
                                totalProductos = listaProductos.size,
                                onMenuClick = abrirMenu
                            )
                        }
                    }
                    "" -> Unit   // sin sesion (se esta cerrando): no muestra nada
                    else -> {
                        ScreenCatalogo(
                            productos = listaProductos,
                            usuario = nombre,
                            onProductoClick = { codigo -> navControlador.navigate("Detalle/$codigo") },
                            onCarritoClick = { navControlador.navigate("Carrito") },
                            onCerrarSesion = cerrarSesion
                        )
                    }
                }
            }

            //---------- SECCIONES SOLO DEL ADMIN (con menu lateral) ----------
            composable("Inventario") {
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    AdminDrawer(
                        nombre = usuarioActual,
                        rutaActual = "Inventario",
                        onNavegar = irA,
                        onCerrarSesion = cerrarSesion
                    ) { abrirMenu ->
                        ScreenListaProductos(
                            listaProductos = listaProductos,
                            onAgregar = { navControlador.navigate("NuevoProducto") },
                            onEditar = { codigo -> navControlador.navigate("EditarProducto/$codigo") },
                            onEliminar = { producto ->
                                accion(
                                    { ApiCliente.api.eliminarProducto(producto.codigo) },
                                    recargar = { cargarProductos() }
                                )
                            },
                            onProductoClick = { codigo -> navControlador.navigate("DetalleProducto/$codigo") },
                            onMenuClick = abrirMenu,
                            usuario = usuarioActual
                        )
                    }
                }
            }

            composable("Proveedores") {
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    AdminDrawer(
                        nombre = usuarioActual,
                        rutaActual = "Proveedores",
                        onNavegar = irA,
                        onCerrarSesion = cerrarSesion
                    ) { abrirMenu ->
                        ScreenListaProveedores(
                            proveedores = listaProveedores,
                            onAgregar = { navControlador.navigate("NuevoProveedor") },
                            onEditar = { id -> navControlador.navigate("EditarProveedor/$id") },
                            onEliminar = { proveedor ->
                                accion(
                                    { ApiCliente.api.eliminarProveedor(proveedor.id) },
                                    recargar = { cargarProveedores() }
                                )
                            },
                            onMenuClick = abrirMenu,
                            usuario = usuarioActual
                        )
                    }
                }
            }

            composable("Usuarios") {
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    AdminDrawer(
                        nombre = usuarioActual,
                        rutaActual = "Usuarios",
                        onNavegar = irA,
                        onCerrarSesion = cerrarSesion
                    ) { abrirMenu ->
                        ScreenUsuarios(
                            usuarios = listaUsuarios,
                            usuarioActual = usuarioActual,
                            onAgregar = { navControlador.navigate("NuevoUsuario") },
                            onEditar = { indice -> navControlador.navigate("EditarUsuario/$indice") },
                            onEliminar = { usuario ->
                                accion(
                                    { ApiCliente.api.eliminarUsuario(usuario.id) },
                                    recargar = { cargarUsuarios() }
                                )
                            },
                            onMenuClick = abrirMenu
                        )
                    }
                }
            }

            composable("ComprasProveedor") {
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    AdminDrawer(
                        nombre = usuarioActual,
                        rutaActual = "ComprasProveedor",
                        onNavegar = irA,
                        onCerrarSesion = cerrarSesion
                    ) { abrirMenu ->
                        ScreenComprasProveedor(
                            compras = listaCompras,
                            onAgregar = { navControlador.navigate("NuevaCompraProveedor") },
                            onMenuClick = abrirMenu
                        )
                    }
                }
            }

            composable("Reportes") {
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    AdminDrawer(
                        nombre = usuarioActual,
                        rutaActual = "Reportes",
                        onNavegar = irA,
                        onCerrarSesion = cerrarSesion
                    ) { abrirMenu ->
                        ScreenReportes(
                            reportes = listaReportes,
                            onGenerar = { tipo ->
                                accion(
                                    { ApiCliente.api.generarReporte(ReporteRequest(tipo)) },
                                    recargar = { cargarReportes() }
                                )
                            },
                            onAbrir = { id -> navControlador.navigate("DetalleReporte/$id") },
                            onEliminar = { reporte ->
                                accion(
                                    { ApiCliente.api.eliminarReporte(reporte.id) },
                                    recargar = { cargarReportes() }
                                )
                            },
                            onMenuClick = abrirMenu
                        )
                    }
                }
            }

            //---------- SECCION DEL TRABAJADOR ----------
            composable("InventarioTrabajador") {
                LaunchedEffect(Unit) { cargarProductos() }
                TrabajadorDrawer(
                    nombre = usuarioActual,
                    rutaActual = "InventarioTrabajador",
                    onNavegar = irA,
                    onCerrarSesion = cerrarSesion
                ) { abrirMenu ->
                    ScreenInventarioConsulta(
                        productos = listaProductos,
                        onProductoClick = { codigo -> navControlador.navigate("DetalleProducto/$codigo") },
                        onMenuClick = abrirMenu
                    )
                }
            }

            //---------- USUARIOS (formularios, solo admin) ----------
            composable("NuevoUsuario") {
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    ScreenFormUsuario(
                        esEdicion = false,
                        usuario = null,
                        usuarios = listaUsuarios,
                        esUsuarioActual = false,
                        onGuardar = { nuevo ->
                            accion(
                                { ApiCliente.api.crearUsuario(UsuarioRequest(nuevo.nombre, nuevo.contrasena, nuevo.rol)) },
                                recargar = { cargarUsuarios() },
                                alExito = { navControlador.popBackStack() }
                            )
                        },
                        onVolver = { navControlador.popBackStack() }
                    )
                }
            }

            composable("EditarUsuario/{indice}") { backStackEntry ->
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    val indice = backStackEntry.arguments?.getString("indice")?.toIntOrNull()
                    val usuario = indice?.let { listaUsuarios.getOrNull(it) }
                    ScreenFormUsuario(
                        esEdicion = true,
                        usuario = usuario,
                        usuarios = listaUsuarios,
                        esUsuarioActual = usuario?.nombre == usuarioActual,
                        onGuardar = { actualizado ->
                            if (usuario != null) {
                                accion(
                                    {
                                        ApiCliente.api.editarUsuario(
                                            usuario.id,
                                            // contrasena en null = no cambiarla
                                            UsuarioRequest(
                                                actualizado.nombre,
                                                actualizado.contrasena.ifBlank { null },
                                                actualizado.rol
                                            )
                                        )
                                    },
                                    recargar = { cargarUsuarios() },
                                    alExito = { navControlador.popBackStack() }
                                )
                            }
                        },
                        onVolver = { navControlador.popBackStack() }
                    )
                }
            }

            //---------- PRODUCTOS ----------
            // Agregar producto: lo pueden usar admin y trabajador
            composable("NuevoProducto") {
                ScreenFormProducto(
                    esEdicion = false,
                    producto = null,
                    listaProductos = listaProductos,
                    onGuardar = { producto ->
                        accion(
                            { ApiCliente.api.crearProducto(producto.aDto()) },
                            recargar = { cargarProductos() },
                            alExito = { navControlador.popBackStack() }
                        )
                    },
                    onVolver = { navControlador.popBackStack() }
                )
            }

            // Editar producto (cambiar precio, etc.): solo admin
            composable("EditarProducto/{codigo}") { backStackEntry ->
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    val codigo = backStackEntry.arguments?.getString("codigo") ?: ""
                    ScreenFormProducto(
                        esEdicion = true,
                        producto = listaProductos.find { it.codigo == codigo },
                        listaProductos = listaProductos,
                        onGuardar = { producto ->
                            accion(
                                { ApiCliente.api.editarProducto(producto.codigo, producto.aDto()) },
                                recargar = { cargarProductos() },
                                alExito = { navControlador.popBackStack() }
                            )
                        },
                        onVolver = { navControlador.popBackStack() }
                    )
                }
            }

            // Detalle de solo lectura: lo ven admin y trabajador
            composable("DetalleProducto/{codigo}") { backStackEntry ->
                val codigo = backStackEntry.arguments?.getString("codigo") ?: ""
                ScreenDetalleProducto(
                    producto = listaProductos.find { it.codigo == codigo },
                    onVolver = { navControlador.popBackStack() }
                )
            }

            //---------- PROVEEDORES (formularios, solo admin) ----------
            composable("NuevoProveedor") {
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    ScreenFormProveedor(
                        esEdicion = false,
                        proveedor = null,
                        onGuardar = { proveedor ->
                            accion(
                                { ApiCliente.api.crearProveedor(proveedor.aDto()) },
                                recargar = { cargarProveedores() },
                                alExito = { navControlador.popBackStack() }
                            )
                        },
                        onVolver = { navControlador.popBackStack() }
                    )
                }
            }

            composable("EditarProveedor/{id}") { backStackEntry ->
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                    ScreenFormProveedor(
                        esEdicion = true,
                        proveedor = listaProveedores.find { it.id == id },
                        onGuardar = { proveedor ->
                            accion(
                                { ApiCliente.api.editarProveedor(proveedor.id, proveedor.aDto()) },
                                recargar = { cargarProveedores() },
                                alExito = { navControlador.popBackStack() }
                            )
                        },
                        onVolver = { navControlador.popBackStack() }
                    )
                }
            }

            //---------- COMPRAS Y REPORTES (formularios, solo admin) ----------
            composable("NuevaCompraProveedor") {
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    ScreenFormCompraProveedor(
                        proveedores = listaProveedores,
                        productos = listaProductos,
                        onGuardar = { proveedorId, codigo, cantidad, costo ->
                            when (val r = llamar {
                                ApiCliente.api.registrarCompra(
                                    CompraProveedorRequest(proveedorId, codigo, cantidad, costo)
                                )
                            }) {
                                is Resultado.Exito -> {
                                    cargarCompras()
                                    cargarProductos()   // la existencia subio
                                    null
                                }
                                is Resultado.Error -> r.mensaje
                            }
                        },
                        onVolver = { navControlador.popBackStack() }
                    )
                }
            }

            composable("DetalleReporte/{id}") { backStackEntry ->
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()

                    // La lista no trae el contenido: se muestra "Cargando..." y se pide el reporte completo
                    var reporte by remember(id) {
                        mutableStateOf(listaReportes.find { it.id == id }?.copy(contenido = "Cargando..."))
                    }
                    LaunchedEffect(id) {
                        if (id != null) {
                            when (val r = llamar { ApiCliente.api.reporte(id) }) {
                                is Resultado.Exito -> reporte = r.datos.aReporte()
                                is Resultado.Error -> avisarError(r.mensaje)
                            }
                        }
                    }

                    ScreenDetalleReporte(
                        reporte = reporte,
                        onVolver = { navControlador.popBackStack() }
                    )
                }
            }


//---------- REALIZAR VENTA DEL TRABAJADOR ----------
            composable("RealizarVenta") {

                LaunchedEffect(Unit) {
                    cargarProductos()
                }

                TrabajadorDrawer(
                    nombre = usuarioActual,
                    rutaActual = "RealizarVenta",
                    onNavegar = irA,
                    onCerrarSesion = cerrarSesion
                ) { abrirMenu ->

                    ScreenRealizarVenta(
                        productos = listaProductos,
                        usuario = usuarioActual,
                        onRealizarVenta = { items, metodo ->
                            val pedido = VentaRequest(
                                items = items.map {
                                    ItemVenta(
                                        it.codigo,
                                        it.cantidad
                                    )
                                },
                                metodoPago = metodo
                            )
                            when (
                                val r = llamar {
                                    ApiCliente.api.comprar(pedido)
                                }
                            ) {
                                is Resultado.Exito -> {
                                    cargarProductos()
                                    null
                                }
                                is Resultado.Error -> {
                                    r.mensaje
                                }
                            }
                        },

                        onTerminar = {
                            cargarProductos()
                            navControlador.popBackStack(
                                "Bienvenido/{usuario}",
                                false
                            )
                        },
                        onVolver = {
                            navControlador.popBackStack()
                        }
                    )
                }
            }

            //---------- VENTAS (admin, trabajador y cliente) ----------
            // "Realizar venta" del admin y del trabajador: el mismo catalogo del cliente
            composable("VentaAdmin") {
                ScreenCatalogo(
                    productos = listaProductos,
                    usuario = usuarioActual,
                    onProductoClick = { codigo -> navControlador.navigate("Detalle/$codigo") },
                    onCarritoClick = { navControlador.navigate("Carrito") },
                    onCerrarSesion = cerrarSesion,
                    onVolver = { navControlador.popBackStack() }
                )
            }

            composable("Detalle/{codigo}") { backStackEntry ->
                val codigo = backStackEntry.arguments?.getString("codigo") ?: ""

                // Al abrir un producto se refresca la existencia
                LaunchedEffect(codigo) { cargarProductos() }

                ScreenDetalle(
                    producto = listaProductos.find { it.codigo == codigo },
                    carrito = carrito,
                    favoritos = favoritos,
                    onComprar = { cantidad ->
                        compraDirecta = CarritoItem(codigo, cantidad)
                        navControlador.navigate("Compra")
                    },
                    onVolver = { navControlador.popBackStack() }
                )
            }

            composable("Carrito") {
                ScreenCarrito(
                    productos = listaProductos,
                    carrito = carrito,
                    onIrAPagar = {
                        compraDirecta = null   // null = se compra todo el carrito
                        navControlador.navigate("Compra")
                    },
                    onVolver = { navControlador.popBackStack() }
                )
            }

            composable("Compra") {
                //Si hay compra directa se compra solo ese producto; si no, todo el carrito
                val itemsCompra = compraDirecta?.let { listOf(it) } ?: carrito.toList()

                ScreenCompra(
                    productos = listaProductos,
                    items = itemsCompra,
                    onComprar = { metodo ->
                        val pedido = VentaRequest(
                            items = itemsCompra.map { ItemVenta(it.codigo, it.cantidad) },
                            metodoPago = metodo
                        )
                        when (val r = llamar { ApiCliente.api.comprar(pedido) }) {
                            is Resultado.Exito -> {
                                if (compraDirecta == null) carrito.clear()
                                cargarProductos()   // la existencia bajo
                                null
                            }
                            is Resultado.Error -> r.mensaje
                        }
                    },
                    onTerminar = {
                        compraDirecta = null
                        navControlador.popBackStack("Bienvenido/{usuario}", false)
                    },
                    onVolver = { navControlador.popBackStack() }
                )
            }
            composable("Ecoweb") {
                val barraActual = when (rolActual) {
                    "Admin" -> opcionesBarraAdmin
                    "Trabajador" -> opcionesBarraTrabajador
                    else -> null
                }

                ConBarraFlotante(
                    barra = barraActual,
                    rutaActual = "Ecoweb",
                    onNavegar = irA
                ) {
                    pantallaCarrusel()
                }
            }
        }
    }
}