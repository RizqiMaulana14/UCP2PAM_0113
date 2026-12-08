package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.HewanRequest
import retrofit2.Response
import java.io.IOException

class UnauthorizedException(message: String) : Exception(message)

interface RepositoryHewan {
    suspend fun getAllHewan(): Result<List<DataHewan>>
    suspend fun getHewanById(id: Int): Result<DataHewan>
    suspend fun createHewan(request: HewanRequest): Result<DataHewan>
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<DataHewan>
    suspend fun deleteHewan(id: Int): Result<String>
}

class JaringanRepositoryHewan(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryHewan {

    override suspend fun getAllHewan(): Result<List<DataHewan>> =
        executeRequest({ serviceApiTernak.getAllHewan() }) { body ->
            body.data
        }

    override suspend fun getHewanById(id: Int): Result<DataHewan> =
        executeRequest({ serviceApiTernak.getHewanById(id) }) { body ->
            body.data ?: throw Exception("Data hewan tidak ditemukan")
        }

    override suspend fun createHewan(request: HewanRequest): Result<DataHewan> =
        executeRequest({ serviceApiTernak.createHewan(request) }) { body ->
            body.data ?: throw Exception("Data hewan gagal dibuat")
        }

    override suspend fun updateHewan(id: Int, request: HewanRequest): Result<DataHewan> =
        executeRequest({ serviceApiTernak.updateHewan(id, request) }) { body ->
            body.data ?: throw Exception("Data hewan gagal diperbarui")
        }

    override suspend fun deleteHewan(id: Int): Result<String> =
        executeRequest({ serviceApiTernak.deleteHewan(id) }) { body ->
            body.message.ifBlank { "Data hewan berhasil dihapus" }
        }

    private suspend fun <T, R> executeRequest(
        call: suspend () -> Response<T>,
        transform: (T) -> R
    ): Result<R> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(transform(body))
            } else if (response.code() == 401 || response.code() == 403) {
                Result.failure(UnauthorizedException(parseApiError(response)))
            } else {
                Result.failure(Exception(parseApiError(response)))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
