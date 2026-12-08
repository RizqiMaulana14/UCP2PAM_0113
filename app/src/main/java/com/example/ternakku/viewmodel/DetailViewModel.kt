package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.UnauthorizedException
import kotlinx.coroutines.launch

sealed interface StatusUiDetail {
    data class Success(val hewan: DataHewan) : StatusUiDetail
    data class Error(val message: String) : StatusUiDetail
    data object Loading : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle["hewanId"])

    var statusUiDetail: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    var isDeleting by mutableStateOf(false)
        private set

    var isDeleted by mutableStateOf(false)
        private set

    var deleteError by mutableStateOf<String?>(null)
        private set

    var isSessionExpired by mutableStateOf(false)
        private set

    fun loadDetailHewan() {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetail.Loading
            val result = repositoryHewan.getHewanById(hewanId)
            result.onSuccess { hewan ->
                statusUiDetail = StatusUiDetail.Success(hewan)
            }.onFailure { err ->
                if (err is UnauthorizedException) {
                    isSessionExpired = true
                }
                statusUiDetail = StatusUiDetail.Error(
                    err.message ?: "Gagal memuat detail hewan"
                )
            }
        }
    }

    fun hapusHewan() {
        viewModelScope.launch {
            isDeleting = true
            deleteError = null
            val result = repositoryHewan.deleteHewan(hewanId)
            result.onSuccess {
                isDeleting = false
                isDeleted = true
            }.onFailure { err ->
                isDeleting = false
                if (err is UnauthorizedException) {
                    isSessionExpired = true
                } else {
                    deleteError = err.message ?: "Gagal menghapus data hewan"
                }
            }
        }
    }
}
