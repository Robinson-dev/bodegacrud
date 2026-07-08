package cl.arriagada.bodegacrud.domain.repository

import cl.arriagada.bodegacrud.util.Resource
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, password: String): Flow<Resource<Unit>>
    suspend fun signUp(
        email: String,
        password: String,
        companyName: String,
        companySector: String
    ): Flow<Resource<Unit>>
    suspend fun logout()
}