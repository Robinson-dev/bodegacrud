package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entidad: Control de sincronización
 * 
 * Rastrea qué datos están pendientes de sincronizar.
 * 
 * Tabla: sync_queue
 * No tiene relaciones (es meta-data)
 */
@Entity(tableName = "sync_queue")
data class SyncEntity(
    @PrimaryKey(autoGenerate = true)
    val sync_id: Long = 0,
    
    // Qué se debe sincronizar
    val entity_type: String,       // "PRODUCTO", "MOVIMIENTO", "EMPRESA"
    val entity_id: String,         // ID del entity (product_id, movement_id, etc)
    val action: String,            // "CREATE", "UPDATE", "DELETE"
    
    // Estado
    val synced: Boolean = false,
    val created_at: Date = Date(),
    val synced_at: Date? = null,
    
    // Metadata
    val error_message: String? = null,  // Si sincronización falló
    val retry_count: Int = 0,
    val device_id: String? = null,
)

/**
 * NOTAS:
 * 
 * 1. Cómo usar:
 *    - Cuando creas/editas un movimiento:
 *      → Guarda en MovementEntity
 *      → Crea fila en SyncEntity (movement_id, CREATE, false)
 *    
 * 2. Durante sync:
 *    - Busca todas donde synced = false
 *    - Sube a Supabase
 *    - Si OK → synced = true
 *    - Si error → error_message + retry_count++
 * 
 * 3. Evita duplicados:
 *    - Un entity_id + action solo aparece una vez
 *    - Si editas un movimiento: nueva fila SyncEntity (UPDATE)
 * 
 * 4. retry_count:
 *    - Si falla 3 veces → parar e investigar
 */