package com.ziademad.in_time.data.repository.auth

import com.google.gson.Gson
import com.ziademad.in_time.data.local.session.SessionManager
import com.ziademad.in_time.data.remote.dto.auth.sign_in.SignInRequestDto
import com.ziademad.in_time.data.remote.dto.auth.sign_in.SignInResponseDto
import com.ziademad.in_time.data.remote.dto.auth.sign_in.toDomain
import com.ziademad.in_time.data.remote.dto.auth.sign_up.SignUpRequestDto
import com.ziademad.in_time.data.remote.dto.auth.sign_up.SignUpResponseDto
import com.ziademad.in_time.domain.model.auth.AuthSession
import com.ziademad.in_time.domain.repository.auth.AuthRepository
import com.ziademad.in_time.network.InTimeApiServices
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
                    Result.failure(Exception(body?.message ?: "Sign in failed"))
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

    override suspend fun signUp(name: String, email: String, phone:String, password: String): Result<String> {
        return try {
            val response = apiService.signUp(
                SignUpRequestDto(name = name, email = email, phone = phone, password = password))

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.message == "check your mail to activate your account") {
                    Result.success("Success")
                } else {
                    Result.failure(Exception("Sign up failed"))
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
}