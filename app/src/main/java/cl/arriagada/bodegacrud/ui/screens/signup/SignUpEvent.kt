package cl.arriagada.bodegacrud.ui.screens.signup

sealed class SignUpEvent {
    data class EmailChanged(val email: String) : SignUpEvent()
    data class PasswordChanged(val password: String) : SignUpEvent()
    data class ConfirmPasswordChanged(val confirmPassword: String) : SignUpEvent()
    data class CompanyNameChanged(val companyName: String) : SignUpEvent()
    data class CompanySectorChanged(val companySector: String) : SignUpEvent()
    object SignUp : SignUpEvent()
}