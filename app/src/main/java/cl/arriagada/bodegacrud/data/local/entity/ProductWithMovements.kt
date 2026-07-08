package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * POJO (Plain Old Java Object):
 * Combine ProductoEntity + lista de MovementEntity
 * 
 * Usarás esto en ProductoDao:
 *   fun getProductWithMovements(productId: String): ProductWithMovements
 */
data class ProductWithMovements(
    @Embedded
    val producto: ProductoEntity,
    
    @Relation(
        parentColumn = "product_id",      // Campo en ProductoEntity
        entityColumn = "product_id"       // Campo en MovementEntity
    )
    val movimientos: List<MovementEntity>
)

/**
 * Así usarás en ViewModel:
 * 
 * val product = productDao.getProductWithMovements("prod-123")
 * 
 * product.producto  → ProductoEntity
 * product.movimientos → List<MovementEntity>
 * 
 * Stock calculado:
 * val stock = product.movimientos.sumOf { it.quantity }
 */