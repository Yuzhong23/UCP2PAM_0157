package com.example.ternakku.repositori

import com.example.ternakku.apiservice.RetrofitClient
import com.example.ternakku.apiservice.TernakApiService
import com.example.ternakku.local.TokenManager
import com.example.ternakku.model.DeleteHewanResponse
import com.example.ternakku.model.HewanDetailResponse
import com.example.ternakku.model.HewanListResponse
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.LoginResponse
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.model.RegisterResponse
import retrofit2.Response

class TernakRepository(
    private val tokenManager: TokenManager,
    private val apiService: TernakApiService = RetrofitClient.apiService
) {

    private fun getBearerToken(): String {
        val token = tokenManager.getToken() ?: ""
        return "Bearer $token"
    }

    // Session & Token
    fun saveSession(token: String, username: String) = tokenManager.saveSession(token, username)
    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    fun getUsername(): String? = tokenManager.getUsername()
    fun logout() = tokenManager.clearSession()

    // Auth API
    suspend fun login(email: String, password: String): Response<LoginResponse> {
        return apiService.login(LoginRequest(email, password))
    }

    suspend fun register(username: String, email: String, password: String): Response<RegisterResponse> {
        return apiService.register(RegisterRequest(username, email, password))
    }

    // Hewan API (Authorization Bearer Token)
    suspend fun getAllHewan(): Response<HewanListResponse> {
        return apiService.getAllHewan(getBearerToken())
    }

    suspend fun getHewanById(id: Int): Response<HewanDetailResponse> {
        return apiService.getHewanById(getBearerToken(), id)
    }

    suspend fun createHewan(request: HewanRequest): Response<HewanDetailResponse> {
        return apiService.createHewan(getBearerToken(), request)
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Response<HewanDetailResponse> {
        return apiService.updateHewan(getBearerToken(), id, request)
    }

    suspend fun deleteHewan(id: Int): Response<DeleteHewanResponse> {
        return apiService.deleteHewan(getBearerToken(), id)
    }
}