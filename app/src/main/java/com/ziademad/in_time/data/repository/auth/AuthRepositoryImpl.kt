package com.ziademad.in_time.data.repository.auth

import com.google.gson.Gson
import com.ziademad.in_time.data.remote.dto.auth.activate_account.ActivateAccountRequestDto
import com.ziademad.in_time.data.remote.dto.auth.activate_account.ActivateAccountResponseDto
import com.ziademad.in_time.data.remote.dto.auth.forget_password.ForgetPasswordRequestDto
import com.ziademad.in_time.data.remote.dto.auth.forget_password.ForgetPasswordResponseDto
import com.ziademad.in_time.data.remote.dto.auth.resend_activation_code.ResendActivationCodeRequestDto
import com.ziademad.in_time.data.remote.dto.auth.resend_activation_code.ResendActivationCodeResponseDto
import com.ziademad.in_time.data.remote.dto.auth.reset_password.ResetPasswordRequestDto
import com.ziademad.in_time.data.remote.dto.auth.reset_password.ResetPasswordResponseDto
import com.ziademad.in_time.data.remote.dto.auth.sign_in.SignInRequestDto
import com.ziademad.in_time.data.remote.dto.auth.sign_in.SignInResponseDto
import com.ziademad.in_time.data.remote.dto.auth.sign_in.toDomain
import com.ziademad.in_time.data.remote.dto.auth.sign_up.SignUpRequestDto
import com.ziademad.in_time.data.remote.dto.auth.sign_up.SignUpResponseDto
import com.ziademad.in_time.domain.model.auth.AuthSession
import com.ziademad.in_time.domain.repository.auth.AuthRepository
import com.ziademad.in_time.domain.repository.session.SessionRepository
import com.ziademad.in_time.network.api.InTimeApiServices
import com.ziademad.in_time.network.profile.change_password.ChangePasswordRequest
import com.ziademad.in_time.network.profile.change_password.ChangePasswordResponse
import kotlinx.coroutines.CancellationException

class AuthRepositoryImpl(
    private val apiService: InTimeApiServices,
    private val sessionRepository: SessionRepository,
    private val gson: Gson = Gson()
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<AuthSession> =
        safeApiCall {
            val response = apiService.signIn(SignInRequestDto(email = email, password = password))
            if (!response.isSuccessful) {
                val error = parseError(response.errorBody()?.string(), SignInResponseDto::class.java)
                return@safeApiCall Result.failure(Exception(error ?: "HTTP ${response.code()}"))
            }

            val body = response.body()
            val session = body?.toDomain()
                ?: return@safeApiCall Result.failure(Exception(body?.message ?: "Sign in failed. Please try again."))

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
            val error = parseError(response.errorBody()?.string(), SignUpResponseDto::class.java)
            return@safeApiCall Result.failure(Exception(error ?: "HTTP ${response.code()}"))
        }

        val body = response.body()
        if (body?.success == true) {
            Result.success(body.message ?: "Your account was created. Activate it to continue.")
        } else {
            Result.failure(Exception(body?.message ?: "Sign up failed. Please try again."))
        }
    }

    override suspend fun forgetPassword(email: String): Result<String> = safeApiCall {
        val response = apiService.forgetPassword(ForgetPasswordRequestDto(email = email))
        if (!response.isSuccessful) {
            val error = parseError(response.errorBody()?.string(), ForgetPasswordResponseDto::class.java)
            return@safeApiCall Result.failure(Exception(error ?: "HTTP ${response.code()}"))
        }

        val body = response.body()
        if (body?.success == true) {
            Result.success(body.message ?: "Password reset code sent.")
        } else {
            Result.failure(Exception(body?.message ?: "Unable to send the password reset code."))
        }
    }

    override suspend fun activeAccount(code: String, email: String): Result<String> = safeApiCall {
        val response = apiService.activeAccount(code, ActivateAccountRequestDto(email = email))
        if (!response.isSuccessful) {
            val error = parseError(response.errorBody()?.string(), ActivateAccountResponseDto::class.java)
            return@safeApiCall Result.failure(Exception(error ?: "HTTP ${response.code()}"))
        }

        val body = response.body()
        if (body?.success == true) {
            Result.success(body.message)
        } else {
            Result.failure(Exception(body?.message ?: "Unable to activate the account."))
        }
    }

    override suspend fun resendActivationCode(email: String, password: String): Result<String> =
        safeApiCall {
            val response = apiService.resendActivationCode(
                ResendActivationCodeRequestDto(email = email, password = password)
            )
            if (!response.isSuccessful) {
                val error = parseError(
                    response.errorBody()?.string(),
                    ResendActivationCodeResponseDto::class.java
                )
                return@safeApiCall Result.failure(Exception(error ?: "HTTP ${response.code()}"))
            }

            val body = response.body()
            if (body?.success == true) {
                Result.success(body.message)
            } else {
                Result.failure(Exception(body?.message ?: "Unable to resend the activation code."))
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
            val error = parseError(response.errorBody()?.string(), ResetPasswordResponseDto::class.java)
            return@safeApiCall Result.failure(Exception(error ?: "HTTP ${response.code()}"))
        }

        val body = response.body()
        if (body?.success.equals("true", ignoreCase = true)) {
            Result.success(body?.message ?: "Password reset successfully.")
        } else {
            Result.failure(Exception(body?.message ?: "Unable to reset the password."))
        }
    }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Result<Unit> = safeApiCall {
        val accessToken = sessionRepository.getAccessToken()
            ?: return@safeApiCall Result.failure(Exception("Your session has expired. Please sign in again."))

        val response = apiService.changePassword(
            "Bearer $accessToken",
            ChangePasswordRequest(
                oldPassword = currentPassword,
                newPassword = newPassword,
                confirmPassword = confirmPassword
            )
        )

        if (!response.isSuccessful) {
            val error = parseError(response.errorBody()?.string(), ChangePasswordResponse::class.java)
            return@safeApiCall Result.failure(Exception(error ?: "HTTP ${response.code()}"))
        }

        val body = response.body()
        if (body?.success == true) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(body?.message ?: "Unable to change the password."))
        }
    }

    private suspend fun <T> safeApiCall(block: suspend () -> Result<T>): Result<T> {
        return try {
            block()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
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
