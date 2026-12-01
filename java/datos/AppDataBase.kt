package datos

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Version 1 -> 2: tabla de proveedores
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `proveedores` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`nombre` TEXT NOT NULL, " +
                    "`direccion` TEXT NOT NULL, " +
                    "`correo` TEXT NOT NULL, " +
                    "`telefono` TEXT NOT NULL)"
        )
    }
}

// Version 2 -> 3: ventas, compras a proveedores y reportes
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `ventas` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`fecha` INTEGER NOT NULL, " +
                    "`usuario` TEXT NOT NULL, " +
                    "`metodoPago` TEXT NOT NULL, " +
                    "`total` REAL NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `venta_detalles` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`ventaId` INTEGER NOT NULL, " +
                    "`codigo` TEXT NOT NULL, " +
                    "`nombre` TEXT NOT NULL, " +
                    "`cantidad` INTEGER NOT NULL, " +
                    "`precioUnitario` REAL NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `compras_proveedor` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`fecha` INTEGER NOT NULL, " +
                    "`proveedor` TEXT NOT NULL, " +
                    "`codigo` TEXT NOT NULL, " +
                    "`nombreProducto` TEXT NOT NULL, " +
                    "`cantidad` INTEGER NOT NULL, " +
                    "`costoUnitario` REAL NOT NULL, " +
                    "`total` REAL NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `reportes` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`tipo` TEXT NOT NULL, " +
                    "`titulo` TEXT NOT NULL, " +
                    "`fecha` INTEGER NOT NULL, " +
                    "`contenido` TEXT NOT NULL)"
        )
    }
}

@Database(
    entities = [
        Producto::class,
        Proveedor::class,
        Venta::class,
        VentaDetalle::class,
        CompraProveedor::class,
        Reporte::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productoDao(): ProductoDao
    abstract fun proveedorDao(): ProveedorDao
    abstract fun ventaDao(): VentaDao
    abstract fun compraProveedorDao(): CompraProveedorDao
    abstract fun reporteDao(): ReporteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun obtener(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tienda.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}