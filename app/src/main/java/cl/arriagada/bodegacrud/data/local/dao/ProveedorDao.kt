package cl.arriagada.bodegacrud.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.arriagada.bodegacrud.data.local.entity.ProveedorEntity

@Dao
interface ProveedorDao {
    @Insert
    suspend fun insert(proveedor: ProveedorEntity): Long
    @Update
    suspend fun update(proveedor: ProveedorEntity)
    @Delete
    suspend fun delete(proveedor: ProveedorEntity)
    @Query("SELECT * FROM proveedores WHERE provider_id = :id")
    suspend fun getById(id: String): ProveedorEntity?
    @Query("SELECT * FROM proveedores WHERE company_id = :companyId")
    suspend fun getByCompany(companyId: String): List<ProveedorEntity>
}