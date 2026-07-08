package cl.arriagada.bodegacrud.domain.repository

import cl.arriagada.bodegacrud.util.Resource
import kotlinx.coroutines.flow.Flow

interface SyncRepository {
    fun downloadInitialData(companyId: String): Flow<Resource<Unit>>
}