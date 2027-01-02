package com.ziademad.in_time.ui.signing.utils

import android.content.Context
import com.ziademad.in_time.R
import com.ziademad.in_time.domain.model.auth.AuthError

fun AuthError.toDisplayMessage(context: Context): String = when (val error = this) {
    AuthError.EmailNotRegistered -> context.getString(R.string.email_not_registered)
    AuthError.WrongPassword -> context.getString(R.string.wrong_password)
    AuthError.AccountNotActivated -> context.getString(R.string.auth_account_not_activated)
    AuthError.EmailAlreadyExists -> context.getString(R.string.this_email_already_exists)
    AuthError.PasswordMustBeDifferent ->
        context.getString(R.string.must_be_different_from_the_current_password)

    AuthError.InvalidOtp -> context.getString(R.string.auth_invalid_otp)
    AuthError.Unauthorized -> context.getString(R.string.auth_session_expired)
    AuthError.Network -> context.getString(R.string.auth_network_error)
    is AuthError.Validation -> error.message
    is AuthError.Server -> error.message
    is AuthError.Unknown -> error.message?.takeIf(String::isNotBlank)
        ?: context.getString(R.string.auth_generic_error)
}
