package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.UnauthorizedException
import kotlinx.coroutines.launch

private val DATE_REGEX = Regex("""^\d{4}-\d{2}-\d{2}$""")

internal fun validasiDetailHewan(detail: DetailHewan): Boolean {
    val hargaValid = (detail.harga.trim().toIntOrNull() ?: 0) > 0
    val tanggal = detail.tanggalLahir.trim()
    val tanggalValid = tanggal.isEmpty() || DATE_REGEX.matches(tanggal)
    val statusValid = detail.status == "tersedia" || detail.status == "terjual"

    return detail.nama.isNotBlank() &&
        detail.jenis.isNotBlank() &&
        hargaValid &&
        tanggalValid &&
        statusValid
}

class EntryViewModel(
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isSaved by mutableStateOf(false)
        private set

    var isSessionExpired by mutableStateOf(false)
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiDetailHewan(detailHewan)
        )
        errorMessage = null
    }

    fun simpanHewan() {
        if (!validasiDetailHewan(uiStateHewan.detailHewan)) {
            errorMessage = "Periksa kembali data input (harga > 0, format tanggal YYYY-MM-DD)"
            return
        }

        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            val result = repositoryHewan.createHewan(uiStateHewan.detailHewan.toHewanRequest())
            result.onSuccess {
                isSaving = false
                isSaved = true
            }.onFailure { err ->
                isSaving = false
                if (err is UnauthorizedException) {
                    isSessionExpired = true
                } else {
                    errorMessage = err.message ?: "Gagal menambah data hewan"
                }
            }
        }
    }
}
