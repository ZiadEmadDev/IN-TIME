package com.ziademad.in_time.data.repository.auth

import com.google.gson.Gson
import com.ziademad.in_time.data.remote.dto.auth.activate_account.ActivateAccountRequestDto
import com.ziademad.in_time.data.remote.dto.auth.activate_account.ActivateAccountResponseDto
import com.ziademad.in_time.data.remote.dto.auth.forget_password.ForgetPasswordRequestDto
import com.ziademad.in_time.data.remote.dto.auth.forget_password.ForgetPasswordResponseDto
import com.ziademad.in_time.data.remote.dto.auth.refresh_token.RefreshTokenRequestDto
import com.ziademad.in_time.data.remote.dto.auth.resend_activation_code.ResendActivationCodeRequestDto
import com.ziademad.in_time.data.remote.dto.auth.resend_activation_code.ResendActivationCodeResponseDto
import com.ziademad.in_time.data.remote.dto.auth.reset_password.ResetPasswordRequestDto
import com.ziademad.in_time.data.remote.dto.auth.reset_password.ResetPasswordResponseDto
import com.ziademad.in_time.data.remote.dto.auth.sign_in.SignInRequestDto
import com.ziademad.in_time.data.remote.dto.auth.sign_in.SignInResponseDto
import com.ziademad.in_time.data.remote.dto.auth.sign_in.toDomain
import com.ziademad.in_time.data.remote.dto.auth.sign_up.SignUpRequestDto
import com.ziademad.in_time.data.remote.dto.auth.sign_up.SignUpResponseDto
import com.ziademad.in_time.domain.model.auth.AuthError
import com.ziademad.in_time.domain.model.auth.AuthErrorException
import com.ziademad.in_time.domain.model.auth.AuthSession
import com.ziademad.in_time.domain.model.auth.SessionRefreshResult
import com.ziademad.in_time.domain.repository.auth.AuthRepository
import com.ziademad.in_time.domain.repository.session.SessionRepository
import com.ziademad.in_time.network.api.InTimeApiServices
import com.ziademad.in_time.network.profile.change_password.ChangePasswordRequest
import com.ziademad.in_time.network.profile.change_password.ChangePasswordResponse
import kotlinx.coroutines.CancellationException
import java.io.IOException

class AuthRepositoryImpl(
    private val apiService: InTimeApiServices,
    private val sessionRepository: SessionRepository,
    private val gson: Gson = Gson()
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<AuthSession> =
        safeApiCall {
            val response = apiService.signIn(SignInRequestDto(email = email, password = password))
            if (!response.isSuccessful) {
                return@safeApiCall serverFailure(
                    parseError(response.errorBody()?.string(), SignInResponseDto::class.java),
                    response.code()
                )
            }

            val body = response.body()
            val session = body?.toDomain()
                ?: return@safeApiCall serverFailure(
                    body?.message ?: "Sign in failed. Please try again."
                )

            sessionRepository.saveTokens(session.accessToken, session.refreshToken)
            Result.success(session)
        }

    override suspend fun signUp(
        name: String,
        email: String,
        phone: String,
        password: String
    ): Result<String> = safeApiCall {
        val response = apiService.signUp(
            SignUpRequestDto(name = name, email = email, phone = phone, password = password)
        )
        if (!response.isSuccessful) {
            return@safeApiCall serverFailure(
                parseError(response.errorBody()?.string(), SignUpResponseDto::class.java),
                response.code()
            )
        }

        val body = response.body()
        if (body?.success == true) {
            Result.success(body.message ?: "Your account was created. Activate it to continue.")
        } else {
            serverFailure(body?.message ?: "Sign up failed. Please try again.")
        }
    }

    override suspend fun forgetPassword(email: String): Result<String> = safeApiCall {
        val response = apiService.forgetPassword(ForgetPasswordRequestDto(email = email))
        if (!response.isSuccessful) {
            return@safeApiCall serverFailure(
                parseError(response.errorBody()?.string(), ForgetPasswordResponseDto::class.java),
                response.code()
            )
        }

        val body = response.body()
        if (body?.success == true) {
            Result.success(body.message ?: "Password reset code sent.")
        } else {
            serverFailure(body?.message ?: "Unable to send the password reset code.")
        }
    }

    override suspend fun activeAccount(code: String, email: String): Result<String> = safeApiCall {
        val response = apiService.activeAccount(code, ActivateAccountRequestDto(email = email))
        if (!response.isSuccessful) {
            return@safeApiCall serverFailure(
                parseError(response.errorBody()?.string(), ActivateAccountResponseDto::class.java),
                response.code()
            )
        }

        val body = response.body()
        if (body?.success == true) {
            Result.success(body.message)
        } else {
            serverFailure(body?.message ?: "Unable to activate the account.")
        }
    }

    override suspend fun resendActivationCode(email: String, password: String): Result<String> =
        safeApiCall {
            val response = apiService.resendActivationCode(
                ResendActivationCodeRequestDto(email = email, password = password)
            )
            if (!response.isSuccessful) {
                return@safeApiCall serverFailure(
                    parseError(
                        response.errorBody()?.string(),
                        ResendActivationCodeResponseDto::class.java
                    ),
                    response.code()
                )
            }

            val body = response.body()
            if (body?.success == true) {
                Result.success(body.message)
            } else {
                serverFailure(body?.message ?: "Unable to resend the activation code.")
            }
        }

    override suspend fun resetPassword(
        code: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Result<String> = safeApiCall {
        val response = apiService.resetPassword(
            code,
            ResetPasswordRequestDto(
                email = email,
                password = password,
                confirmPassword = confirmPassword
            )
        )
        if (!response.isSuccessful) {
            return@safeApiCall serverFailure(
                parseError(response.errorBody()?.string(), ResetPasswordResponseDto::class.java),
                response.code()
            )
        }

        val body = response.body()
        if (body?.success.equals("true", ignoreCase = true)) {
            Result.success(body?.message ?: "Password reset successfully.")
        } else {
            serverFailure(body?.message ?: "Unable to reset the password.")
        }
    }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Result<Unit> = safeApiCall {
        val accessToken = sessionRepository.getAccessToken()
            ?: return@safeApiCall Result.failure(AuthErrorException(AuthError.Unauthorized))

        val response = apiService.changePassword(
            "Bearer $accessToken",
            ChangePasswordRequest(
                oldPassword = currentPassword,
                newPassword = newPassword,
                confirmPassword = confirmPassword
            )
        )

        if (!response.isSuccessful) {
            return@safeApiCall serverFailure(
                parseError(response.errorBody()?.string(), ChangePasswordResponse::class.java),
                response.code()
            )
        }

        val body = response.body()
        if (body?.success == true) {
            Result.success(Unit)
        } else {
            serverFailure(body?.message ?: "Unable to change the password.")
        }
    }

    override suspend fun refreshSession(refreshToken: String): SessionRefreshResult {
        return try {
            val response = apiService.refreshToken(RefreshTokenRequestDto(refreshToken))
            if (!response.isSuccessful) {
                return if (response.code() == 401 || response.code() == 403) {
                    SessionRefreshResult.InvalidRefreshToken
                } else {
                    SessionRefreshResult.TemporaryFailure(
                        IOException("Session refresh failed with HTTP ${response.code()}.")
                    )
                }
            }

            val body = response.body()
                ?: return SessionRefreshResult.TemporaryFailure(
                    IllegalStateException("The refresh endpoint returned an empty response.")
                )

            if (!body.success) return SessionRefreshResult.InvalidRefreshToken

            val newAccessToken = body.newAccessToken
            val newRefreshToken = body.newRefreshToken
            if (newAccessToken.isBlank() || newRefreshToken.isBlank()) {
                return SessionRefreshResult.TemporaryFailure(
                    IllegalStateException("The refresh endpoint returned incomplete tokens.")
                )
            }

            sessionRepository.saveTokens(newAccessToken, newRefreshToken)
            SessionRefreshResult.Refreshed
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            SessionRefreshResult.TemporaryFailure(exception)
        }
    }

    private suspend fun <T> safeApiCall(block: suspend () -> Result<T>): Result<T> {
        return try {
            block()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: IOException) {
            Result.failure(AuthErrorException(AuthError.Network))
        } catch (exception: AuthErrorException) {
            Result.failure(exception)
        } catch (exception: Exception) {
            Result.failure(AuthErrorException(AuthError.Unknown(exception.message)))
        }
    }

    private fun <T> serverFailure(message: String?, statusCode: Int? = null): Result<T> {
        val normalizedMessage = message?.trim()?.lowercase()
        val error = when (normalizedMessage) {
            "user not registered" -> AuthError.EmailNotRegistered
            "wrong password" -> AuthError.WrongPassword
            "you have to activate your account first" -> AuthError.AccountNotActivated
            "this email already exists" -> AuthError.EmailAlreadyExists
            "\"newpassword\" contains an invalid value" -> AuthError.PasswordMustBeDifferent
            "invalid otp", "invalid otp code", "wrong otp", "invalid verification code" ->
                AuthError.InvalidOtp

            else -> when (statusCode) {
                401, 403 -> AuthError.Unauthorized
                else -> AuthError.Server(message ?: "Request failed. Please try again.")
            }
        }
        return Result.failure(AuthErrorException(error))
    }

    private fun <T> parseError(json: String?, type: Class<T>): String? {
        if (json.isNullOrBlank()) return null
        return runCatching { gson.fromJson(json, type) }
            .getOrNull()
            ?.let { parsed ->
                when (parsed) {
                    is SignInResponseDto -> parsed.message
                    is SignUpResponseDto -> parsed.message
                    is ForgetPasswordResponseDto -> parsed.message
                    is ActivateAccountResponseDto -> parsed.message
                    is ResendActivationCodeResponseDto -> parsed.message
                    is ResetPasswordResponseDto -> parsed.message
                    is ChangePasswordResponse -> parsed.message
                    else -> null
                }
            }
    }
}
