package com.example.telefonomov

import android.Manifest
import android.app.AlertDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.telefonomov.Configuraciones.ConfigPreferences

class ConfigActivity : AppCompatActivity() {

    private lateinit var configPreferences: ConfigPreferences
    private lateinit var impresoraInput: EditText
    private lateinit var buscarImpresoraButton: Button

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_config)

        configPreferences = ConfigPreferences(this)

        // Referencias a los campos
        val urlInput = findViewById<EditText>(R.id.url_input)
        val timeoutInput = findViewById<EditText>(R.id.timeout_input)
        val maxRetriesInput = findViewById<EditText>(R.id.max_retries_input)
        val retryIntervalInput = findViewById<EditText>(R.id.retry_interval_input)
        val lecturistaInput = findViewById<EditText>(R.id.lecturista_input)
        impresoraInput = findViewById(R.id.impresora_input)
        buscarImpresoraButton = findViewById(R.id.buscar_impresora_button)
        val saveButton = findViewById<Button>(R.id.save_button)


        // Carga inicial de valores
        urlInput.setText(configPreferences.getUrl())
        timeoutInput.setText(configPreferences.getTimeout().toString())
        maxRetriesInput.setText(configPreferences.getMaxRetries().toString())
        retryIntervalInput.setText(configPreferences.getRetryInterval().toString())
        lecturistaInput.setText(configPreferences.getLecturista().toString())
        impresoraInput.setText(configPreferences.getImpresora())


        buscarImpresoraButton.setOnClickListener {
            Log.i("Mi mensaje","Voy a buscar los dispositivos")
            buscarDispositivosBluetooth()
        }

        // Guardar cambios
        saveButton.setOnClickListener {
            try {
                configPreferences.setUrl(urlInput.text.toString())
                configPreferences.setTimeout(timeoutInput.text.toString().toInt())
                configPreferences.setMaxRetries(maxRetriesInput.text.toString().toInt())
                configPreferences.setRetryInterval(retryIntervalInput.text.toString().toInt())
                configPreferences.setLecturista(lecturistaInput.text.toString().toInt())
                configPreferences.setImpresora(impresoraInput.text.toString())
                Toast.makeText(this, "Configuración guardada", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }



    }


    private fun buscarDispositivosBluetooth() {
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth no está disponible en este dispositivo", Toast.LENGTH_SHORT).show()
            return
        }

        // Verificar permiso para Android 12+
        if( Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
                1001
            )
            return
        }

        // Pedir al usuario activar Bluetooth si está desactivado
        if (!bluetoothAdapter!!.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            startActivityForResult(enableBtIntent, 1)
            return
        }

        val pairedDevices: Set<BluetoothDevice>? = bluetoothAdapter?.bondedDevices
        if (pairedDevices == null || pairedDevices.isEmpty()) {
            Toast.makeText(this, "No hay dispositivos Bluetooth emparejados", Toast.LENGTH_SHORT).show()
            return
        }

        val dispositivos = ArrayList<String>()
        val dispositivosMap = HashMap<String, String>()

        for (device in pairedDevices) {
            val nombre = device.name ?: "Desconocido"
            val mac = device.address
            Log.i("Mi mensaje", "Impresora: $nombre $mac")
            dispositivos.add("$nombre\n$mac")
            dispositivosMap[nombre] = mac
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, dispositivos)

        AlertDialog.Builder(this)
            .setTitle("Selecciona una impresora")
            .setAdapter(adapter) { _, which ->
                val seleccionado = dispositivos[which]
                val mac = seleccionado.substringAfter("\n")
                impresoraInput.setText(mac)
                configPreferences.setImpresora(mac)
                Toast.makeText(this, "Impresora guardada: $mac", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

}