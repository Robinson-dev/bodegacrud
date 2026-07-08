package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entidad: Movimiento de inventario
 * 
 * Representa una entrada, salida o ajuste de stock.
 * 
 * INMUTABLE: Los movimientos NUNCA se editan (solo se anulan creando otro).
 * 
 * Tabla: movimientos
 * Relación: Muchos movimientos → Un producto
 */
@Entity(
    tableName = "movimientos",
    foreignKeys = [
        ForeignKey(
            entity = ProductoEntity::class,
            parentColumns = ["product_id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("product_id"),
        Index("type"),
        Index("created_at"),  // Para queries por rango de fechas
        Index("product_id", "created_at"),  // Histórico de movimientos del producto
    ]
)
data class MovementEntity(
    @PrimaryKey
    val movement_id: String,       // UUID
    
    val product_id: String,        // FK → ProductoEntity
    
    // Tipo de movimiento
    val type: String,              // "ENTRADA", "SALIDA", "AJUSTE"
    
    // Cantidad
    val quantity: Double,          // 5.0, 2.5, -1.0
    
    // Trazabilidad
    val created_at: Date = Date(), // Cuándo pasó (podría ser retroactivo)
    val created_by: String? = null,// Usuario que registró
    val notes: String? = null,     // "Merma por vencimiento", "Entrada de proveedor X"
    
    // Sincronización
    val device_id: String? = null, // Qué dispositivo lo creó
    val synced: Boolean = false,
    val synced_at: Date? = null,
)

/**
 * NOTAS CRÍTICAS:
 * 
 * 1. INMUTABILIDAD:
 *    - Nunca edites un movimiento
 *    - Si fue error: crea movimiento opuesto
 *    - Ejemplo: Sumaste 5kg por error
 *      → Crea AJUSTE de -5kg (no edites el original)
 * 
 * 2. type:
 *    - "ENTRADA": compra de producto (suma)
 *    - "SALIDA": consumo/uso (resta)
 *    - "AJUSTE": corrección, merma, control (suma o resta)
 * 
 * 3. quantity:
 *    - Positivo o negativo
 *    - Importante: tipo define cómo se interpreta
 *    - Siempre: nuevo_stock = stock_anterior + quantity
 * 
 * 4. created_at:
 *    - Cuándo PASÓ el movimiento (no cuándo se registró)
 *    - Ejemplo: Compra llegó a las 10am
 *             Pero la registré a las 3pm
 *             → created_at = 10am
 *    - Permite registros retroactivos
 * 
 * 5. device_id:
 *    - Qué dispositivo/usuario lo creó
 *    - Para debugging de sincronización
 *    - Importante si hay conflictos
 * 
 * 6. Índices:
 *    - product_id: buscar movimientos de producto
 *    - type: contar entradas vs salidas
 *    - created_at: queries por rango de fechas
 *    - product_id + created_at: histórico completo del producto
 */