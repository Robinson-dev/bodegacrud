package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entidad: Producto
 * 
 * Representa un producto/ingrediente.
 * 
 * IMPORTANTE: Stock NO se guarda aquí.
 * Stock se CALCULA desde MovementEntity (sumando movimientos).
 * 
 * Tabla: productos
 * Relación: Muchos productos → Una bodega
 *           Muchos productos → Una empresa (denormalizado para queries)
 */
@Entity(
    tableName = "productos",
    foreignKeys = [
        ForeignKey(
            entity = EmpresaEntity::class,
            parentColumns = ["company_id"],
            childColumns = ["company_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BodegaEntity::class,
            parentColumns = ["warehouse_id"],
            childColumns = ["warehouse_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProveedorEntity::class,
            parentColumns = ["provider_id"],
            childColumns = ["provider_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("company_id"),
        Index("warehouse_id"),
        Index("provider_id"),
        Index("name", "warehouse_id", unique = true),  // Nombre único por bodega
    ]
)
data class ProductoEntity(
    @PrimaryKey
    val product_id: String,        // UUID
    
    // Foreign Keys
    val company_id: String,        // FK → EmpresaEntity (denormalizado)
    val warehouse_id: String,      // FK → BodegaEntity
    val provider_id: String? = null,  // FK → ProveedorEntity (opcional)
    
    // Información del producto
    val name: String,              // "Harina", "Aceite de oliva"
    val unit: String,              // "kg", "L", "pza", "ml"
    val stock_min: Double = 0.0,   // Mínimo para alerta (5.0 kg)
    
    val notes: String? = null,     // Notas adicionales
    
    // Metadata
    val created_at: Date = Date(),
    val updated_at: Date = Date(),
    val synced: Boolean = false,
    val synced_at: Date? = null,
)

/**
 * NOTAS CRÍTICAS:
 * 
 * 1. STOCK NO VA AQUÍ:
 *    - ❌ NO hay campo "stock" en ProductoEntity
 *    - ✅ Stock se CALCULA: SUM(movimientos) POR producto
 *    - Razón: Trazabilidad, immutabilidad de movimientos
 * 
 * 2. unit (unidad):
 *    - "kg", "L", "pza", "ml", "g", "m", etc.
 *    - En MVP: String simple
 *    - En Fase 3+: podrría ser tabla de unidades
 * 
 * 3. stock_min:
 *    - Valor para comparar y generar alertas
 *    - "Alerta si stock < stock_min"
 * 
 * 4. provider_id opcional:
 *    - Muchos productos puede no tener proveedor asignado
 *    - ForeignKey.SET_NULL: si borro proveedor → producto sigue existiendo
 * 
 * 5. company_id denormalizado:
 *    - También está en BodegaEntity (que tiene su company_id)
 *    - Se pone aquí por performance:
 *      - Query: "dame todos productos de esta empresa"
 *      - Sin denormalización: JOIN bodegas → products
 *      - Con denormalización: WHERE company_id directamente
 */