package com.example.telefonomov.Task

import android.util.Log
import com.example.telefonomov.Models.RetrofitClient
import  kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class ApiRepository {

    // Instancia de Retrofit con ApiService
    private val apiService: ApiService = RetrofitClient.instance

    /**
     * Enviar lecturas al servidor
     * @param jsonLecturas JSON con las lecturas a enviar
     * @return Respuesta del servidor
     */
    suspend fun enviarLecturas(jsonLecturas: String): Response<Void> {
        return withContext(Dispatchers.IO) { // Asegúrate de ejecutar en un hilo de IO

            apiService.enviarLecturas(jsonLecturas)
        }
    }
}