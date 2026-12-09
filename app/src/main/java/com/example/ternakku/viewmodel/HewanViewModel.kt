package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.model.Hewan
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

data class HewanUiState(
    val isLoading: Boolean = false,
    val allHewan: List<Hewan> = emptyList(),
    val filteredHewan: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null,
    val isUnauthorized: Boolean = false
)

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            actionSuccessMessage = null
        )
    }

    fun resetUnauthorized() {
        _uiState.value = _uiState.value.copy(isUnauthorized = false)
    }

    fun updateSearchQuery(query: String) {
        val currentAll = _uiState.value.allHewan
        val filtered = filterList(currentAll, query)
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            filteredHewan = filtered
        )
    }

    private fun filterList(list: List<Hewan>, query: String): List<Hewan> {
        if (query.isBlank()) return list
        val q = query.trim().lowercase()
        return list.filter {
            it.nama.lowercase().contains(q) ||
                    it.jenis.lowercase().contains(q) ||
                    it.status.lowercase().contains(q)
        }
    }

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.getAllHewan()
                if (response.code() == 401 || response.code() == 403) {
                    repository.logout()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isUnauthorized = true,
                        errorMessage = "Sesi habis atau token tidak valid. Silakan login ulang."
                    )
                    return@launch
                }

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!.data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        allHewan = data,
                        filteredHewan = filterList(data, _uiState.value.searchQuery)
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal memuat data hewan")
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"
                )
            }
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, selectedHewan = null)
            try {
                val response = repository.getHewanById(id)
                if (response.code() == 401 || response.code() == 403) {
                    repository.logout()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isUnauthorized = true
                    )
                    return@launch
                }

                if (response.isSuccessful && response.body()?.data != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedHewan = response.body()!!.data
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = parseErrorMessage(response.errorBody()?.string(), "Data hewan tidak ditemukan")
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal memuat detail: ${e.localizedMessage ?: "Periksa koneksi"}"
                )
            }
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Nama, jenis, dan harga (angka > 0) wajib diisi"
            )
            return
        }

        val tgl = tanggalLahir.trim().ifBlank { null }
        if (tgl != null && !Regex("""\d{4}-\d{2}-\d{2}""").matches(tgl)) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Format tanggal lahir harus YYYY-MM-DD (contoh: 2025-05-10)"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val request = HewanRequest(
                    nama = nama.trim(),
                    jenis = jenis.trim(),
                    tanggal_lahir = tgl,
                    harga = harga,
                    status = status
                )
                val response = repository.createHewan(request)
                if (response.code() == 401 || response.code() == 403) {
                    repository.logout()
                    _uiState.value = _uiState.value.copy(isLoading = false, isUnauthorized = true)
                    return@launch
                }

                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        actionSuccessMessage = response.body()?.message ?: "Data hewan berhasil ditambahkan"
                    )
                    loadHewan()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal menambah data hewan")
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error: ${e.localizedMessage ?: "Gagal terhubung ke server"}"
                )
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Nama, jenis, dan harga (angka > 0) wajib diisi"
            )
            return
        }

        val tgl = tanggalLahir.trim().ifBlank { null }
        if (tgl != null && !Regex("""\d{4}-\d{2}-\d{2}""").matches(tgl)) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Format tanggal lahir harus YYYY-MM-DD (contoh: 2025-05-10)"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val request = HewanRequest(
                    nama = nama.trim(),
                    jenis = jenis.trim(),
                    tanggal_lahir = tgl,
                    harga = harga,
                    status = status
                )
                val response = repository.updateHewan(id, request)
                if (response.code() == 401 || response.code() == 403) {
                    repository.logout()
                    _uiState.value = _uiState.value.copy(isLoading = false, isUnauthorized = true)
                    return@launch
                }

                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedHewan = response.body()?.data,
                        actionSuccessMessage = response.body()?.message ?: "Data hewan berhasil diperbarui"
                    )
                    loadHewan()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal memperbarui data hewan")
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error: ${e.localizedMessage ?: "Gagal terhubung ke server"}"
                )
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.deleteHewan(id)
                if (response.code() == 401 || response.code() == 403) {
                    repository.logout()
                    _uiState.value = _uiState.value.copy(isLoading = false, isUnauthorized = true)
                    return@launch
                }

                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedHewan = null,
                        actionSuccessMessage = response.body()?.message ?: "Data hewan berhasil dihapus"
                    )
                    loadHewan()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus data hewan")
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error: ${e.localizedMessage ?: "Gagal terhubung ke server"}"
                )
            }
        }
    }

    private fun parseErrorMessage(errorBody: String?, defaultMessage: String): String {
        if (errorBody.isNullOrBlank()) return defaultMessage
        return try {
            val json = JSONObject(errorBody)
            if (json.has("message")) json.getString("message") else defaultMessage
        } catch (e: Exception) {
            defaultMessage
        }
    }

    companion object {
        fun provideFactory(repository: TernakRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HewanViewModel(repository) as T
                }
            }
    }
}