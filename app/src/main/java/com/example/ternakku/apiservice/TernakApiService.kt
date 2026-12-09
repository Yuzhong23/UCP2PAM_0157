package com.example.ternakku.apiservice

import com.example.ternakku.model.DeleteHewanResponse
import com.example.ternakku.model.HewanDetailResponse
import com.example.ternakku.model.HewanListResponse
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.LoginResponse
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TernakApiService {

    // Auth
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Katalog Hewan (Wajib Header Authorization Bearer Token)
    @GET("hewan")
    suspend fun getAllHewan(
        @Header("Authorization") token: String
    ): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<HewanDetailResponse>

    @POST("hewan")
    suspend fun createHewan(
        @Header("Authorization") token: String,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<DeleteHewanResponse>
}