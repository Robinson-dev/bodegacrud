package cl.arriagada.bodegacrud.data.repository

import cl.arriagada.bodegacrud.data.local.dao.BodegaDao
import cl.arriagada.bodegacrud.data.local.entity.BodegaEntity
import cl.arriagada.bodegacrud.domain.repository.SyncRepository
import cl.arriagada.bodegacrud.util.Resource
import io.github.supabase.SupabaseClient
import io.github.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SyncRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val bodegaDao: BodegaDao
) : SyncRepository {

    override fun downloadInitialData(companyId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            // Download bodegas from Supabase
            val remoteBodegas = supabaseClient.postgrest.from("bodegas").select() { 
                filter {
                    eq("company_id", companyId)
                }
            }.decodeList<BodegaEntity>()

            // Save bodegas to local database
            remoteBodegas.forEach { bodegaDao.insert(it) }

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "An unexpected error occurred during initial sync"))
        }
    }
}