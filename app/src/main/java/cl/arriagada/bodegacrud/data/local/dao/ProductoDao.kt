package cl.arriagada.bodegacrud.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import cl.arriagada.bodegacrud.data.local.entity.ProductoEntity
import cl.arriagada.bodegacrud.data.local.entity.ProductWithMovements
import kotlinx.coroutines.flow.Flow

/**
 * DAO para Productos
 * 
 * IMPORTANTE: Calcula stock desde movimientos, no desde campo.
 */
@Dao
interface ProductoDao {
    
    // ==========================================
    // CRUD
    // ==========================================
    
    @Insert
    suspend fun insert(producto: ProductoEntity): Long
    
    @Update
    suspend fun update(producto: ProductoEntity)
    
    @Delete
    suspend fun delete(producto: ProductoEntity)
    
    // ==========================================
    // QUERIES BÁSICAS
    // ==========================================
    
    @Query("SELECT * FROM productos WHERE product_id = :id")
    suspend fun getById(id: String): ProductoEntity?
    
    @Query("SELECT * FROM productos WHERE warehouse_id = :warehouseId")
    suspend fun getByWarehouse(warehouseId: String): List<ProductoEntity>
    
    @Query("SELECT * FROM productos WHERE company_id = :companyId")
    fun getAllByCompany(companyId: String): Flow<List<ProductoEntity>>
    
    // ==========================================
    // QUERIES COMPLEJAS (con movimientos)
    // ==========================================
    
    @Transaction
    @Query("SELECT * FROM productos WHERE product_id = :id")
    suspend fun getWithMovements(id: String): ProductWithMovements?
    
    // ==========================================
    // CÁLCULO DE STOCK (CRÍTICO)
    // ==========================================
    
    /**
     * Obtiene el stock ACTUAL calculado desde movimientos.
     * 
     * Suma: ENTRADA - SALIDA + AJUSTE
     * 
     * Resultado:
     * - Si no hay movimientos: 0
     * - Si hay movimientos: suma de quantity
     */
    @Query("""
        SELECT COALESCE(SUM(quantity), 0) as stock
        FROM movimientos
        WHERE product_id = :productId
    """)
    suspend fun getStockByProduct(productId: String): Double
    
    /**
     * Obtiene todos los productos CON su stock calculado.
     * 
     * Para la pantalla de lista de productos.
     */
    @Query("""
        SELECT p.* FROM productos p
        WHERE p.warehouse_id = :warehouseId
        ORDER BY p.name ASC
    """)
    fun getAllWithStockByWarehouse(warehouseId: String): Flow<List<ProductoEntity>>
    
    /**
     * Productos con stock BAJO (alertas).
     * 
     * Compara: stock_actual < stock_min
     */
    @Query("""
        SELECT p.* FROM productos p
        WHERE p.warehouse_id = :warehouseId
        AND (
            SELECT COALESCE(SUM(quantity), 0)
            FROM movimientos
            WHERE product_id = p.product_id
        ) < p.stock_min
        ORDER BY p.name ASC
    """)
    fun getLowStockProducts(warehouseId: String): Flow<List<ProductoEntity>>
    
    // ==========================================
    // BÚSQUEDA
    // ==========================================
    
    @Query("""
        SELECT * FROM productos
        WHERE warehouse_id = :warehouseId
        AND name LIKE '%' || :query || '%'
        ORDER BY name ASC
    """)
    suspend fun searchByName(warehouseId: String, query: String): List<ProductoEntity>
    
    // ==========================================
    // SINCRONIZACIÓN
    // ==========================================
    
    @Query("SELECT * FROM productos WHERE synced = 0")
    suspend fun getUnsyncedProducts(): List<ProductoEntity>
    
    @Query("UPDATE productos SET synced = 1, synced_at = :timestamp WHERE product_id = :id")
    suspend fun markAsSynced(id: String, timestamp: java.util.Date)
}