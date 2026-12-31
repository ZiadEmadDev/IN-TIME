package com.ziademad.in_time.domain.model.auth

sealed interface AuthError {
    data object EmailNotRegistered : AuthError
    data object WrongPassword : AuthError
    data object AccountNotActivated : AuthError
    data object EmailAlreadyExists : AuthError
    data object PasswordMustBeDifferent : AuthError
    data object InvalidOtp : AuthError
    data object Unauthorized : AuthError
    data object Network : AuthError
    data class Validation(val message: String) : AuthError
    data class Server(val message: String) : AuthError
    data class Unknown(val message: String?) : AuthError
}

class AuthErrorException(val authError: AuthError) : Exception()
