package datos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VentaDao {
    @Insert
    suspend fun insertarVenta(venta: Venta): Long          // devuelve el id generado

    @Insert
    suspend fun insertarDetalles(detalles: List<VentaDetalle>)

    @Query("SELECT * FROM ventas ORDER BY fecha")
    suspend fun listarVentas(): List<Venta>

    @Query("SELECT * FROM venta_detalles")
    suspend fun listarDetalles(): List<VentaDetalle>
}

@Dao
interface CompraProveedorDao {
    @Insert
    suspend fun insertar(compra: CompraProveedor)

    @Query("SELECT * FROM compras_proveedor ORDER BY fecha DESC")
    fun obtenerTodas(): Flow<List<CompraProveedor>>

    @Query("SELECT * FROM compras_proveedor ORDER BY fecha")
    suspend fun listar(): List<CompraProveedor>
}

@Dao
interface ReporteDao {
    @Query("SELECT * FROM reportes ORDER BY fecha DESC")
    fun obtenerTodos(): Flow<List<Reporte>>

    @Insert
    suspend fun insertar(reporte: Reporte)

    @Delete
    suspend fun eliminar(reporte: Reporte)
}