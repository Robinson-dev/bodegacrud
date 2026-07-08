package cl.arriagada.bodegacrud.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.arriagada.bodegacrud.data.local.entity.MovementEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

/**
 * DAO para Movimientos
 * 
 * IMPORTANTE: Los movimientos son INMUTABLES.
 * No hay UPDATE (solo delete en casos extremos).
 */
@Dao
interface MovementDao {
    
    // ==========================================
    // INSERT (Crear movimiento)
    // ==========================================
    
    @Insert
    suspend fun insert(movement: MovementEntity): Long
    
    // No hay UPDATE (son inmutables)
    
    @Delete
    suspend fun delete(movement: MovementEntity)
    
    // ==========================================
    // QUERIES
    // ==========================================
    
    @Query("SELECT * FROM movimientos WHERE movement_id = :id")
    suspend fun getById(id: String): MovementEntity?
    
    /**
     * Histórico de movimientos de un producto.
     * 
     * Para la pantalla "Historial de movimientos".
     */
    @Query("""
        SELECT * FROM movimientos
        WHERE product_id = :productId
        ORDER BY created_at DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getMovementsByProduct(
        productId: String,
        limit: Int = 50,
        offset: Int = 0
    ): List<MovementEntity>
    
    /**
     * Últimos movimientos de una bodega.
     * 
     * Para el Dashboard (muestra últimas operaciones).
     */
    @Query("""
        SELECT m.* FROM movimientos m
        INNER JOIN productos p ON m.product_id = p.product_id
        WHERE p.warehouse_id = :warehouseId
        ORDER BY m.created_at DESC
        LIMIT :limit
    """)
    fun getRecentMovementsByWarehouse(warehouseId: String, limit: Int = 10): Flow<List<MovementEntity>>
    
    /**
     * Movimientos en rango de fechas.
     * 
     * Para reportes/exportación.
     */
    @Query("""
        SELECT * FROM movimientos
        WHERE product_id = :productId
        AND created_at BETWEEN :startDate AND :endDate
        ORDER BY created_at DESC
    """)
    suspend fun getMovementsByDateRange(
        productId: String,
        startDate: Date,
        endDate: Date
    ): List<MovementEntity>
    
    // ==========================================
    // SINCRONIZACIÓN
    // ==========================================
    
    @Query("SELECT * FROM movimientos WHERE synced = 0")
    suspend fun getUnsyncedMovements(): List<MovementEntity>
    
    @Query("UPDATE movimientos SET synced = 1, synced_at = :timestamp WHERE movement_id = :id")
    suspend fun markAsSynced(id: String, timestamp: java.util.Date)
}