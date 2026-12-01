package network

import datos.CompraProveedor
import datos.Producto
import datos.Proveedor
import datos.Reporte
import datos.Usuario
import java.text.SimpleDateFormat
import java.util.Locale

// MySQL manda las fechas como "2026-11-29 20:15:00"; las pantallas las usan en milisegundos
fun fechaAMillis(texto: String): Long = try {
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(texto)?.time ?: 0L
} catch (e: Exception) {
    0L
}

fun ProductoDto.aProducto() = Producto(codigo, nombre, descripcion, precio, existencia)
fun Producto.aDto() = ProductoDto(codigo, nombre, descripcion, precio, existencia)

fun ProveedorDto.aProveedor() = Proveedor(id, nombre, direccion, correo, telefono)
fun Proveedor.aDto() = ProveedorDto(id, nombre, direccion, correo, telefono)

// La API nunca devuelve contraseñas, por eso queda vacia
fun UsuarioDto.aUsuario() = Usuario(nombre = nombre, contrasena = "", rol = rol, id = id)

fun CompraProveedorDto.aCompra() = CompraProveedor(
    id = id,
    fecha = fechaAMillis(fecha),
    proveedor = proveedor,
    codigo = codigo,
    nombreProducto = nombreProducto,
    cantidad = cantidad,
    costoUnitario = costoUnitario,
    total = total
)

fun ReporteDto.aReporte() = Reporte(
    id = id,
    tipo = tipo,
    titulo = titulo,
    fecha = fechaAMillis(fecha),
    contenido = contenido ?: ""
)