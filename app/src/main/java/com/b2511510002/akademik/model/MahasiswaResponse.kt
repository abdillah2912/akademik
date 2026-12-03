package com.b2511510002.akademik.model

import com.google.gson.annotations.SerializedName

data class MahasiswaResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<Mahasiswa>? = null
)

data class Mahasiswa(
    @SerializedName("id") val id: String,
    @SerializedName("nim") val nim: String,
    @SerializedName("nama") val nama: String,
    @SerializedName("jurusan") val jurusan: String
)

data class MahasiswaDetailResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: Mahasiswa? = null
)

data class MahasiswaRequest(
    val nama: String,
    val nim: String,
    val jurusan_id: String
)
