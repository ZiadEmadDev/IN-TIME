package com.ziademad.in_time.data.repository.auth

import com.google.gson.Gson
import com.ziademad.in_time.data.local.session.SessionManager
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
import com.ziademad.in_time.network.api.InTimeApiServices
import kotlinx.coroutines.CancellationException

class AuthRepositoryImpl(
    private val apiService: InTimeApiServices,
    private val sessionManager: SessionManager,
    private val gson: Gson = Gson()
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<AuthSession> {
        return try {
            val response = apiService.signIn(SignInRequestDto(email = email, password = password))

            if (response.isSuccessful) {
                val body = response.body()
                val session = body?.toDomain()

                if (session == null) {
                    Result.failure(Exception(body?.message ?: "Sign In Failed, Please Try Again"))
                } else {
                    sessionManager.saveTokens(session.accessToken, session.refreshToken)
                    Result.success(session)
                }
            } else {
                val errorBody = response.errorBody()?.string()?.let { json ->
                    runCatching { gson.fromJson(json, SignInResponseDto::class.java) }.getOrNull()
                }
                Result.failure(Exception(errorBody?.message ?: "HTTP ${response.code()}"))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun signUp(name: String, email: String, phone: String, password: String): Result<String> {
        return try {
            val response = apiService.signUp(SignUpRequestDto(name = name, email = email, phone = phone, password = password))

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.message == "check your mail to activate your account") {
                    Result.success("Your Account Had Been Created, Active It Now")
                } else {
                    Result.failure(Exception("Sign Up Failed, Please Try Again"))
                }
            } else {
                val errorBody = response.errorBody()?.string()?.let { json ->
                    runCatching { gson.fromJson(json, SignUpResponseDto::class.java) }.getOrNull()
                }
                Result.failure(Exception(errorBody?.message ?: "HTTP ${response.code()}"))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun forgetPassword(email: String): Result<String> {
        return try {
            val response = apiService.forgetPassword(ForgetPasswordRequestDto(email = email))

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true) {
                    Result.success("Reset Your Password Now")
                } else {
                    Result.failure(Exception("Your Email Not Registered, Sign Up Now"))
                }
            } else {
                val errorBody = response.errorBody()?.string()?.let { json ->
                    runCatching { gson.fromJson(json, ForgetPasswordResponseDto::class.java) }.getOrNull()
                }
                Result.failure(Exception(errorBody?.message ?: "HTTP ${response.code()}"))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun activeAccount(code: String, email: String): Result<String> {
        return try {
            val response = apiService.activeAccount(code, ActivateAccountRequestDto(email = email))

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true) {
                    Result.success("Your Account Is Active, Sign In Now")
                } else {
                    Result.failure(Exception("Couldn't Active Your Account, Please Try Again"))
                }
            } else {
                val errorBody = response.errorBody()?.string()?.let { json ->
                    runCatching { gson.fromJson(json, ActivateAccountResponseDto::class.java) }.getOrNull()
                }
                Result.failure(Exception(errorBody?.message ?: "HTTP ${response.code()}"))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun resendActivationCode(email: String, password: String): Result<String> {

        return try {
            val response = apiService.resendActivationCode(ResendActivationCodeRequestDto(email = email, password = password))

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true) {
                    Result.success("Code Resent, Check Your Email Now")
                } else {
                    Result.failure(Exception("Couldn't Resend Activation Code, Please Try Again"))
                }
            } else {
                val errorBody = response.errorBody()?.string()?.let { json ->
                    runCatching { gson.fromJson(json, ResendActivationCodeResponseDto::class.java) }.getOrNull()
                }
                Result.failure(Exception(errorBody?.message ?: "HTTP ${response.code()}"))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun resetPassword(code: String, email: String, password: String, confirmPassword: String): Result<String> {

        return try {
            val response = apiService.resetPassword(code, ResetPasswordRequestDto(email = email, password = password, confirmPassword = confirmPassword))

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true.toString()) {
                    Result.success("Your Password Had Been Reset, Sign In Now")
                } else {
                    Result.failure(Exception("Couldn't Reset Password, Please Try Again"))
                }
            } else {
                val errorBody = response.errorBody()?.string()?.let { json ->
                    runCatching { gson.fromJson(json, ResetPasswordResponseDto::class.java) }.getOrNull()
                }
                Result.failure(Exception(errorBody?.message ?: "HTTP ${response.code()}"))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}