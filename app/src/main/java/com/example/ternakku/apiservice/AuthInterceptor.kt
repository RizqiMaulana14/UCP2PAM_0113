package com.example.ternakku.apiservice

import com.example.ternakku.repositori.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Endpoint auth (login & register) tidak perlu header token
        if (path.contains("/auth/")) {
            return chain.proceed(originalRequest)
        }

        val token = runBlocking { tokenManager.getToken() }
        val requestWithToken = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(requestWithToken)

        // Jika token tidak ada / kadaluarsa pada endpoint terproteksi, bersihkan sesi lokal
        if (response.code == 401 || response.code == 403) {
            runBlocking { tokenManager.clearSession() }
        }

        return response
    }
}
