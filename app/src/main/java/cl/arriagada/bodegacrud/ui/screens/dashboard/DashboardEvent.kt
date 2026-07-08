package cl.arriagada.bodegacrud.ui.screens.dashboard

import cl.arriagada.bodegacrud.data.local.entity.BodegaEntity

sealed class DashboardEvent {
    data class OnBodegaSelected(val bodega: BodegaEntity) : DashboardEvent()
    object OnSyncClicked : DashboardEvent()
    object OnLogoutClicked : DashboardEvent()
}