package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Bodega + todos sus productos
 */
data class WarehouseWithProducts(
    @Embedded
    val bodega: BodegaEntity,
    
    @Relation(
        parentColumn = "warehouse_id",
        entityColumn = "warehouse_id"
    )
    val productos: List<ProductoEntity>
)