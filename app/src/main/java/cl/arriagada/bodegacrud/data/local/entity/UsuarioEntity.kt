package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entidad: Usuario
 * 
 * Representa un usuario que accede al sistema.
 * 
 * Tabla: usuarios
 * Relación: Muchos usuarios → Una empresa
 */
@Entity(
    tableName = "usuarios",
    foreignKeys = [
        ForeignKey(
            entity = EmpresaEntity::class,
            parentColumns = ["company_id"],
            childColumns = ["company_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("company_id"),
        Index("email", unique = true)  // Email único en toda la app (Supabase lo requiere)
    ]
)
data class UsuarioEntity(
    @PrimaryKey
    val user_id: String,           // UUID (viene de Supabase Auth)
    
    val company_id: String,        // FK → EmpresaEntity
    val email: String,             // john@empresa.com
    val name: String,              // "John Pérez"
    val role: String,              // "ADMIN", "OPERADOR"
    
    val created_at: Date = Date(),
    val updated_at: Date = Date(),
    val synced: Boolean = false,
    val synced_at: Date? = null,
)

/**
 * NOTAS:
 * 
 * 1. Email ÚNICO globalmente:
 *    - Aunque la empresa fuera multiusuario, emails no se repiten
 *    - Porque Supabase Auth lo requiere
 * 
 * 2. Roles MVP:
 *    - ADMIN: puede crear productos, config
 *    - OPERADOR: solo registrar movimientos
 *    - (Fase 3+: más roles)
 * 
 * 3. user_id vs company_id:
 *    - user_id: que genera Supabase Auth
 *    - company_id: a cuál empresa pertenece este usuario
 *    - Un usuario = una empresa (en MVP)
 *    - (Fase 3+: un usuario podría estar en múltiples empresas)
 */