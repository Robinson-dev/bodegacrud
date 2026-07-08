package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entidad: Proveedor
 * 
 * Representa un proveedor de productos.
 * 
 * Tabla: proveedores
 * Relación: Muchos proveedores → Una empresa
 */
@Entity(
    tableName = "proveedores",
    foreignKeys = [
        ForeignKey(
            entity = EmpresaEntity::class,
            parentColumns = ["company_id"],
            childColumns = ["company_id"],
            onDelete = ForeignKey.CASCADE  // Si borro empresa, borro proveedores
        )
    ],
    indices = [
        Index("company_id"),  // Para buscar proveedores de una empresa
        Index("name", "company_id", unique = true)  // Nombre único por empresa
    ]
)
data class ProveedorEntity(
    @PrimaryKey
    val provider_id: String,       // UUID
    
    val company_id: String,        // FK → EmpresaEntity
    val name: String,              // "Molina de Trigo", "Casa Sal"
    val phone: String? = null,
    val email: String? = null,
    
    val created_at: Date = Date(),
    val updated_at: Date = Date(),
    val synced: Boolean = false,
    val synced_at: Date? = null,
)

/**
 * NOTAS:
 * 
 * 1. @ForeignKey:
 *    - entity = EmpresaEntity::class: FK apunta a empresas
 *    - parentColumns = ["company_id"]: columna en empresas
 *    - childColumns = ["company_id"]: columna aquí en proveedores
 *    - onDelete = CASCADE: si borro empresa → borro proveedores
 * 
 * 2. indices:
 *    - Index("company_id"): rápido buscar "dame proveedores de esta empresa"
 *    - Index("name", "company_id", unique = true): nombre no se repite por empresa
 * 
 * 3. phone, email opcionales:
 *    - Pueden ser null en MVP
 */