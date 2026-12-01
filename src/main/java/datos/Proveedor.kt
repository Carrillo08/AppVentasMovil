package datos

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "proveedores")
data class Proveedor(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,   // Room lo asigna al insertar
    val nombre: String,
    val direccion: String,
    val correo: String,
    val telefono: String   // String y no Int: puede empezar con 0 y no se hacen cuentas con él
)

