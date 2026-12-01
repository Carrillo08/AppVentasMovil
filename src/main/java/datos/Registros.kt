package datos

import androidx.room.Entity
import androidx.room.PrimaryKey

// Una venta (cada vez que se completa una compra de cliente o venta del admin)
@Entity(tableName = "ventas")
data class Venta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fecha: Long,            // milisegundos, se formatea al mostrar
    val usuario: String,
    val metodoPago: String,
    val total: Double
)

// Cada producto dentro de una venta (guarda nombre y precio de ese momento)
@Entity(tableName = "venta_detalles")
data class VentaDetalle(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ventaId: Int,
    val codigo: String,
    val nombre: String,
    val cantidad: Int,
    val precioUnitario: Double
)

// Compra a un proveedor para reabastecer un producto
@Entity(tableName = "compras_proveedor")
data class CompraProveedor(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fecha: Long,
    val proveedor: String,      // se guarda el nombre, asi el historial no se rompe si borras al proveedor
    val codigo: String,
    val nombreProducto: String,
    val cantidad: Int,
    val costoUnitario: Double,
    val total: Double
)

// Reporte generado (el contenido es el texto del momento en que se hizo)
@Entity(tableName = "reportes")
data class Reporte(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tipo: String,           // Ventas, Compras o Inventario
    val titulo: String,
    val fecha: Long,
    val contenido: String
)