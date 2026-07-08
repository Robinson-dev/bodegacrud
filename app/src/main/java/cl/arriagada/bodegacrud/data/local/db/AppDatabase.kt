package cl.arriagada.bodegacrud.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import cl.arriagada.bodegacrud.data.local.dao.*
import cl.arriagada.bodegacrud.data.local.entity.*

/**
 * Room Database principal.
 * 
 * Aquí declaran TODAS las @Entity y TODOS los DAOs.
 * Es el punto central de acceso a datos locales.
 * 
 * Patrón: Singleton (usamos getInstance)
 */
@Database(
    entities = [
        EmpresaEntity::class,           // Nivel 0: Independiente
        UsuarioEntity::class,           // Nivel 1: Depende de EmpresaEntity
        BodegaEntity::class,            // Nivel 1: Depende de EmpresaEntity
        ProductoEntity::class,          // Nivel 2: Depende de BodegaEntity
        ProveedorEntity::class,         // Nivel 1: Depende de EmpresaEntity
        MovementEntity::class,          // Nivel 3: Depende de ProductoEntity
        SyncEntity::class,              // Nivel 4: Depende de todas
        SessionEntity::class            // Para la sesión de usuario
    ],
    version = 2, // Incremented version
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    // ==========================================
    // DAOS (irán aquí conforme los creamos)
    // ==========================================
    abstract fun empresaDao(): EmpresaDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun bodegaDao(): BodegaDao
    abstract fun productoDao(): ProductoDao
    abstract fun proveedorDao(): ProveedorDao
    abstract fun movementDao(): MovementDao
    abstract fun syncDao(): SyncDao
    abstract fun sessionDao(): SessionDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inventory_saas.db"
                )
                    .fallbackToDestructiveMigration() // Added fallback migration
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

/**
 * TypeConverters: Convierte tipos complejos a tipos que Room entiende.
 * Ejemplo: Date → Long (timestamp)
 */
object Converters {
    @androidx.room.TypeConverter
    fun fromTimestamp(value: Long?): java.util.Date? = 
        value?.let { java.util.Date(it) }

    @androidx.room.TypeConverter
    fun dateToTimestamp(date: java.util.Date?): Long? = 
        date?.time
}