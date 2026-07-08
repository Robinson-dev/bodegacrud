package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "auth_session")
data class SessionEntity(
    @PrimaryKey
    val id: Int = 1, // Singleton session
    val accessToken: String,
    val userId: String,
    val userEmail: String,
    val companyId: String
)