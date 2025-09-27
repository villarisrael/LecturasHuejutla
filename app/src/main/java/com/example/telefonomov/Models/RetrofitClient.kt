package com.example.telefonomov.Models

import android.content.Context
import android.util.Log
import com.example.telefonomov.Configuraciones.ConfigPreferences
import com.example.telefonomov.Task.ApiService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private var retrofitInstance: ApiService? = null

    /**
     * Inicializa Retrofit con la URL obtenida desde las preferencias de configuración.
     * Este método debe llamarse antes de usar la instancia.
     */


    fun initialize(context: Context) {
        val configPreferences = ConfigPreferences(context)
        val urlFromConfig = configPreferences.getUrl()  // Obtén la URL dinámica desde las preferencias

        val gson: Gson = GsonBuilder()
            .setLenient()  // Permite JSON más flexible
            .disableHtmlEscaping()  // Evita el escape de caracteres especiales

            .create()

        // Configura el interceptor para logs
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Configura el cliente HTTP con el interceptor
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()

        // Crea Retrofit con la URL dinámica y el cliente configurado
        retrofitInstance = Retrofit.Builder()
            .baseUrl(urlFromConfig)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }

    /**
     * Obtiene la instancia de ApiService.
     * Asegúrate de haber llamado `initialize(context)` antes de usar este método.
     */
    val instance: ApiService
        get() = retrofitInstance
            ?: throw IllegalStateException("RetrofitClient no ha sido inicializado. Llama a initialize(context) primero.")
}
