package com.example.telefonomov.database
import org.xmlpull.v1.XmlPullParser
import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.core.content.res.ResourcesCompat
import com.example.telefonomov.Models.Situacion
import com.example.telefonomov.R

class SituacionRepository(private val context: Context) {

    fun cargarSituaciones(): List<Situacion> {
        val situaciones = mutableListOf<Situacion>()
        val parser = context.resources.getXml(R.xml.situaciones)

        var eventType = parser.eventType
        var clave = ""
        var situacion = ""
        var algoritmo = 0
        var tipo = ""

        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "Clave" -> clave = parser.nextText()
                        "Situacion" -> situacion = parser.nextText()
                        "Algoritmo" -> algoritmo = parser.nextText().toInt()
                        "Tipo" -> tipo = parser.nextText()
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "ROW") {
                        situaciones.add(Situacion(clave, situacion, algoritmo, tipo))
                    }
                }
            }
            eventType = parser.next()
        }

        return situaciones
    }

    fun filtrarPorTipo(tipo: String): List<Situacion> {
        val situaciones = cargarSituaciones()
        return situaciones.filter { it.tipo == tipo }
    }



}
