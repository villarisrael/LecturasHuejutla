package com.example.telefonomov

import DBHelper
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.telefonomov.Configuraciones.ConfigPreferences
import com.example.telefonomov.Task.ApiService
import com.google.gson.GsonBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.logging.HttpLoggingInterceptor

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException



class EnviarDatosActivity : AppCompatActivity() {

    private lateinit var apiService: ApiService
    private lateinit var statusTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_envidar_datos)




        // Referencias de UI
        val sendButton: Button = findViewById(R.id.btn_send)
        statusTextView = findViewById(R.id.tv_status)

        // Evento del botón de enviar
        sendButton.setOnClickListener {
            enviarDatos()

        }
    }



    private fun enviarDatos() {
        Log.i("Mi mensaje", "llegue a enviar datos")
        val configPreferences = ConfigPreferences(this)
        val url = configPreferences.getUrl() + "/api/RecibirLecturas/GetLecturas"
        Log.i("Mi mensaje", "esta es la url"+url)
        // Obtener instancia de DBHelper
        val dbHelper = DBHelper(this)

        // Convertir los datos de la tabla 'lecturas' a JSON
        val jsonLecturas = dbHelper.convertirLecturasAJson(this)
        Log.i("Mi mensaje",jsonLecturas)
         // Convierte el String JSON a JSONObject

        // Ejecutar la solicitud en un hilo de IO
        sendJsonWithOkHttp(url, jsonLecturas)
    }

    fun sendJsonWithOkHttp(url: String, jsonArray: String) {
        val client = OkHttpClient()

        // Crea el cuerpo de la solicitud
        val requestBody = RequestBody.create(
            "application/json; charset=utf-8".toMediaTypeOrNull(),
            jsonArray // Enviar el JSONArray directamente como String
        )

        // Construir la solicitud HTTP
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("Error", "Error en la solicitud: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        Log.e("Error", "Error en la respuesta: ${it.code}")
                    } else {
                        Log.i("Éxito", "Respuesta exitosa: ${it.body?.string()}")
                        statusTextView.setText("Lecturas procesadas correctamente")
                    }
                }
            }
        })
    }

}