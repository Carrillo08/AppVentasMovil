package network

// ---------- Autenticacion y usuarios ----------
data class LoginRequest(val nombre: String, val contrasena: String)
data class RegistroRequest(val nombre: String, val contrasena: String)
data class UsuarioDto(val id: Int, val nombre: String, val rol: String, val correo: String? = null)
data class LoginResponse(val token: String, val usuario: UsuarioDto)

// contrasena en null = no cambiarla (Gson no envia los campos nulos)
data class UsuarioRequest(
    val nombre: String,
    val contrasena: String?,
    val rol: String,
    val correo: String? = null
)

// ---------- Productos y proveedores ----------
data class ProductoDto(
    val codigo: String,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val existencia: Int
)

data class ProveedorDto(
    val id: Int = 0,
    val nombre: String,
    val direccion: String,
    val correo: String,
    val telefono: String
)

// ---------- Ventas ----------
data class ItemVenta(val codigo: String, val cantidad: Int)
data class VentaRequest(val items: List<ItemVenta>, val metodoPago: String)
data class VentaResponse(val id: Int, val total: Double)

data class VentaDetalleDto(
    val ventaId: Int,
    val codigo: String,
    val nombre: String,
    val cantidad: Int,
    val precioUnitario: Double
)

data class VentaDto(
    val id: Int,
    val usuario: String,
    val metodoPago: String,
    val total: Double,
    val fecha: String,
    val detalles: List<VentaDetalleDto>
)

// ---------- Compras a proveedores ----------
data class CompraProveedorRequest(
    val proveedorId: Int,
    val codigo: String,
    val cantidad: Int,
    val costoUnitario: Double
)

data class CompraProveedorDto(
    val id: Int,
    val fecha: String,
    val proveedor: String,
    val codigo: String,
    val nombreProducto: String,
    val cantidad: Int,
    val costoUnitario: Double,
    val total: Double
)

// ---------- Reportes ----------
data class ReporteRequest(val tipo: String)

// contenido viene null en la lista y se pide aparte al abrir un reporte
data class ReporteDto(
    val id: Int,
    val tipo: String,
    val titulo: String,
    val fecha: String,
    val contenido: String? = null
)

// ---------- Respuestas generales ----------
data class OkDto(val ok: Boolean)
data class ErrorDto(val error: String)