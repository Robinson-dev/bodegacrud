package cl.arriagada.bodegacrud.data.repository

import cl.arriagada.bodegacrud.data.local.dao.SessionDao
import cl.arriagada.bodegacrud.data.local.dao.UsuarioDao
import cl.arriagada.bodegacrud.data.local.entity.SessionEntity
import cl.arriagada.bodegacrud.data.local.entity.UsuarioEntity
import cl.arriagada.bodegacrud.domain.repository.AuthRepository
import cl.arriagada.bodegacrud.domain.repository.SyncRepository
import cl.arriagada.bodegacrud.util.Resource
import io.github.supabase.SupabaseClient
import io.github.supabase.gotrue.auth
import io.github.supabase.gotrue.providers.builtin.Email
import io.github.supabase.postgrest.postgrest
import io.github.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.util.Date
import java.util.UUID
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val sessionDao: SessionDao,
    private val usuarioDao: UsuarioDao,
    private val syncRepository: SyncRepository
) : AuthRepository {

    override suspend fun login(email: String, password: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val session = supabaseClient.auth.signInWith(Email) { 
                this.email = email
                this.password = password
            }
            val user = supabaseClient.postgrest.from("usuarios")
                .select(Columns.ALL) { filter {
                    eq("user_id", session.user?.id!!)
                }}.single().decodeAs<UsuarioEntity>()

            sessionDao.saveSession(SessionEntity(
                accessToken = session.accessToken,
                userId = user.user_id,
                userEmail = user.email,
                companyId = user.company_id
            ))
            
            // Initial Sync
            syncRepository.downloadInitialData(user.company_id).first()

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "An unexpected error occurred"))
        }
    }

    override suspend fun signUp(
        email: String,
        password: String,
        companyName: String,
        companySector: String
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val session = supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }

            val companyId = UUID.randomUUID().toString()
            val now = Date()
            val newCompany = mapOf(
                "company_id" to companyId,
                "name" to companyName,
                "rubro" to companySector,
                "created_at" to now.toInstant().toString(),
                "updated_at" to now.toInstant().toString(),
                "synced" to true,
            )
            supabaseClient.postgrest.from("empresas").insert(newCompany)

            val newWarehouse = mapOf(
                "warehouse_id" to UUID.randomUUID().toString(), 
                "company_id" to companyId, 
                "name" to "Bodega Principal",
                "created_at" to now.toInstant().toString(),
                "updated_at" to now.toInstant().toString(),
                "synced" to true,
            )
            supabaseClient.postgrest.from("bodegas").insert(newWarehouse)

            val newUser = session.user?.id?.let { userId ->
                UsuarioEntity(user_id = userId, company_id = companyId, email = email, name = email, role = "ADMIN")
            }
            newUser?.let { user ->
                val newUserMap = mapOf(
                    "user_id" to user.user_id,
                    "company_id" to user.company_id,
                    "email" to user.email,
                    "name" to user.name,
                    "role" to user.role,
                    "created_at" to now.toInstant().toString(),
                    "updated_at" to now.toInstant().toString(),
                    "synced" to true
                )
                supabaseClient.postgrest.from("usuarios").insert(newUserMap)
                usuarioDao.insert(user)
                sessionDao.saveSession(SessionEntity(
                    accessToken = session.accessToken,
                    userId = user.user_id,
                    userEmail = user.email,
                    companyId = user.company_id
                ))
                
                // Initial Sync
                syncRepository.downloadInitialData(user.company_id).first()
            }

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "An unexpected error occurred"))
        }
    }

    override suspend fun logout() {
        try {
            supabaseClient.auth.signOut()
            sessionDao.clearSession()
        } catch (e: Exception) {
            // Handle potential errors, e.g., network issues
        }
    }
}