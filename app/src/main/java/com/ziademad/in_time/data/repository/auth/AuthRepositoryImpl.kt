package com.ziademad.in_time.data.repository.auth

import com.google.gson.Gson
import com.ziademad.in_time.data.local.session.SessionManager
import com.ziademad.in_time.data.remote.dto.auth.sign_in.SignInRequestDto
import com.ziademad.in_time.domain.model.auth.AuthSession
import com.ziademad.in_time.domain.repository.auth.AuthRepository
import com.ziademad.in_time.network.InTimeApi

class AuthRepositoryImpl(
    private val apiService: InTimeApiService,
    private val sessionManager: SessionManager,
    private val gson: Gson = Gson()
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<AuthSession> {
        return try {
            val response = apiService.signIn(SignInRequest(email = email, password = password))

            if (response.isSuccessful) {
                val body = response.body()
                val accessToken = body?.accessToken
                val refreshToken = body?.refreshToken

                if (body?.success == true && !accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()) {
                    sessionManager.saveTokens(accessToken, refreshToken)
                    Result.success(
                        AuthSession(
                            accessToken = accessToken,
                            refreshToken = refreshToken
                        )
                    )
                } else {
                    Result.failure(Exception(body?.message ?: "Sign in failed"))
                }
            } else {
                val errorJson = response.errorBody()?.string()
                val errorBody = errorJson?.let {
                    runCatching { gson.fromJson(it, SignInResponse::class.java) }.getOrNull()
                }
                Result.failure(Exception(errorBody?.message ?: "HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}