package datos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProveedorDao {

    @Query("SELECT * FROM proveedores ORDER BY nombre")
    fun obtenerTodos(): Flow<List<Proveedor>>

    @Insert
    suspend fun insertar(proveedor: Proveedor)

    @Update
    suspend fun actualizar(proveedor: Proveedor)

    @Delete
    suspend fun eliminar(proveedor: Proveedor)
}
