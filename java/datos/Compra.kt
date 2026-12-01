package datos

import androidx.room.withTransaction

class ExistenciaInsuficiente(mensaje: String) : Exception(mensaje)
class ProductoNoEncontrado(mensaje: String) : Exception(mensaje)

// Compra de un cliente / venta del admin.
// Devuelve null si salio bien, o el mensaje de error.
suspend fun realizarCompra(
    db: AppDatabase,
    items: List<CarritoItem>,
    usuario: String,
    metodoPago: String
): String? {
    return try {
        db.withTransaction {
            val dao = db.productoDao()
            val detalles = mutableListOf<VentaDetalle>()

            for (item in items) {
                //descontar devuelve cuantas filas cambio (0 = no alcanzaba la existencia)
                val filas = dao.descontar(item.codigo, item.cantidad)
                if (filas == 0) {
                    val producto = dao.buscarPorCodigo(item.codigo)
                    val nombre = producto?.nombre ?: item.codigo
                    val disponibles = producto?.existencia ?: 0
                    //Al lanzar la excepcion, Room deshace todo lo anterior
                    throw ExistenciaInsuficiente(
                        "No hay suficiente existencia de $nombre (disponibles: $disponibles)"
                    )
                }
                val producto = dao.buscarPorCodigo(item.codigo)
                detalles.add(
                    VentaDetalle(
                        ventaId = 0,
                        codigo = item.codigo,
                        nombre = producto?.nombre ?: item.codigo,
                        cantidad = item.cantidad,
                        precioUnitario = producto?.precio ?: 0.0
                    )
                )
            }

            //Guardamos la venta y sus detalles
            val total = detalles.sumOf { it.precioUnitario * it.cantidad }
            val ventaId = db.ventaDao().insertarVenta(
                Venta(
                    fecha = System.currentTimeMillis(),
                    usuario = usuario,
                    metodoPago = metodoPago,
                    total = total
                )
            ).toInt()
            db.ventaDao().insertarDetalles(detalles.map { it.copy(ventaId = ventaId) })
        }
        null
    } catch (e: ExistenciaInsuficiente) {
        e.message
    }
}

// Compra a un proveedor: suma piezas al inventario y deja el registro
suspend fun registrarCompraProveedor(
    db: AppDatabase,
    proveedor: String,
    codigo: String,
    cantidad: Int,
    costoUnitario: Double
): String? {
    return try {
        db.withTransaction {
            val dao = db.productoDao()
            val producto = dao.buscarPorCodigo(codigo)
                ?: throw ProductoNoEncontrado("El producto ya no existe")

            dao.aumentar(codigo, cantidad)
            db.compraProveedorDao().insertar(
                CompraProveedor(
                    fecha = System.currentTimeMillis(),
                    proveedor = proveedor,
                    codigo = codigo,
                    nombreProducto = producto.nombre,
                    cantidad = cantidad,
                    costoUnitario = costoUnitario,
                    total = costoUnitario * cantidad
                )
            )
        }
        null
    } catch (e: ProductoNoEncontrado) {
        e.message
    }
}