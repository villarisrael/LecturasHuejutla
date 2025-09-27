import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CursorAdapter
import android.widget.TextView
import com.example.telefonomov.R
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject

class DBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "lecturas.db"
        private const val DATABASE_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createLecturaTableSQL = """
        CREATE TABLE Lectura (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            lote INTEGER,
            cuenta INTEGER,
            nombre TEXT,
            direccion TEXT,
            Colonia TEXT,
            penultimalectura INTEGER,
            ultimalectura INTEGER,
            promedio INTEGER,
            region TEXT,
            ruta TEXT, 
            TipoContrato TEXT,
            Localizacion TEXT,
            AdeudoAnterior DECIMAL,
            Alacantarillado INTEGER,
            Saneamiento INTEGER,
            Capturada INTEGER,
            id_tarifa TEXT,
            nodemedidor TEXT
        )
    """

        val createLecturascapturadasTableSQL = """
        CREATE TABLE Lecturascapturadas (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            idlectura INTEGER,
            penultimalectura INTEGER,
            ultimalectura INTEGER,
            consumo INTEGER,
            Situacion_Hid TEXT,
            Situacion_Med TEXT,
            Situacion_Pad TEXT,
            Lecturista INTEGER,
            MontoConsumo DECIMAL
        )
    """

        val createcuotaableSQL = """
        CREATE TABLE cuotas (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            Clave TEXT,
            Descripcion TEXT,
            Alcantarillado INTEGER,
            Saneamiento INTEGER
        )
    """

        val createMedidorableSQL = """
        CREATE TABLE Medidor (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            Clave TEXT,
            RangoInf INTEGER,
            RangoSup INTEGER,
            Monto DECIMAL,
            Cuotaminima INTEGER DEFAULT 0
        )
    """

        db?.execSQL(createLecturaTableSQL)
        db?.execSQL(createLecturascapturadasTableSQL)
        db?.execSQL(createcuotaableSQL)
        db?.execSQL(createMedidorableSQL)

        // Insertar Cuotas
        val cuotasData = listOf(
            Triple("10", "COMERCIAL ", Pair(33.11, 16.56)),
            Triple("11", "DOMESTICO", Pair(13.99, 16.56)),
            Triple("12", "INDUSTRIAL", Pair(66.23, 16.56)),
            Triple("13", "PUBLICO", Pair(0.0, 16.56)),
            Triple("14", "INSEN", Pair(13.99, 16.56)),
            Triple("16", "TARIFA PARA LA CONSERVACION", Pair(0.0, 16.56))
        )

        for ((clave, desc, cargos) in cuotasData) {
            val values = ContentValues().apply {
                put("Clave", clave)
                put("Descripcion", desc)
                put("Saneamiento", cargos.first)
                put("Alcantarillado", cargos.second)
            }
            db?.insert("cuotas", null, values)
        }

        // Insertar Medidor
        val medidorData = listOf(
            listOf("10", 0, 15, 136.35, 1),
            listOf("10", 16, 25, 10.48, 0),
            listOf("10", 26, 35, 11.52, 0),
            listOf("10", 36, 50, 12.55, 0),
            listOf("10", 51, 9999, 14.64, 0),
            listOf("11", 0, 15, 54.3, 1),
            listOf("11", 16, 25, 4.93, 0),
            listOf("11", 26, 35, 5.36, 0),
            listOf("11", 36, 45, 5.74, 0),
            listOf("11", 46, 55, 6.25, 0),
            listOf("11", 56, 75, 7.07, 0),
            listOf("11", 76, 9999, 8.53, 0),
            listOf("12", 0, 15, 345.09, 1),
            listOf("12", 16, 25, 15.59, 0),
            listOf("12", 26, 35, 17.08, 0),
            listOf("12", 36, 45, 18.73, 0),
            listOf("12", 46, 55, 18.97, 0),
            listOf("12", 56, 75, 20.43, 0),
            listOf("12", 76, 100, 21.09, 0),
            listOf("12", 101, 9999, 24.39, 0),
            listOf("13", 0, 15, 68.94, 1),
            listOf("13", 16, 25, 5.48, 0),
            listOf("13", 26, 35, 5.96, 0),
            listOf("13", 36, 45, 6.74, 0),
            listOf("13", 46, 55, 7.34, 0),
            listOf("13", 56, 75, 7.99, 0),
            listOf("13", 76, 9999, 9.76, 0),
            listOf("14", 0, 15, 27.15, 1),
            listOf("14", 16, 25, 2.465, 0),
            listOf("14", 26, 35, 2.68, 0),
            listOf("14", 36, 45, 2.87, 0),
            listOf("14", 46, 55, 3.125, 0),
            listOf("14", 56, 75, 3.535, 0),
            listOf("14", 76, 9999, 4.265, 0),
            listOf("16", 0, 15, 112.82, 1),
            listOf("16", 16, 25, 64.06, 0),
            listOf("16", 26, 35, 5.1, 0),
            listOf("16", 36, 50, 5.55, 0),
            listOf("16", 51, 75, 6.27, 0),
            listOf("16", 76, 100, 6.85, 0),
            listOf("16", 101, 150, 7.43, 0),
            listOf("16", 151, 250, 8.16, 0),
            listOf("16", 152, 9999, 8.89, 0)
        )

        for (row in medidorData) {
            val values = ContentValues().apply {
                put("Clave", row[0] as String)
                put("RangoInf", row[1] as Int)
                put("RangoSup", row[2] as Int)
                put("Monto", row[3] as Double)
                put("Cuotaminima", row[4] as Int)
            }
            db?.insert("Medidor", null, values)
        }
    }


    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS Lectura")
        db?.execSQL("DROP TABLE IF EXISTS Lecturascapturadas")
        db?.execSQL("DROP TABLE IF EXISTS Cuotas")
        db?.execSQL("DROP TABLE IF EXISTS Medidor")
        onCreate(db)
    }

    // Obtener un registro por ID
    fun getLecturaById(id: Int): Cursor? {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM Lectura WHERE id = ?", arrayOf(id.toString()))
    }

    // Obtener el siguiente registro
    fun getNextLectura(currentId: Int): Cursor? {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM Lectura WHERE id > ? ORDER BY id ASC LIMIT 1", arrayOf(currentId.toString()))
    }

    // Obtener el registro anterior
    fun getPreviousLectura(currentId: Int): Cursor? {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM Lectura WHERE id < ? ORDER BY id DESC LIMIT 1", arrayOf(currentId.toString()))
    }

    // Actualizar lectura capturada

    fun insertLecturaCapturada(
        idLectura: Int,
        penultimaLectura: Int,
        ultimaLectura: Int,
        consumo: Int,
        situacionHid: String,
        situacionMed: String,
        situacionPad: String,
        Lecturista: Int,
        MontoConsumo:Double
    ):Long
    {
        val db = writableDatabase
        Log.i("Mi mensaje", "Lecturista:"+ Lecturista)
        val values = ContentValues().apply {
            put("idlectura", idLectura)
            put("penultimalectura", penultimaLectura)
            put("ultimalectura", ultimaLectura)
            put("consumo", consumo)
            put("Situacion_Hid", situacionHid)
            put("Situacion_Med", situacionMed)
            put("Situacion_Pad", situacionPad)
            put("Lecturista", Lecturista)
            put("MontoConsumo", MontoConsumo)
        }

        //return db.replace("Lecturascapturadas", null, values)

        val rowsUpdated = db.update(
            "Lecturascapturadas",
            values,
            "idlectura = ?",
            arrayOf(idLectura.toString())
        )

        if (rowsUpdated == 0) {
            return  db.insert("Lecturascapturadas", null, values)
        }
        else
        {
            return 1L;
        }
    }

    // checa si ya esta capturado
    fun getCapturaById(idLectura: Int): Cursor? {
        val db = readableDatabase
        return db.query(
            "Lecturascapturadas",
            arrayOf("ultimalectura", "consumo"),
            "idlectura = ?",
            arrayOf(idLectura.toString()),
            null,
            null,
            null
        )
    }


    fun obtenerRangosPorClave(clave: String): List<Triple<Int, Int, Double>> {
        val lista = mutableListOf<Triple<Int, Int, Double>>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT RangoInf, RangoSup, Monto FROM Medidor WHERE Clave = ? ORDER BY RangoInf ASC",
            arrayOf(clave)
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val inf = it.getInt(0)
                    val sup = it.getInt(1)
                    val monto = it.getDouble(2)
                    lista.add(Triple(inf, sup, monto))
                } while (it.moveToNext())
            }
        }

        return lista
    }

    fun obtenerCuotaMinimaPorClave(clave: String): Double? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT Monto FROM Medidor WHERE Clave = ? AND Cuotaminima = 1 LIMIT 1",
            arrayOf(clave)
        )
        cursor.use {
            if (it.moveToFirst()) {
                return it.getDouble(0)
            }
        }
        return null
    }

    fun obtenerrangoMinimoPorClave(clave: String): Int {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT RangoSup FROM Medidor WHERE Clave = ? AND Cuotaminima = 1 LIMIT 1",
            arrayOf(clave)
        )
        cursor.use {
            if (it.moveToFirst()) {
                return it.getInt(0)
            }
        }
        return 15
    }

    fun buscarLecturaPorCuentaOMedidor(valor: String): Cursor? {
        val db = this.readableDatabase
        return db.rawQuery(
            "SELECT * FROM lectura WHERE cuenta = ? OR nodemedidor = ? LIMIT 1",
            arrayOf(valor, valor)
        )
    }

    fun convertirLecturasAJson(context: Context): String {
        val database = readableDatabase
        val resultados = mutableListOf<Map<String, String?>>()
        val situacionesMap = cargarMapaSituaciones(context)

        val query = """
        SELECT lectura.cuenta AS cuenta, lecturascapturadas.* 
        FROM lectura 
        INNER JOIN lecturascapturadas 
        ON lectura.id = lecturascapturadas.idlectura
    """.trimIndent()

        database.rawQuery(query, null).use { cursor ->
            val columnas = cursor.columnNames

            while (cursor.moveToNext()) {
                val fila = mutableMapOf<String, String?>()
                for ((i, nombre) in columnas.withIndex()) {
                    var valor = cursor.getString(i)
                    if ((nombre == "Situacion_Hid" || nombre == "Situacion_Med" || nombre == "Situacion_Pad") && valor != null) {
                        valor = situacionesMap[valor] ?: valor
                    }
                    fila[nombre] = valor
                }
                resultados.add(fila)
            }
        }

        val gson = GsonBuilder().serializeNulls().create()
        return gson.toJson(resultados)
    }



    fun cargarMapaSituaciones(context: Context): Map<String, String> {
        val mapa = mutableMapOf<String, String>()
        val parser = context.resources.getXml(R.xml.situaciones) // asegúrate que esté en res/xml/
        var clave = ""
        var situacion = ""

        while (parser.eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                org.xmlpull.v1.XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "ROW" -> {
                            clave = ""
                            situacion = ""
                        }

                        "Clave" -> clave = parser.nextText().trim()
                        "Situacion" -> situacion = parser.nextText().trim()
                    }
                }

                org.xmlpull.v1.XmlPullParser.END_TAG -> {
                    if (parser.name == "ROW" && clave.isNotEmpty() && situacion.isNotEmpty()) {
                        mapa[situacion] = clave
                    }
                }
            }
            parser.next()
        }
        return mapa
    }
}


