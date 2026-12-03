package com.b2511510002.akademik.api

import com.b2511510002.akademik.model.MahasiswaDetailResponse
import com.b2511510002.akademik.model.MahasiswaRequest
import com.b2511510002.akademik.model.MahasiswaResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiInterface {
    @GET("mahasiswa.php")
    suspend fun getDaftarMahasiswa(): Response<MahasiswaResponse>

    @GET("mahasiswa.php")
    suspend fun searchMahasiswa(@Query("search") keyword: String): Response<MahasiswaResponse>

    @GET("mahasiswa.php")
    suspend fun getDetailMahasiswa(@Query("id") id: String): Response<MahasiswaDetailResponse>

    @POST("mahasiswa.php")
    suspend fun tambahMahasiswa(@Body request: MahasiswaRequest): Response<MahasiswaResponse>

    @PUT("mahasiswa.php")
    suspend fun updateMahasiswa(
        @Query("id") id: String,
        @Body request: MahasiswaRequest
    ): Response<MahasiswaResponse>

    @DELETE("mahasiswa.php")
    suspend fun hapusMahasiswa(@Query("id") id: String): Response<MahasiswaResponse>
}