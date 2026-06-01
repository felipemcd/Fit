package com.example.fit

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class ExercicioDTO(
    val name: String,
    val bodyPart: String
)

interface ExerciciosApiService {
    @GET("api/v1/exercises")
    suspend fun getExercicios(): List<ExercicioDTO>
}

object RetrofitClient {
    private const val BASE_URL = "https://664bca4e35bb1d85fa698884.mockapi.io/"

    val instance: ExerciciosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExerciciosApiService::class.java)
    }
}