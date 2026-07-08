package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entidad: Bodega (Warehouse)
 * 
 * Representa un almacén dentro de una empresa.
 * En MVP: Una bodega por empresa (pero estructura para múltiples).
 * En Fase 3+: Múltiples bodegas por empresa.
 * 
 * Tabla: bodegas
 * Relación: Muchas bodegas → Una empresa
 */
@Entity(
    tableName = "bodegas",
    foreignKeys = [
        ForeignKey(
            entity = EmpresaEntity::class,
            parentColumns = ["company_id"],
            childColumns = ["company_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("company_id"),
        Index("name", "company_id", unique = true)  // Nombre único por empresa
    ]
)
data class BodegaEntity(
    @PrimaryKey
    val warehouse_id: String,      // UUID
    
    val company_id: String,        // FK → EmpresaEntity
    val name: String,              // "Bodega Principal", "Almacén Frio"
    val location: String? = null,  // Descripción opcional
    
    val created_at: Date = Date(),
    val updated_at: Date = Date(),
    val synced: Boolean = false,
    val synced_at: Date? = null,
)

/**
 * NOTAS:
 * 
 * 1. En MVP:
 *    - Una bodega creada automáticamente en Onboarding
 *    - Nombre: "Bodega Principal"
 * 
 * 2. location:
 *    - Opcional
 *    - Futuro: "Piso 2 - Almacén", "Fría (4°C)"
 * 
 * 3. Relación:
 *    - Bodega contiene Productos
 *    - Un producto está en UNA bodega (en MVP)
 */