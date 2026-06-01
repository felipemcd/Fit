package com.example.fit

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Classe de Dados que representa o Exercício vindo da API
data class ExercicioDTO(
    val name: String,
    val bodyPart: String
)

interface ApiService {
    @GET("exercises") // Ponto de acesso fictício/simulado para a listagem
    suspend fun getExercicios(): List<ExercicioDTO>
}

// Objeto Singleton do Retrofit para gerenciar a conexão
object RetrofitClient {
    private const val BASE_URL = "https://api.exercicios.com/" // URL base configurada

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}