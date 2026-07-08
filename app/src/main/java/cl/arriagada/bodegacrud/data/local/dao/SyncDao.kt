package cl.arriagada.bodegacrud.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.arriagada.bodegacrud.data.local.entity.SyncEntity

@Dao
interface SyncDao {
    @Insert
    suspend fun insert(sync: SyncEntity): Long
    @Update
    suspend fun update(sync: SyncEntity)
    @Delete
    suspend fun delete(sync: SyncEntity)
    @Query("SELECT * FROM sync_queue WHERE synced = 0 ORDER BY created_at ASC")
    suspend fun getUnsyncedItems(): List<SyncEntity>
    @Query("UPDATE sync_queue SET synced = 1, synced_at = :timestamp WHERE sync_id = :id")
    suspend fun markAsSynced(id: Long, timestamp: java.util.Date)
}