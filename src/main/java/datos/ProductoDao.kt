package datos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos ORDER BY nombre")
    fun obtenerTodos(): Flow<List<Producto>>

    @Query("SELECT * FROM productos WHERE codigo = :codigo")
    suspend fun buscarPorCodigo(codigo: String): Producto?

    @Insert
    suspend fun insertar(producto: Producto)

    @Update
    suspend fun actualizar(producto: Producto)

    @Delete
    suspend fun eliminar(producto: Producto)

    // Para la compra: solo descuenta si alcanza. Devuelve cuántas filas cambió (0 = no alcanzó)
    @Query("UPDATE productos SET existencia = existencia - :cantidad WHERE codigo = :codigo AND existencia >= :cantidad")
    suspend fun descontar(codigo: String, cantidad: Int): Int

    // Lista simple (sin Flow) para armar reportes
    @Query("SELECT * FROM productos ORDER BY nombre")
    suspend fun listar(): List<Producto>

    // Suma piezas al inventario (cuando se compra a un proveedor)
    @Query("UPDATE productos SET existencia = existencia + :cantidad WHERE codigo = :codigo")
    suspend fun aumentar(codigo: String, cantidad: Int): Int
}