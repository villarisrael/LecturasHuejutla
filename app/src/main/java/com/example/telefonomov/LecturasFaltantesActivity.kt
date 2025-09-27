package com.example.telefonomov

import DBHelper
import android.content.Context
import android.database.Cursor
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CursorAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity


class LecturasFaltantesActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var listView: ListView
    private lateinit var tvNoDatos: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lecturas_faltantes)

        dbHelper = DBHelper(this)
        listView = findViewById(R.id.listViewLecturasfaltantes)

        // Configurar el adaptador
        Log.i("Mi mensaje", "Voy a cargar el adapter")
        val adapter = getLecturasFaltantesAdapter(this)
        tvNoDatos = findViewById(R.id.tvNoDatos)

        if (adapter == null || adapter.cursor.count == 0) {
            // No hay datos, muestra el mensaje
            tvNoDatos.visibility = View.VISIBLE
            listView.visibility = View.GONE
        } else {
            // Hay datos, muestra la lista
            tvNoDatos.visibility = View.GONE
            listView.visibility = View.VISIBLE
            listView.adapter = adapter
        }


        listView.adapter = adapter

    }

    fun getLecturasFaltantesAdapter(context: Context): CursorAdapter? {
        val db = dbHelper.readableDatabase
        val query = """
        SELECT 
        l.id AS _id, 
            l.cuenta,
            l.nombre,
            l.direccion,
            lc.ultimalectura, l.nodemedidor,
            lc.consumo
        FROM Lectura l
        lEFT JOIN Lecturascapturadas lc ON l.id = lc.idlectura WHERE lc.consumo is null
    """
        Log.i("Query", query)

        val cursor = db.rawQuery(query, null)

        if (cursor == null || cursor.count == 0) {
            Log.e("Error", "Cursor is null or empty")
            return null
        }

        Log.i("Mi mensaje", "Lei la base: Rows = ${cursor.count}")

        return object : CursorAdapter(context, cursor, false) {
            override fun newView(context: Context, cursor: Cursor, parent: ViewGroup): View {
                val inflater = LayoutInflater.from(context)
                return inflater.inflate(R.layout.item_lectura_faltante, parent, false)
            }

            override fun bindView(view: View, context: Context, cursor: Cursor) {
                val tvCuenta = view.findViewById<TextView>(R.id.tvCuenta)
                val tvNombre = view.findViewById<TextView>(R.id.tvNombre)
                val tvDireccion = view.findViewById<TextView>(R.id.tvDireccion)
                val tvNodemedidor = view.findViewById<TextView>(R.id.tvNodemedidor)

                // Obtener datos del cursor
                val cuenta = cursor.getInt(cursor.getColumnIndexOrThrow("cuenta"))
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
                val direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion"))
                val nodemedidor = cursor.getString(cursor.getColumnIndexOrThrow("nodemedidor"))

                // Asignar datos a las vistas
                tvCuenta.text = "Cuenta: $cuenta"
                tvNombre.text = "Nombre: $nombre"
                tvDireccion.text = "Dirección: $direccion"
                tvNodemedidor.text = "No de medidor: $nodemedidor"
            }
        }

    }
}