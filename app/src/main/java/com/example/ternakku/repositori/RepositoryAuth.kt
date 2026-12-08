package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.ErrorResponse
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.modeldata.RegisterResponse
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import java.io.IOException

interface RepositoryAuth {
    val tokenFlow: Flow<String?>
    val usernameFlow: Flow<String?>
    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse>
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApiTernak: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    override val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> {
        return try {
            val response = serviceApiTernak.register(
                RegisterRequest(username = username.trim(), email = email.trim(), password = password)
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(Exception(parseApiError(response)))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat registrasi"))
        }
    }

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = serviceApiTernak.login(
                LoginRequest(email = email.trim(), password = password)
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                tokenManager.saveSession(
                    token = body.token,
                    userId = body.user.id,
                    username = body.user.username
                )
                Result.success(body)
            } else {
                Result.failure(Exception(parseApiError(response)))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat login"))
        }
    }

    override suspend fun logout() {
        tokenManager.clearSession()
    }
}

internal fun <T> parseApiError(response: Response<T>): String {
    val rawError = response.errorBody()?.string()
    if (!rawError.isNullOrBlank()) {
        try {
            val errorObj = Gson().fromJson(rawError, ErrorResponse::class.java)
            if (!errorObj?.message.isNullOrBlank()) {
                return errorObj.message!!
            }
            val firstValidationMsg = errorObj?.errors?.firstOrNull()?.msg
            if (!firstValidationMsg.isNullOrBlank()) {
                return firstValidationMsg
            }
        } catch (_: Exception) {
            // Abaikan jika errorBody bukan JSON standar
        }
    }
    return "Permintaan gagal (kode ${response.code()})"
}
