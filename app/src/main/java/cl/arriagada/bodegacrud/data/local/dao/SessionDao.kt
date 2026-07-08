package cl.arriagada.bodegacrud.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cl.arriagada.bodegacrud.data.local.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Upsert
    suspend fun saveSession(session: SessionEntity)

    @Query("SELECT * FROM auth_session WHERE id = 1")
    fun getSession(): Flow<SessionEntity?>

    @Query("DELETE FROM auth_session")
    suspend fun clearSession()
}