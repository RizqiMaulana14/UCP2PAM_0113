package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.UnauthorizedException
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val listHewan: List<DataHewan>) : StatusUiHewan
    data class Error(val message: String) : StatusUiHewan
    data object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedStatus by mutableStateOf("semua")
        private set

    var isSessionExpired by mutableStateOf(false)
        private set

    private var semuaHewan: List<DataHewan> = emptyList()

    fun loadHewan() {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            val result = repositoryHewan.getAllHewan()
            result.onSuccess { data ->
                semuaHewan = data
                applyFilter()
            }.onFailure { err ->
                if (err is UnauthorizedException) {
                    isSessionExpired = true
                }
                statusUiHewan = StatusUiHewan.Error(
                    err.message ?: "Gagal memuat data hewan"
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applyFilter()
    }

    fun onStatusFilterChange(status: String) {
        selectedStatus = status
        applyFilter()
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            val result = repositoryHewan.deleteHewan(id)
            result.onSuccess {
                loadHewan()
            }.onFailure { err ->
                if (err is UnauthorizedException) {
                    isSessionExpired = true
                } else {
                    statusUiHewan = StatusUiHewan.Error(
                        err.message ?: "Gagal menghapus data hewan"
                    )
                }
            }
        }
    }

    private fun applyFilter() {
        val query = searchQuery.trim().lowercase()
        val filtered = semuaHewan.filter { hewan ->
            val matchQuery = query.isEmpty() ||
                hewan.nama.lowercase().contains(query) ||
                hewan.jenis.lowercase().contains(query)
            val matchStatus = selectedStatus == "semua" ||
                hewan.status.equals(selectedStatus, ignoreCase = true)
            matchQuery && matchStatus
        }
        statusUiHewan = StatusUiHewan.Success(filtered)
    }
}
