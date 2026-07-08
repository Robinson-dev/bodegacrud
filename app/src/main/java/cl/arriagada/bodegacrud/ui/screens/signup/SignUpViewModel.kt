package cl.arriagada.bodegacrud.ui.screens.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.arriagada.bodegacrud.domain.repository.AuthRepository
import cl.arriagada.bodegacrud.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SignUpState())
    val state = _state.asStateFlow()

    fun onEvent(event: SignUpEvent) {
        when (event) {
            is SignUpEvent.EmailChanged -> _state.update { it.copy(email = event.email) }
            is SignUpEvent.PasswordChanged -> _state.update { it.copy(password = event.password) }
            is SignUpEvent.ConfirmPasswordChanged -> _state.update { it.copy(confirmPassword = event.confirmPassword) }
            is SignUpEvent.CompanyNameChanged -> _state.update { it.copy(companyName = event.companyName) }
            is SignUpEvent.CompanySectorChanged -> _state.update { it.copy(companySector = event.companySector) }
            SignUpEvent.SignUp -> signUp()
        }
    }

    private fun signUp() {
        if (state.value.password != state.value.confirmPassword) {
            _state.update { it.copy(error = "Las contraseñas no coinciden") }
            return
        }

        authRepository.signUp(
            email = state.value.email,
            password = state.value.password,
            companyName = state.value.companyName,
            companySector = state.value.companySector
        ).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.update { it.copy(isLoading = true) }
                }
                is Resource.Success -> {
                    _state.update { it.copy(isLoading = false, signUpSuccess = true) }
                }
                is Resource.Error -> {
                    _state.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }.launchIn(viewModelScope)
    }
}