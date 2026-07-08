package cl.arriagada.bodegacrud.di

import android.content.Context
import cl.arriagada.bodegacrud.data.local.db.AppDatabase
import cl.arriagada.bodegacrud.data.repository.AuthRepositoryImpl
import cl.arriagada.bodegacrud.data.repository.SyncRepositoryImpl
import cl.arriagada.bodegacrud.domain.repository.AuthRepository
import cl.arriagada.bodegacrud.domain.repository.SyncRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.supabase.SupabaseClient
import io.github.supabase.createSupabaseClient
import io.github.supabase.gotrue.GoTrue
import io.github.supabase.postgrest.Postgrest
import io.github.supabase.realtime.Realtime
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient {
        return createSupabaseClient(
            supabaseUrl = "YOUR_SUPABASE_URL",
            supabaseKey = "YOUR_SUPABASE_ANON_KEY"
        ) {
            install(GoTrue)
            install(Postgrest)
            install(Realtime)
        }
    }

    @Provides
    @Singleton
    fun provideAuthRepository(supabaseClient: SupabaseClient, db: AppDatabase, syncRepository: SyncRepository): AuthRepository {
        return AuthRepositoryImpl(supabaseClient, db.sessionDao(), db.usuarioDao(), syncRepository)
    }
    
    @Provides
    @Singleton
    fun provideSyncRepository(supabaseClient: SupabaseClient, db: AppDatabase): SyncRepository {
        return SyncRepositoryImpl(supabaseClient, db.bodegaDao())
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    fun provideEmpresaDao(appDatabase: AppDatabase) = appDatabase.empresaDao()

    @Provides
    fun provideUsuarioDao(appDatabase: AppDatabase) = appDatabase.usuarioDao()

    @Provides
    fun provideBodegaDao(appDatabase: AppDatabase) = appDatabase.bodegaDao()

    @Provides
    fun provideProductoDao(appDatabase: AppDatabase) = appDatabase.productoDao()

    @Provides
    fun provideProveedorDao(appDatabase: AppDatabase) = appDatabase.proveedorDao()

    @Provides
    fun provideMovementDao(appDatabase: AppDatabase) = appDatabase.movementDao()

    @Provides
    fun provideSyncDao(appDatabase: AppDatabase) = appDatabase.syncDao()
    
    @Provides
    fun provideSessionDao(appDatabase: AppDatabase) = appDatabase.sessionDao()
}