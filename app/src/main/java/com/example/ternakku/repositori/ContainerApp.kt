package com.example.ternakku.repositori

import android.app.Application
import android.content.Context
import com.example.ternakku.apiservice.AuthInterceptor
import com.example.ternakku.apiservice.ServiceApiTernak
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface AppContainer {
    val tokenManager: TokenManager
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
}

class DefaultAppContainer(context: Context) : AppContainer {

    // 10.0.2.2 mengarah ke localhost laptop dari Android Emulator.
    // Jika tes di HP fisik, ganti dengan IP lokal laptop (mis. http://192.168.1.10:3000/api/v1/)
    private val baseUrl = "http://192.168.110.209:3000/api/v1/"

    override val tokenManager: TokenManager by lazy {
        TokenManager(context)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val serviceApiTernak: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(
            serviceApiTernak = serviceApiTernak,
            tokenManager = tokenManager
        )
    }

    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(
            serviceApiTernak = serviceApiTernak
        )
    }
}

class AplikasiTernak : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
