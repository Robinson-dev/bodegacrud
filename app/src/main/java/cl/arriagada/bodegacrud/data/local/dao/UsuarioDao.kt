package cl.arriagada.bodegacrud.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.arriagada.bodegacrud.data.local.entity.UsuarioEntity

@Dao
interface UsuarioDao {
    @Insert
    suspend fun insert(usuario: UsuarioEntity): Long
    @Update
    suspend fun update(usuario: UsuarioEntity)
    @Query("SELECT * FROM usuarios WHERE user_id = :id")
    suspend fun getById(id: String): UsuarioEntity?
    @Query("SELECT * FROM usuarios WHERE email = :email")
    suspend fun getByEmail(email: String): UsuarioEntity?
    @Query("SELECT * FROM usuarios WHERE company_id = :companyId")
    suspend fun getByCompany(companyId: String): List<UsuarioEntity>
}