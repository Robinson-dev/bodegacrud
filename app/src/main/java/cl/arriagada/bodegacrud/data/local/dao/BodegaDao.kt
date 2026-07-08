package cl.arriagada.bodegacrud.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.arriagada.bodegacrud.data.local.entity.BodegaEntity

@Dao
interface BodegaDao {
    @Insert
    suspend fun insert(bodega: BodegaEntity): Long
    @Update
    suspend fun update(bodega: BodegaEntity)
    @Delete
    suspend fun delete(bodega: BodegaEntity)
    @Query("SELECT * FROM bodegas WHERE warehouse_id = :id")
    suspend fun getById(id: String): BodegaEntity?
    @Query("SELECT * FROM bodegas WHERE company_id = :companyId")
    suspend fun getByCompany(companyId: String): List<BodegaEntity>
}