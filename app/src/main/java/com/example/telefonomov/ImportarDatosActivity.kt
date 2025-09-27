package com.example.telefonomov
import DBHelper
import android.app.AlertDialog
import android.content.Context
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.telefonomov.Configuraciones.ConfigPreferences
import com.example.telefonomov.Models.parseRutasXml
import com.example.telefonomov.Task.GetLecturaTask

import java.io.IOException
import java.net.InetAddress
import java.util.concurrent.CountDownLatch

class ImportarDatosActivity : AppCompatActivity() {

    private lateinit var regionSpinner: Spinner
    private lateinit var rutaSpinner: Spinner
    private lateinit var confirmarImportarButton: Button
    private lateinit var database: SQLiteDatabase
    private lateinit var connectionStatusTextView: TextView
    private val LOCATION_PERMISSION_REQUEST_CODE = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_importar_datos)

        //carga las configuraciones
        // Inicializar elementos
        regionSpinner = findViewById(R.id.regionSpinner)
        rutaSpinner = findViewById(R.id.rutaSpinner)
        confirmarImportarButton = findViewById(R.id.confirmarImportarButton)
        connectionStatusTextView = findViewById(R.id.connectionStatusTextView)
        // Cargar regiones y rutas en los Spinners
        val regiones = obtenerRegionesUnicas()
        val adapterRegiones = ArrayAdapter(this, android.R.layout.simple_spinner_item, regiones)
        regionSpinner.adapter = adapterRegiones

        // Actualizar rutas cuando se selecciona una región
        regionSpinner.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val regionSeleccionada = parent?.getItemAtPosition(position).toString()  // Obtener la región seleccionada
                val rutas = obtenerRutasPorRegion(regionSeleccionada) // Filtrar las rutas por la región seleccionada
                val adapterRutas = ArrayAdapter(this@ImportarDatosActivity, android.R.layout.simple_spinner_item, rutas)
                rutaSpinner.adapter = adapterRutas // Establecer el adaptador con las rutas filtradas
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Opcional: Acción a realizar si no se selecciona nada
            }
        })

        verificarConexionWifi()

        confirmarImportarButton.setOnClickListener {
            mostrarAdvertencia()

        }
    }

    private fun obtenerRegionesUnicas(): List<String> {
        val rutas = parseRutasXml(this) // Obtén todas las rutas
        val regionesUnicas = rutas.map { it.region }.distinct() // Extrae las regiones únicas
        Log.i("Mi mensaje", "REgiones :" +regionesUnicas.count())
        return regionesUnicas
    }

    private fun obtenerRutasPorRegion(region: String): List<String> {
        val rutas = parseRutasXml(this) // Obtén todas las rutas
        // Filtra las rutas que corresponden a la región seleccionada
        val rutasPorRegion = rutas.filter { it.region == region }.map { it.ruta }
        return rutasPorRegion
    }

    private fun mostrarAdvertencia() {
        AlertDialog.Builder(this)
            .setTitle("Advertencia")
            .setMessage("Esta acción borrará los datos anteriores. ¿Desea continuar?")
            .setPositiveButton("Sí") { _, _ ->
                inicializarBaseDatos {
                    // Terminar la actividad solo cuando inicializarBaseDatos termine
                    val sharedPreferences = getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
                    val editor = sharedPreferences.edit()
                    editor.putInt("currentLecturaId", 1)
                    editor.apply() // Asegura que los cambios se guarden
                    finish()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }


    private fun inicializarBaseDatos(onComplete: () -> Unit) {
        val regionSeleccionada = regionSpinner.selectedItem.toString()
        val rutaSeleccionada = rutaSpinner.selectedItem.toString()

        val rutas = parseRutasXml(this) // Obtén todas las rutas desde el XML
        val rutaSeleccionadaObj = rutas.firstOrNull {
            it.region == regionSeleccionada && it.ruta == rutaSeleccionada
        }

        if (rutaSeleccionadaObj != null) {
            val idRegion = rutaSeleccionadaObj.idRegion
            val idRuta = rutaSeleccionadaObj.idRuta

            Log.i("Mi Mensaje", "importar id_region: $idRegion")
            Log.i("Mi Mensaje", "importar id_ruta: $idRuta")

            val dbHelper = DBHelper(this)
            val db = dbHelper.writableDatabase
            db.execSQL("DELETE FROM Lectura")

            // Llamar a la tarea para importar lecturas
            GetLecturaTask(idRegion, idRuta, this).execute()

            db.close()

            // Ejecutar el callback al finalizar
            onComplete()
        } else {
            Toast.makeText(this, "No se encontró la ruta seleccionada.", Toast.LENGTH_SHORT).show()
            onComplete() // Asegurarse de ejecutar el callback aunque falle
        }
    }



    private fun verificarConexionWifi() {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // Obtener la red actual
        val activeNetwork = connectivityManager.activeNetworkInfo

        if (activeNetwork != null && activeNetwork.type == ConnectivityManager.TYPE_WIFI) {
            // Está conectado a una red WiFi, obtener el nombre de la red
            val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val currentWifi: WifiInfo = wifiManager.connectionInfo

            // Obtener el nombre (SSID) de la red WiFi
            val ssid = currentWifi.ssid

            // Eliminar las comillas que suelen envolver el SSID
            val cleanedSsid = ssid.replace("\"", "")

            // Mostrar en el TextView
            connectionStatusTextView.text = "Conectado a WiFi: $cleanedSsid"
            connectionStatusTextView.setBackgroundColor(Color.GREEN)
        } else {
            // No está conectado a una red WiFi
            connectionStatusTextView.text = "Desconectado"
            connectionStatusTextView.setBackgroundColor(Color.RED)
        }
    }

    // Manejar la respuesta de la solicitud de permisos
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permiso otorgado, verificar la conexión WiFi
                verificarConexionWifi()
            } else {
                // Si el permiso no fue otorgado, mostrar un mensaje
                Toast.makeText(this, "Se necesita acceso a la ubicación para obtener el nombre de la red WiFi.", Toast.LENGTH_LONG).show()
            }
        }
    }





}


