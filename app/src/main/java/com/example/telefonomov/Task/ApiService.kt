package com.example.telefonomov.Task

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface ApiService {
    @Headers("Content-Type: application/json")
    // Método para enviar las lecturas al servidor
    @POST("api/RecibirLecturas/GetLecturas") // Cambia la ruta según tu API
    suspend fun enviarLecturas(@Body json: String): Response<Void>
}