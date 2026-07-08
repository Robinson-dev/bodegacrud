package cl.arriagada.bodegacrud.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.arriagada.bodegacrud.data.local.dao.SessionDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    sessionDao: SessionDao
) : ViewModel() {

    // This state will now react to any change in the session table.
    val state: StateFlow<MainState> = sessionDao.getSession().map { session ->
        // The first emission might be null, but we'll eventually get the session status
        // We determine the auth state based on whether the session object is null or not.
        MainState(isLoading = false, isAuthenticated = session != null)
    }.stateIn(
        scope = viewModelScope,
        // Keep the upstream flow active for 5 seconds to avoid restarting it on minor config changes.
        started = SharingStarted.WhileSubscribed(5000),
        // The initial state is loading, so the UI can show a spinner.
        initialValue = MainState(isLoading = true)
    )
}