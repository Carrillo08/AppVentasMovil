package navegacion

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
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
import datos.AppDatabase
import datos.CarritoItem
import datos.Usuario
import datos.generarReporte
import datos.realizarCompra
import ventas.ScreenRealizarVenta
import datos.registrarCompraProveedor
import enviar_mensaje.LoginRegistro
import idioma.LocalCambiarIdioma
import idioma.LocalIdioma
import kotlinx.coroutines.launch
import pantallas.AdminDrawer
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
import ventas.ScreenCarrito
import ventas.ScreenCatalogo
import ventas.ScreenCompra
import ventas.ScreenDetalle

@Composable
fun configNavegacion() {
    val navControlador = rememberNavController()

    // El admin ya existe desde el inicio: usuario Admin, contraseña 123
    val listaUsuarios = remember {
        mutableStateListOf(Usuario(nombre = "Admin", contrasena = "123", rol = "Admin"))
    }

    // Base de datos local (Room)
    val context = LocalContext.current
    val db = remember { AppDatabase.obtener(context) }
    val dao = remember { db.productoDao() }
    val proveedorDao = remember { db.proveedorDao() }
    val compraProveedorDao = remember { db.compraProveedorDao() }
    val reporteDao = remember { db.reporteDao() }
    val scope = rememberCoroutineScope()
    val listaProductos by dao.obtenerTodos().collectAsState(initial = emptyList())
    val listaProveedores by proveedorDao.obtenerTodos().collectAsState(initial = emptyList())
    val listaCompras by compraProveedorDao.obtenerTodas().collectAsState(initial = emptyList())
    val listaReportes by reporteDao.obtenerTodos().collectAsState(initial = emptyList())

    val carrito = remember { mutableStateListOf<CarritoItem>() }
    val favoritos = remember { mutableStateListOf<String>() }
    var compraDirecta by remember { mutableStateOf<CarritoItem?>(null) }
    var usuarioActual by rememberSaveable { mutableStateOf("") }

    // Idioma: se guarda en el telefono para que no se pierda al cerrar la app
    val preferencias = remember { context.getSharedPreferences("config", Context.MODE_PRIVATE) }
    var idioma by remember { mutableStateOf(preferencias.getString("idioma", "es") ?: "es") }
    val cambiarIdioma: (String) -> Unit = { codigo ->
        idioma = codigo
        preferencias.edit().putString("idioma", codigo).apply()
    }

    // Rol del usuario con sesion iniciada
    val rolActual = listaUsuarios.find { it.nombre == usuarioActual }?.rol ?: ""

    // Cierra la sesion: limpia el estado del usuario y regresa al login
    val cerrarSesion = {
        carrito.clear()
        favoritos.clear()
        compraDirecta = null
        usuarioActual = ""
        navControlador.navigate("Login") {
            popUpTo(navControlador.graph.id) { inclusive = true }
        }
    }

    // Si alguien sin permiso entra a una ruta de admin, regresa.
    // Si no hay sesion (se esta cerrando), no hace nada para no sacar al login.
    val sinPermiso: () -> Unit = {
        if (usuarioActual.isNotEmpty()) navControlador.popBackStack()
    }

    // Navegacion de los menus laterales (admin y trabajador)
    val irA: (String) -> Unit = { ruta ->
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
                    usuariosRegistrados = listaUsuarios,
                    onIraRegistro = { navControlador.navigate("Registro") },
                    onLoginExitoso = { nombre ->
                        usuarioActual = nombre
                        navControlador.navigate("Bienvenido/$nombre") {
                            popUpTo("Login") { inclusive = true }
                        }
                    }
                )
            }

            composable("Registro") {
                LoginRegistro(onUsuarioRegistrado = { nuevo ->
                    if (listaUsuarios.none { it.nombre.equals(nuevo.nombre, ignoreCase = true) }) {
                        listaUsuarios.add(nuevo)
                    }
                    navControlador.popBackStack()
                })
            }

            // Pantalla de entrada segun el rol: Admin, Trabajador o Cliente
            composable("Bienvenido/{usuario}") { backStackEntry ->

                val nombre = backStackEntry.arguments?.getString("usuario") ?: ""
                val rolUsuario = listaUsuarios.find { it.nombre == nombre }?.rol ?: "Cliente"

                    when (rolUsuario) {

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

                        else -> {
                            ScreenCatalogo(
                                productos = listaProductos,
                                usuario = nombre,
                                onProductoClick = { codigo ->
                                    navControlador.navigate("Detalle/$codigo")
                                },
                                onCarritoClick = {
                                    navControlador.navigate("Carrito")
                                },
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
                            onEliminar = { producto -> scope.launch { dao.eliminar(producto) } },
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
                            onEliminar = { proveedor -> scope.launch { proveedorDao.eliminar(proveedor) } },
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
                            onEliminar = { usuario -> listaUsuarios.remove(usuario) },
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
                                scope.launch { reporteDao.insertar(generarReporte(db, tipo)) }
                            },
                            onAbrir = { id -> navControlador.navigate("DetalleReporte/$id") },
                            onEliminar = { reporte -> scope.launch { reporteDao.eliminar(reporte) } },
                            onMenuClick = abrirMenu
                        )
                    }
                }
            }

            //---------- SECCION DEL TRABAJADOR ----------
            composable("InventarioTrabajador") {

                    TrabajadorDrawer(
                        nombre = usuarioActual,
                        rutaActual = "InventarioTrabajador",
                        onNavegar = irA,
                        onCerrarSesion = cerrarSesion
                    ) { abrirMenu ->

                        ScreenInventarioConsulta(
                            productos = listaProductos,
                            onProductoClick = { codigo ->
                                navControlador.navigate("DetalleProducto/$codigo")
                            },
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
                            listaUsuarios.add(nuevo)
                            navControlador.popBackStack()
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
                            if (indice != null) listaUsuarios[indice] = actualizado
                            navControlador.popBackStack()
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
                            scope.launch {
                                dao.insertar(producto)
                            }
                            navControlador.popBackStack()
                        },
                        onVolver = {
                            navControlador.popBackStack()
                        }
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
                            scope.launch { dao.actualizar(producto) }
                            navControlador.popBackStack()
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
                            scope.launch { proveedorDao.insertar(proveedor) }
                            navControlador.popBackStack()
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
                            scope.launch { proveedorDao.actualizar(proveedor) }
                            navControlador.popBackStack()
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
                        onGuardar = { proveedor, codigo, cantidad, costo ->
                            registrarCompraProveedor(db, proveedor, codigo, cantidad, costo)
                        },
                        onVolver = { navControlador.popBackStack() }
                    )
                }
            }

            composable("DetalleReporte/{id}") { backStackEntry ->
                SoloAdmin(rol = rolActual, onSinPermiso = sinPermiso) {
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                    ScreenDetalleReporte(
                        reporte = listaReportes.find { it.id == id },
                        onVolver = { navControlador.popBackStack() }
                    )
                }
            }

            //---------- VENTAS (admin, trabajador y cliente) ----------
            // "Realizar venta" del admin y del trabajador: el mismo catalogo del cliente
            composable("VentaAdmin") {

                    ScreenCatalogo(
                        productos = listaProductos,
                        usuario = usuarioActual,
                        onProductoClick = { codigo ->
                            navControlador.navigate("Detalle/$codigo")
                        },
                        onCarritoClick = {
                            navControlador.navigate("Carrito")
                        },
                        onCerrarSesion = cerrarSesion,
                        onVolver = {
                            navControlador.popBackStack()
                        }
                    )
            }

            composable("Detalle/{codigo}") { backStackEntry ->
                val codigo = backStackEntry.arguments?.getString("codigo") ?: ""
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
                        val error = realizarCompra(db, itemsCompra, usuarioActual, metodo)
                        if (error == null && compraDirecta == null) {
                            carrito.clear()
                        }
                        error
                    },
                    onTerminar = {
                        compraDirecta = null
                        navControlador.popBackStack("Bienvenido/{usuario}", false)
                    },
                    onVolver = { navControlador.popBackStack() }
                )
            }

            //---------- REALIZAR VENTA ----------
            composable("RealizarVenta") {

                ScreenRealizarVenta(
                    productos = listaProductos,
                    usuario = usuarioActual,

                    onRealizarVenta = { items, metodo ->
                        realizarCompra(
                            db,
                            items,
                            usuarioActual,
                            metodo
                        )
                    },

                    onTerminar = {
                        navControlador.navigate("Bienvenido/$usuarioActual") {
                            popUpTo("Bienvenido/{usuario}") {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    },

                    onVolver = {
                        navControlador.popBackStack()
                    }
                )
            }
        }
    }
}