package cl.arriagada.bodegacrud.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.arriagada.bodegacrud.data.local.entity.CompanyWithWarehouses
import cl.arriagada.bodegacrud.data.local.entity.EmpresaEntity

/**
 * DAO: Data Access Object para Empresa
 * 
 * Aquí va TODA la lógica SQL para empresas.
 * No escribas SQL en ViewModels o Repositories.
 */
@Dao
interface EmpresaDao {
    
    // ==========================================
    // CRUD BÁSICO
    // ==========================================
    
    @Insert
    suspend fun insert(empresa: EmpresaEntity): Long
    
    @Update
    suspend fun update(empresa: EmpresaEntity)
    
    @Delete
    suspend fun delete(empresa: EmpresaEntity)
    
    // ==========================================
    // QUERIES
    // ==========================================
    
    @Query("SELECT * FROM empresas WHERE company_id = :id")
    suspend fun getById(id: String): EmpresaEntity?
    
    @Query("SELECT * FROM empresas")
    suspend fun getAll(): List<EmpresaEntity>
    
    @Query("SELECT * FROM empresas WHERE company_id = :id")
    suspend fun getWithBodegas(id: String): CompanyWithWarehouses?
    
    @Query("SELECT * FROM empresas WHERE synced = 0 ORDER BY created_at ASC")
    suspend fun getUnsyncedCompanies(): List<EmpresaEntity>
    
    @Query("UPDATE empresas SET synced = 1, synced_at = :timestamp WHERE company_id = :id")
    suspend fun markAsSynced(id: String, timestamp: java.util.Date)
}