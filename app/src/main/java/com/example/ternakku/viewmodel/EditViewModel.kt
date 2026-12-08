package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.modeldata.toUiStateHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.UnauthorizedException
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle["hewanId"])

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isUpdated by mutableStateOf(false)
        private set

    var isSessionExpired by mutableStateOf(false)
        private set

    init {
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = repositoryHewan.getHewanById(hewanId)
            result.onSuccess { hewan ->
                val detail = hewan.toUiStateHewan()
                uiStateHewan = detail.copy(
                    isEntryValid = validasiDetailHewan(detail.detailHewan)
                )
                isLoading = false
            }.onFailure { err ->
                isLoading = false
                if (err is UnauthorizedException) {
                    isSessionExpired = true
                } else {
                    errorMessage = err.message ?: "Gagal memuat data hewan"
                }
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiDetailHewan(detailHewan)
        )
        errorMessage = null
    }

    fun updateHewan() {
        if (!validasiDetailHewan(uiStateHewan.detailHewan)) {
            errorMessage = "Periksa kembali data input (harga > 0, format tanggal YYYY-MM-DD)"
            return
        }

        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            val result = repositoryHewan.updateHewan(
                id = hewanId,
                request = uiStateHewan.detailHewan.toHewanRequest()
            )
            result.onSuccess {
                isSaving = false
                isUpdated = true
            }.onFailure { err ->
                isSaving = false
                if (err is UnauthorizedException) {
                    isSessionExpired = true
                } else {
                    errorMessage = err.message ?: "Gagal memperbarui data hewan"
                }
            }
        }
    }
}
