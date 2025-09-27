package com.example.telefonomov.Task

import DBHelper
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.os.AsyncTask
import android.util.Log
import android.widget.Toast
import com.example.telefonomov.Configuraciones.ConfigPreferences
import com.example.telefonomov.R

import org.json.JSONArray
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class GetLecturaTask(private val region: String, private val ruta: String, private val context: Context) : AsyncTask<Void, Void, String>() {

    override fun doInBackground(vararg params: Void?): String {
        var result = ""
        try {
            // Construir la URL con los parámetros


            val configPreferences = ConfigPreferences(context)

            val urlFromConfig = configPreferences.getUrl()
            if (urlFromConfig == null) {
                Log.e("Mi Mensaje", " GetLecturaTask No se pudo obtener la URL del archivo de configuración")
                return result
            }

            // Construir la URL con los parámetros
            val urlString = "$urlFromConfig/api/Lectura/GetLecturas?region=$region&ruta=$ruta"

            Log.i("Mi mensaje", "url : $urlString")
            val url = URL(urlString)


            val urlConnection = url.openConnection() as HttpURLConnection


            urlConnection.requestMethod = "GET"
            urlConnection.connect()



            Log.i("Mi mensaje","voy a leer")
            // Leer la respuesta del servidor
            val reader = InputStreamReader(urlConnection.inputStream)
            result = reader.readText()

            reader.close()
        } catch (e: Exception) {
            Log.e("GetLecturaTask", "Error en la solicitud HTTP", e)
        }
        return result
    }

    override fun onPostExecute(result: String?) {
        super.onPostExecute(result)

        if (result.isNullOrEmpty()) {
            Log.e("GetLecturaTask", "El resultado JSON está vacío o es nulo.")
            return
        }

        try {
            val jsonArray = JSONArray(result)
            val dbHelper = DBHelper(context)
            val db = dbHelper.writableDatabase

            db.beginTransaction() // Iniciar una transacción para optimizar las inserciones masivas
            try {
                var cuantos=0;
                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.getJSONObject(i)
                    Log.i("Mi mensaje", "atributo :"+item)
                    val lote = item.optInt("lote", 0)
                    val cuenta = item.optInt("cuenta", 0)
                    val nombre = item.optString("nombre", "Desconocido")
                    val direccion = item.optString("direccion", "No disponible")
                    val penultimalectura = item.optInt("penultimalectura", 0)
                    val ultimalectura = item.optInt("ultimalectura", 0)
                    val promedio = item.optInt("promedio", 0)
                    val region = item.optString("region", "Sin región")
                    val ruta = item.optString("ruta", "Sin ruta")
                    val AdeudoAnterior = item.optDouble("adeudoAnterior", 0.0)
                    val Colonia = item.optString("colonia", "Sin colonia")
                    val Localizacion = item.optString("localizacion", "No disponible")
                    val TipoContrato = item.optString("tipoContrato", "No especificado")
                   val id_tarifa= item.optString("id_tarifa", "11")

                    val nodemedidor = item.optString("nodemedidor", "0")

                    val values = ContentValues().apply {
                        put("lote", lote)
                        put("cuenta", cuenta)
                        put("nombre", nombre)
                        put("direccion", direccion)
                        put("penultimalectura", penultimalectura)
                        put("ultimalectura", ultimalectura)
                        put("promedio", promedio)
                        put("region", region)
                        put("ruta", ruta)
                        put("colonia", Colonia)
                        put("localizacion", Localizacion)
                        put("adeudoAnterior", AdeudoAnterior)
                        put("tipoContrato", TipoContrato)
                        put("id_tarifa", id_tarifa)
                        put("nodemedidor", nodemedidor)
                        put("capturada", 0)
                    }

                    db.insert("Lectura", null, values)
                   // Log.i("Mi mensaje","1 registro insertado")
                    cuantos=i;
                }

                db.setTransactionSuccessful() // Confirmar la transacción
                Toast.makeText( context,"Registros insertados " +cuantos, Toast.LENGTH_SHORT).show()
                Log.i("Mi mensaje","Registros insertados " +cuantos )
            } finally {
                db.endTransaction()
                db.close()
            }

            Log.i("GetLecturaTask", "Todos los datos fueron insertados correctamente.")
        } catch (e: Exception) {
            Log.e("GetLecturaTask", "Error al procesar JSON o insertar en base de datos", e)
        }
    }



}
