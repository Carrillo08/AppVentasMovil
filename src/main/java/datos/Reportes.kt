package datos

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val tiposReporte = listOf("Ventas", "Compras", "Inventario")

fun formatoFecha(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(millis))

private fun dinero(valor: Double): String = "$" + "%.2f".format(valor)

// Genera el reporte (sin guardarlo): el que llama lo inserta en la base
suspend fun generarReporte(db: AppDatabase, tipo: String): Reporte {
    val ahora = System.currentTimeMillis()
    val (nombre, contenido) = when (tipo) {
        "Ventas" -> "ventas" to textoVentas(db)
        "Compras" -> "compras a proveedores" to textoCompras(db)
        else -> "inventario completo" to textoInventario(db)
    }
    return Reporte(
        tipo = tipo,
        titulo = "Reporte de $nombre - ${formatoFecha(ahora)}",
        fecha = ahora,
        contenido = contenido
    )
}

private suspend fun textoInventario(db: AppDatabase): String {
    val productos = db.productoDao().listar()
    if (productos.isEmpty()) return "No hay productos registrados."

    val sb = StringBuilder()
    productos.forEach { p ->
        sb.appendLine("${p.nombre} (${p.codigo})")
        sb.appendLine("  Existencia: ${p.existencia}  |  Precio: ${dinero(p.precio)}  |  Valor: ${dinero(p.precio * p.existencia)}")
        sb.appendLine()
    }
    sb.appendLine("------------------------------")
    sb.appendLine("Productos: ${productos.size}")
    sb.appendLine("Piezas en existencia: ${productos.sumOf { it.existencia }}")
    sb.appendLine("Productos agotados: ${productos.count { it.existencia <= 0 }}")
    sb.appendLine("Valor total del inventario: ${dinero(productos.sumOf { it.precio * it.existencia })}")
    return sb.toString()
}

private suspend fun textoVentas(db: AppDatabase): String {
    val ventas = db.ventaDao().listarVentas()
    if (ventas.isEmpty()) return "No hay ventas registradas."
    val detalles = db.ventaDao().listarDetalles().groupBy { it.ventaId }

    val sb = StringBuilder()
    ventas.forEach { v ->
        sb.appendLine("Venta #${v.id} - ${formatoFecha(v.fecha)}")
        sb.appendLine("  Usuario: ${v.usuario}  |  Pago: ${v.metodoPago}")
        detalles[v.id].orEmpty().forEach { d ->
            sb.appendLine("  - ${d.nombre} x${d.cantidad} @ ${dinero(d.precioUnitario)} = ${dinero(d.precioUnitario * d.cantidad)}")
        }
        sb.appendLine("  Total: ${dinero(v.total)}")
        sb.appendLine()
    }
    sb.appendLine("------------------------------")
    sb.appendLine("Ventas realizadas: ${ventas.size}")
    sb.appendLine("Total vendido: ${dinero(ventas.sumOf { it.total })}")
    return sb.toString()
}

private suspend fun textoCompras(db: AppDatabase): String {
    val compras = db.compraProveedorDao().listar()
    if (compras.isEmpty()) return "No hay compras a proveedores registradas."

    val sb = StringBuilder()
    compras.forEach { c ->
        sb.appendLine("Compra #${c.id} - ${formatoFecha(c.fecha)}")
        sb.appendLine("  Proveedor: ${c.proveedor}")
        sb.appendLine("  Producto: ${c.nombreProducto} (${c.codigo})")
        sb.appendLine("  ${c.cantidad} x ${dinero(c.costoUnitario)} = ${dinero(c.total)}")
        sb.appendLine()
    }
    sb.appendLine("------------------------------")
    sb.appendLine("Compras realizadas: ${compras.size}")
    sb.appendLine("Piezas compradas: ${compras.sumOf { it.cantidad }}")
    sb.appendLine("Total gastado: ${dinero(compras.sumOf { it.total })}")
    return sb.toString()
}