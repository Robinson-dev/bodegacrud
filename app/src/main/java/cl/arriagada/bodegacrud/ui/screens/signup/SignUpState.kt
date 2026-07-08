package cl.arriagada.bodegacrud.ui.screens.signup

data class SignUpState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val companyName: String = "",
    val companySector: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val signUpSuccess: Boolean = false
)