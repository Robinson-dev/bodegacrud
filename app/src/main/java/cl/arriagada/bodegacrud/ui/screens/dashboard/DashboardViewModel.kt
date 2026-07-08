package cl.arriagada.bodegacrud.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.arriagada.bodegacrud.data.local.dao.BodegaDao
import cl.arriagada.bodegacrud.data.local.dao.ProductoDao
import cl.arriagada.bodegacrud.data.local.dao.SessionDao
import cl.arriagada.bodegacrud.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val bodegaDao: BodegaDao,
    private val productoDao: ProductoDao,
    private val sessionDao: SessionDao,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            sessionDao.getSession().collectLatest { session ->
                if (session != null) {
                    loadBodegas(session.companyId)
                } else {
                    _state.update { DashboardState() } // Clear state on logout
                }
            }
        }
    }

    fun onEvent(event: DashboardEvent) {
        when (event) {
            is DashboardEvent.OnBodegaSelected -> {
                _state.update { it.copy(selectedBodega = event.bodega) }
                loadLowStockCount(event.bodega.warehouse_id)
            }
            DashboardEvent.OnSyncClicked -> { /* TODO: Implement sync logic */ }
            DashboardEvent.OnLogoutClicked -> {
                viewModelScope.launch {
                    authRepository.logout()
                }
            }
        }
    }

    private fun loadBodegas(companyId: String) {
        viewModelScope.launch {
            val bodegas = bodegaDao.getByCompany(companyId)
            _state.update { it.copy(bodegas = bodegas) }
            bodegas.firstOrNull()?.let {
                onEvent(DashboardEvent.OnBodegaSelected(it))
            }
        }
    }

    private fun loadLowStockCount(warehouseId: String) {
        productoDao.getLowStockProducts(warehouseId).onEach { lowStockProducts ->
            _state.update { it.copy(lowStockProductCount = lowStockProducts.size) }
        }.launchIn(viewModelScope)
    }
}