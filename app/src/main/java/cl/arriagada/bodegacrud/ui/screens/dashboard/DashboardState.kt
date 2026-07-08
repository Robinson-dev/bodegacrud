package cl.arriagada.bodegacrud.ui.screens.dashboard

import cl.arriagada.bodegacrud.data.local.entity.BodegaEntity

data class DashboardState(
    val bodegas: List<BodegaEntity> = emptyList(),
    val selectedBodega: BodegaEntity? = null,
    val lowStockProductCount: Int = 0,
    val isSyncing: Boolean = false
)