package com.example.telefonomov
import DBHelper
import android.Manifest
import android.app.AlertDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.telefonomov.Configuraciones.ConfigPreferences
import com.example.telefonomov.Task.EscPosPrinter
import com.example.telefonomov.database.ResultadoTarifa
import com.example.telefonomov.database.SituacionRepository
import com.example.telefonomov.database.TarifaCalculator
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.IOException
import java.io.OutputStream
import java.time.LocalDateTime
import java.util.UUID
import kotlin.math.pow

import java.time.format.DateTimeFormatter

class CapturarLecturasActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private var currentLecturaId: Int = 1
    private  lateinit var tvbandera :TextView

    private var bluetoothSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    private lateinit var configPreferences: ConfigPreferences

    private  var resultadodecalculos : ResultadoTarifa? = null
    private var id_tarifa:String ="11"
    private var AdeudoAnterior: Double =0.0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_capturar)

        val sharedPreferences = getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
        currentLecturaId = sharedPreferences.getInt("currentLecturaId", 1) // Valor predeterminado: 1



        dbHelper = DBHelper(this)


        configPreferences = ConfigPreferences(this)
        // Referencias a los elementos UI
        val tvCuenta: TextView = findViewById(R.id.tvCuenta)
        val tvLote: TextView = findViewById(R.id.tvLote)
        val tvNombre: TextView = findViewById(R.id.tvNombre)
        val tvDireccion: TextView = findViewById(R.id.tvDireccion)
        val tvColonia: TextView = findViewById(R.id.tvColonia)
        val tvTipoContrato: TextView = findViewById(R.id.tvTipoContrato)
        val tvAdeudoAnterior: TextView = findViewById(R.id.tvAdeudoAnterior)
        tvbandera  = findViewById(R.id.tvbandera)
        val tvPenultimaLectura: TextView = findViewById(R.id.tvPenultimaLectura)
        val tvUltimaLectura: TextView = findViewById(R.id.tvUltimaLectura)
        val btnEditarUltima = findViewById<ImageButton>(R.id.btnEditarUltima)

        val etLecturaActual: EditText = findViewById(R.id.etLecturaActual)
        val tvConsumo: TextView = findViewById(R.id.tvConsumo)

        val spinnerPadron: Spinner = findViewById(R.id.spinnerPadron)

        llenarSpinnerConTipo(spinnerPadron, "Padrón", this)

        val spinnerMedicion: Spinner = findViewById(R.id.spinnerMedicion)

        llenarSpinnerConTipo(spinnerMedicion, "Medición", this)

        val spinnerHidrometro: Spinner = findViewById(R.id.spinnerHidrometro)

        llenarSpinnerConTipo(spinnerHidrometro, "Hidrómetro", this)

        val nodemedidor : TextView = findViewById(R.id.tvTituloLecturas)

        val btnAtras: Button = findViewById(R.id.btnAtras)
        val btnSiguiente: Button = findViewById(R.id.btnSiguiente)

        val btnGrabar: Button = findViewById(R.id.btnGrabar)
        val btnImprimir: Button = findViewById(R.id.btnImprimir)

        val fabBuscarCuenta: FloatingActionButton = findViewById(R.id.fabBuscarCuenta)

        //Accion para el botón de "Imprimir"

        btnImprimir.setOnClickListener {
        //    val mensaje = generarMensajeParaImpresion()

            val mensaje = generarZPLParaImpresion()
           // val logo = BitmapFactory.decodeResource(resources, R.drawable.logo) // Asegúrate de tener el logo en res/drawable
            if (mensaje.isNotEmpty()) {
                imprimir(mensaje)
            } else {
                Toast.makeText(this, "No hay datos para imprimir", Toast.LENGTH_SHORT).show()
            }
        }



// Acción para el botón "Grabar"
        btnGrabar.setOnClickListener {
            val penultimaLectura = findViewById<TextView>(R.id.tvPenultimaLectura).text.toString().split(":").last().trim().toIntOrNull()
            val ultimaLectura = findViewById<TextView>(R.id.tvUltimaLectura).text.toString().split(":").last().trim().toIntOrNull()
            val lecturaActual = findViewById<EditText>(R.id.etLecturaActual).text.toString().toIntOrNull()
            val consumo = if (ultimaLectura != null && lecturaActual != null) lecturaActual - ultimaLectura else null

            if (penultimaLectura != null && ultimaLectura != null && consumo != null && lecturaActual != null) {
                // Obtén las situaciones seleccionadas en los Spinners
                val situacionHid = findViewById<Spinner>(R.id.spinnerHidrometro).selectedItem.toString()
                val situacionMed = findViewById<Spinner>(R.id.spinnerMedicion).selectedItem.toString()
                val situacionPad = findViewById<Spinner>(R.id.spinnerPadron).selectedItem.toString()

               // lee el numero de lecturista
                val configPreferences = ConfigPreferences(this)
                val Lecturista= configPreferences.getLecturista()
                // Llama al método para guardar los datos
                val result = dbHelper.insertLecturaCapturada(
                    idLectura = currentLecturaId,
                    penultimaLectura = ultimaLectura,
                    ultimaLectura = lecturaActual, // La lectura actual se convierte en la última
                    consumo = consumo,
                    situacionHid = situacionHid,
                    situacionMed = situacionMed,
                    situacionPad = situacionPad,
                    Lecturista = Lecturista,
                    MontoConsumo = resultadodecalculos?.montoAgua ?:0.0

                )
                Log.i("Mi mensaje", "Monto calculado:" +(resultadodecalculos?.montoAgua ?:0.0).toString())
                if (result != -1L) {
                  etLecturaActual.setText("")
                   tvbandera.setText("Capturado y grabado")


                } else {
                    Toast.makeText(this, "Error al guardar la lectura.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Por favor, complete todos los campos correctamente.", Toast.LENGTH_SHORT).show()
            }
        }


        etLecturaActual.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val lecturaActual = s.toString().toIntOrNull()
                val ultimaLectura = tvUltimaLectura.text.toString().split(":").last().trim().toIntOrNull()
                if (lecturaActual != null && ultimaLectura != null && lecturaActual >= ultimaLectura) {
                    val consumo = lecturaActual - ultimaLectura
                    tvConsumo.text = "Consumo Calculado: $consumo"

                    val claveTarifa = id_tarifa
                    val rangos = dbHelper.obtenerRangosPorClave(claveTarifa)
                    val cuotaMinima = dbHelper.obtenerCuotaMinimaPorClave(claveTarifa)
                    val consumominimo  = dbHelper.obtenerrangoMinimoPorClave(claveTarifa)
                    resultadodecalculos = TarifaCalculator.calcularTotal(claveTarifa, consumo, rangos, cuotaMinima, consumominimo)

                    // Aquí lo muestras, por ejemplo, en el tvbandera
                    tvbandera.text = "Total estimado: $${String.format("%.2f",(resultadodecalculos?.total?.plus(AdeudoAnterior)) ?:0.0)}"
                    tvbandera.setTextColor(Color.MAGENTA)
                }

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })





        // Inicializar la pantalla con el primer registro
        loadLectura(currentLecturaId)

        // Botón "Atras"
        btnAtras.setOnClickListener {
            val cursor = dbHelper.getPreviousLectura(currentLecturaId)
            cursor?.use {
                if (it.moveToFirst()) {
                    currentLecturaId = it.getInt(it.getColumnIndexOrThrow("id"))
                    loadLectura(currentLecturaId)
                } else {
                    Toast.makeText(this, "No hay más registros anteriores.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Botón "Siguiente"
        btnSiguiente.setOnClickListener {
            val cursor = dbHelper.getNextLectura(currentLecturaId)
            cursor?.use {
                if (it.moveToFirst()) {
                    currentLecturaId = it.getInt(it.getColumnIndexOrThrow("id"))
                    loadLectura(currentLecturaId)
                } else {
                    Toast.makeText(this, "No hay más registros siguientes.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnEditarUltima.setOnClickListener {
            val editText = EditText(this)
            editText.inputType = InputType.TYPE_CLASS_NUMBER
            editText.setText(tvUltimaLectura.text.toString().replace("[^0-9]".toRegex(), ""))

            AlertDialog.Builder(this)
                .setTitle("Modificar Última Lectura")
                .setMessage("Introduce un nuevo valor para la última lectura")
                .setView(editText)
                .setPositiveButton("Aceptar") { _, _ ->
                    val nuevaLectura = editText.text.toString()
                    tvUltimaLectura.text = "Última Lectura: $nuevaLectura"
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        // Cálculo del consumo en tiempo real
        etLecturaActual.setOnFocusChangeListener { _, _ ->
            val ultimaLectura = tvUltimaLectura.text.toString().toIntOrNull()
            val lecturaActual = etLecturaActual.text.toString().toIntOrNull()
            if (ultimaLectura != null && lecturaActual != null && lecturaActual >= ultimaLectura) {
                val consumo = lecturaActual - ultimaLectura
                tvConsumo.text = consumo.toString()
            } else {
                tvConsumo.text = "0"
            }
        }



        fabBuscarCuenta.setOnClickListener {
            val input = EditText(this)
            input.hint = "Cuenta o Medidor"
            input.inputType = InputType.TYPE_CLASS_TEXT

            AlertDialog.Builder(this)
                .setTitle("Buscar usuario")
                .setMessage("Introduce el número de cuenta o medidor")
                .setView(input)
                .setPositiveButton("Buscar") { _, _ ->
                    val valor = input.text.toString().trim()
                    if (valor.isNotEmpty()) {
                        val cursor = dbHelper.buscarLecturaPorCuentaOMedidor(valor)
                        if (cursor != null && cursor.moveToFirst()) {
                            val idLectura = cursor.getInt(cursor.getColumnIndexOrThrow("id"))

                            // Guardar en ConfigPreferences
                            // configPreferences.set(idLectura)

                            // Cargar lectura en pantalla
                            currentLecturaId = idLectura
                            loadLectura(idLectura)
                            Toast.makeText(this, "Lectura encontrada y cargada", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "No se encontró una lectura con ese valor.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

    }








    private fun loadLectura(id: Int) {
        val cursor = dbHelper.getLecturaById(id)
        if (cursor != null && cursor.moveToFirst()) {
            id_tarifa =(cursor.getString(cursor.getColumnIndexOrThrow("id_tarifa")) ?: "11")
            AdeudoAnterior =(cursor.getDouble(cursor.getColumnIndexOrThrow("AdeudoAnterior")) ?: 0.0)


            findViewById<TextView>(R.id.tvCuenta).text =
                "Cuenta: " + (cursor.getString(cursor.getColumnIndexOrThrow("cuenta")) ?: "N/A")
            findViewById<TextView>(R.id.tvLote).text =
                "Ubicación: " + (cursor.getString(cursor.getColumnIndexOrThrow("lote")) ?: "N/A")
            findViewById<TextView>(R.id.tvNombre).text =
                cursor.getString(cursor.getColumnIndexOrThrow("nombre")) ?: "N/A"
            findViewById<TextView>(R.id.tvDireccion).text =
                cursor.getString(cursor.getColumnIndexOrThrow("direccion")) ?: "N/A"
            findViewById<TextView>(R.id.tvColonia).text =
                cursor.getString(cursor.getColumnIndexOrThrow("Colonia")) ?: "N/A"
            findViewById<TextView>(R.id.tvTipoContrato).text =
                cursor.getString(cursor.getColumnIndexOrThrow("TipoContrato")) ?: "N/A"
            findViewById<TextView>(R.id.tvAdeudoAnterior).text =
                "Adeudo: $" + roundToDecimals(cursor.getDouble(cursor.getColumnIndexOrThrow("AdeudoAnterior")), 2)

            findViewById<TextView>(R.id.tvPenultimaLectura).text =
                "Penúltima Lectura: " + (cursor.getString(cursor.getColumnIndexOrThrow("penultimalectura")) ?: "N/A")
            findViewById<TextView>(R.id.tvUltimaLectura).text =
                "Última Lectura: " + (cursor.getString(cursor.getColumnIndexOrThrow("ultimalectura")) ?: "N/A")

            findViewById<TextView>(R.id.tvTituloLecturas).text =
                "Lecturas del medidor : " + (cursor.getString(cursor.getColumnIndexOrThrow("nodemedidor")) ?: "N/A")


            // regresa los valores de los spinner
            findViewById<Spinner>(R.id.spinnerPadron).setSelection(0)
            findViewById<Spinner>(R.id.spinnerMedicion).setSelection(0)
            findViewById<Spinner>(R.id.spinnerHidrometro).setSelection(0)

            val capturaCursor = dbHelper.getCapturaById(id)
            if (capturaCursor != null && capturaCursor.moveToFirst()) {
                val lecturaActual = capturaCursor.getInt(capturaCursor.getColumnIndexOrThrow("ultimalectura"))
                val consumo = capturaCursor.getInt(capturaCursor.getColumnIndexOrThrow("consumo"))
                tvbandera.setText("Lectura Actual: $lecturaActual Consumo: $consumo")
                tvbandera.setTextColor(Color.BLUE)

            }
            else
            {
                tvbandera.setText("")
                tvbandera.setTextColor(Color.GREEN)

            }

        } else {
            Toast.makeText(this, "No se encontró la lectura", Toast.LENGTH_SHORT).show()
        }



    }


    fun roundToDecimals(value: Double, decimals: Int): Double {
        val multiplier = 10.0.pow(decimals)
        return Math.round(value * multiplier) / multiplier
    }

    fun llenarSpinnerConTipo(spinner: Spinner, tipo: String, context: Context) {
        val repository = SituacionRepository(context)
        val situaciones = repository.filtrarPorTipo(tipo)

        val adapter = ArrayAdapter(
            context,
            android.R.layout.simple_spinner_item,
            situaciones.map { it.situacion }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    override fun onPause() {
        super.onPause()
        val sharedPreferences = getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putInt("currentLecturaId", currentLecturaId)
        editor.apply() // Asegura que los cambios se guarden
    }



    private fun generarMensajeParaImpresion(): String {
        val cuenta = findViewById<TextView>(R.id.tvCuenta).text.toString()
        val nombre = findViewById<TextView>(R.id.tvNombre).text.toString()
        val direccion = findViewById<TextView>(R.id.tvDireccion).text.toString()
        val colonia = findViewById<TextView>(R.id.tvColonia).text.toString()
        val ultimaLectura = findViewById<TextView>(R.id.tvUltimaLectura).text.toString().replace("Ú","U")
        var lecturaActual =0
        var consumo =0

        val capturaCursor = dbHelper.getCapturaById(currentLecturaId)
        if (capturaCursor != null && capturaCursor.moveToFirst()) {
             lecturaActual =   capturaCursor.getInt(capturaCursor.getColumnIndexOrThrow("ultimalectura"))
             consumo = capturaCursor.getInt(capturaCursor.getColumnIndexOrThrow("consumo"))

        }


        return """
            
            COMISION DE AGUA Y SANEAMIENTO DEL MUNICIPIO
                        DE HUEJUTLA, HIDALGO
            --------------------------------------------
                      **RECIBO DE LECTURA**
            --------------------------------------------
            $cuenta
            $nombre
            $direccion
            $colonia
            --------------------------------------------
            $ultimaLectura
            Lectura Actual : $lecturaActual
            Consumo en M3  : $consumo
            --------------------------------------------
            
            
            
            
        """.trimIndent()
            
            

    }


    private fun generarZPLParaImpresion(): String {
        val cuenta = findViewById<TextView>(R.id.tvCuenta).text.toString()
        val nombre = findViewById<TextView>(R.id.tvNombre).text.toString()
        val direccion = findViewById<TextView>(R.id.tvDireccion).text.toString()
        val colonia = findViewById<TextView>(R.id.tvColonia).text.toString()
        val tarifa= findViewById<TextView>(R.id.tvTipoContrato).text.toString().substring(0,9)

        val sitpad = findViewById<Spinner>(R.id.spinnerPadron).selectedItem?.toString()
            ?.takeIf { it.isNotBlank() && it != "Selecciona" } ?: ""

        val sithid = findViewById<Spinner>(R.id.spinnerHidrometro).selectedItem?.toString()
            ?.takeIf { it.isNotBlank() && it != "Selecciona" } ?: ""

        val sitmed = findViewById<Spinner>(R.id.spinnerMedicion).selectedItem?.toString()
            ?.takeIf { it.isNotBlank() && it != "Selecciona" } ?: ""





        val ultimaLectura = findViewById<TextView>(R.id.tvUltimaLectura).text.toString().replace("Ú","U")

        var lecturaActual = 0
        var consumo = 0

        val capturaCursor = dbHelper.getCapturaById(currentLecturaId)
        if (capturaCursor != null && capturaCursor.moveToFirst()) {
            lecturaActual = capturaCursor.getInt(capturaCursor.getColumnIndexOrThrow("ultimalectura"))
            consumo = capturaCursor.getInt(capturaCursor.getColumnIndexOrThrow("consumo"))
        }




        val saldoAnterior =roundToDecimals( AdeudoAnterior,2)
        val montoconsumo = roundToDecimals(resultadodecalculos?.montoAgua ?:0.0,2)
        val alcantarillado = resultadodecalculos?.montoAlcantarillado ?:0.0
        val saneamiento = resultadodecalculos?.montoSaneamiento ?:0.0

        val subtotal = roundToDecimals(saldoAnterior+montoconsumo+alcantarillado+saneamiento,2)

        val iva = roundToDecimals(
            (resultadodecalculos?.ivaAgua ?: 0.00)
                .plus(resultadodecalculos?.ivaSaneamiento ?: 0.00)
                .plus(resultadodecalculos?.ivaAlcantarillado ?: 0.00), 2
        )


        val total = roundToDecimals( subtotal+iva,2)

        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        val fechaEmision = LocalDateTime.now().format(formatter)

        return """
        ^XA
        ^LH0,60
        ^CF0,30
        ^FO80,40^FD COMISION DE AGUA POTABLE,^FS
        ^FO40,80^FD ALCANTARILLADO Y SANEAMIENTO^FS
        ^FO80,120^FD DE HUEJUTLA DE REYES, HGO^FS

        ^CF0,25
        ^FO40,170^FD FECHA DE EMISION: $fechaEmision^FS
        ^FO40,200^FD ***** GRACIAS POR SER PUNTUAL *****^FS

       ^CF0,28

        ^FO30,240^GB545,150,2^FS  
        
       
       
        ^FO40,250^FD$cuenta^FS
        
        ^FO320,250^FD TARIFA: $tarifa^FS
        
        ^FO40,290^FD $nombre^FS
        ^FO40,320^FD $direccion^FS
        ^FO40,350^FD $colonia^FS


        ^GB700,2,2^FS

        ^CF0,25
        ^FO40,400^FD LECTURA ACTUAL: $lecturaActual MTS3^FS
        ^FO40,428^FD $ultimaLectura^FS
        ^FO40,456^FD CONSUMO: $consumo MTS3^FS
      


        
                
        ^FO40,500^FD SITUACION:^FS
        ^FO60,530^FD  $sitpad^FS
        ^FO60,560^FD  $sithid^FS
        ^FO60,590^FD  $sitmed^FS
        
        ^GB700,2,2^FS
        ^CF0,20
        ^FO40,620^FD SALDO ANTERIOR:^FS
        ^FO300,620^FB200,1,0,R,0^FD${'$'} $saldoAnterior^FS
        
        ^FO40,650^FD CONSUMO:^FS
        ^FO300,650^FB200,1,0,R,0^FD${'$'} $montoconsumo^FS
        
        ^FO40,680^FD ALCANTARILLADO:^FS
        ^FO300,680^FB200,1,0,R,0^FD${'$'} $alcantarillado^FS
        
        ^FO40,710^FD SANEAMIENTO:^FS
        ^FO300,710^FB200,1,0,R,0^FD${'$'} $saneamiento^FS
        
        ^GB700,2,2^FS
        
        ^FO40,740^FD SUBTOTAL:^FS
        ^FO300,740^FB200,1,0,R,0^FD${'$'} $subtotal^FS
        
        ^FO40,770^FD IVA:^FS
        ^FO300,770^FB200,1,0,R,0^FD${'$'} $iva^FS
        
        ^CF0,20
        ^FO40,800^FD TOTAL A PAGAR:^FS
        ^CF0,35
        ^FO300,795^FB200,1,0,R,0^FD${'$'} $total^FS
        
        ^GB700,2,2^FS
        
        ^CF0,30
        ^FO40,840^FD SI USTED YA HA PAGADO SU ADEUDO ANTERIOR^FS
        ^FO40,870^FD SOLO PAGARA EL CONSUMO DEL MES^FS

        ^XZ
    """.trimIndent()
    }


    private fun imprimirPOS(logo: Bitmap, mensaje: String) {
        val macAddress = configPreferences.getImpresora()

        if (macAddress == "00:00:00:00:00:00") {
            Toast.makeText(this, "No hay una impresora configurada", Toast.LENGTH_SHORT).show()
            return
        }

        val device: BluetoothDevice? = bluetoothAdapter?.getRemoteDevice(macAddress)
        if (device == null) {
            Toast.makeText(this, "No se encontró la impresora", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB") // UUID estándar de Bluetooth Serial
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return
            }
            bluetoothSocket = device.createRfcommSocketToServiceRecord(uuid)
            bluetoothSocket?.connect()
            outputStream = bluetoothSocket?.outputStream
            val escPos = EscPosPrinter()

            outputStream?.write(byteArrayOf(0x1B, 0x40)) // ESC @ - Reset para entrar en modo ESC/POS
            outputStream?.flush()
          //  outputStream?.write(escPos.printImage(logo))
            outputStream?.flush()
            outputStream?.write(mensaje.toByteArray())

            outputStream?.flush()


            Toast.makeText(this, "Impresión enviada", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Error al imprimir", Toast.LENGTH_SHORT).show()
        } finally {
            cerrarConexionBluetooth()
        }
    }

    private fun cerrarConexionBluetooth() {
        try {
            outputStream?.close()
            bluetoothSocket?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun imprimir(mensaje: String) {
        val macAddress = configPreferences.getImpresora()

        if (macAddress == "00:00:00:00:00:00") {
            Toast.makeText(this, "No hay una impresora configurada", Toast.LENGTH_SHORT).show()
            return
        }

        val device: BluetoothDevice? = bluetoothAdapter?.getRemoteDevice(macAddress)
        if (device == null) {
            Toast.makeText(this, "No se encontró la impresora", Toast.LENGTH_SHORT).show()
            return
        }

        Thread {
            var socket: BluetoothSocket? = null
            var stream: OutputStream? = null

            try {
                val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {
                    runOnUiThread {
                        Toast.makeText(this, "Permiso Bluetooth denegado", Toast.LENGTH_SHORT).show()
                    }
                    return@Thread
                }

                socket = device.createRfcommSocketToServiceRecord(uuid)
                socket.connect()
                stream = socket.outputStream

                // Agrega ^LL al principio y ^XZ al final si no están
                val contenido = mensaje.trim().let {
                    var zpl = it
                    if (!zpl.startsWith("^XA")) zpl = "^XA\n$zpl"
                    if (!zpl.contains("^LL")) zpl = zpl.replace("^XA", "^XA\n^LL1100") // límite de 800 dots
                    if (!zpl.endsWith("^XZ")) zpl += "\n^XZ"
                    zpl
                }

                val zplBytes = (contenido + "\r\n").toByteArray(Charsets.UTF_8)

                stream.write(zplBytes)
                stream.flush()

                // Espera a que la impresora termine de procesar
                Thread.sleep(3000)

                runOnUiThread {
                    Toast.makeText(this, "Impresión enviada correctamente", Toast.LENGTH_SHORT).show()
                }

            } catch (e: IOException) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "Error al imprimir: ${e.message}", Toast.LENGTH_LONG).show()
                }
            } finally {
                try {
                    stream?.close()
                    socket?.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }.start()
    }



    private fun generarCPCLParaImpresion(): String {
        val cuenta = findViewById<TextView>(R.id.tvCuenta).text.toString()
        val nombre = findViewById<TextView>(R.id.tvNombre).text.toString()
        val direccion = findViewById<TextView>(R.id.tvDireccion).text.toString()
        val colonia = findViewById<TextView>(R.id.tvColonia).text.toString()
        val ultimaLectura = findViewById<TextView>(R.id.tvUltimaLectura).text.toString()
            .replace("Ú", "U")

        var lecturaActual = 0
        var consumo = 0

        val capturaCursor = dbHelper.getCapturaById(currentLecturaId)
        if (capturaCursor != null && capturaCursor.moveToFirst()) {
            lecturaActual = capturaCursor.getInt(capturaCursor.getColumnIndexOrThrow("ultimalectura"))
            consumo = capturaCursor.getInt(capturaCursor.getColumnIndexOrThrow("consumo"))
        }

        return """
        return ""${'"'}
        ! 0 200 200 400 1
        TEXT 4 0 30 40 HOLA DESDE CPCL
        TEXT 4 0 30 80 IMPRESORA ZEBRA
        PRINT
    ""${'"'}.trimIndent()
    """.trimIndent()
    }

}
