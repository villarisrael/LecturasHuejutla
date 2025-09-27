package com.example.telefonomov.Models

import android.content.Context
import com.example.telefonomov.R
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.IOException

data class Ruta(
    var idRegion: String,
    var region: String,
    var idRuta: String,
    var ruta: String
)

fun parseRutasXml(context: Context): List<Ruta> {
    val rutas = mutableListOf<Ruta>()
    val parser = context.resources.getXml(R.xml.rutas) // Carga el XML desde res/xml/rutas.xml

    try {
        var eventType = parser.eventType
        var currentRuta: Ruta? = null
        var text = ""

        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tagName = parser.name

            when (eventType) {
                XmlPullParser.START_TAG -> {
                    if (tagName == "ROW") {
                        currentRuta = Ruta("", "", "", "")
                    }
                }
                XmlPullParser.TEXT -> {
                    text = parser.text
                }
                XmlPullParser.END_TAG -> {
                    currentRuta?.let {
                        when (tagName) {
                            "id_region" -> it.idRegion = text
                            "region" -> it.region = text
                            "id_ruta" -> it.idRuta = text
                            "ruta" -> it.ruta = text
                            "ROW" -> {
                                rutas.add(it)
                                currentRuta = null
                            }
                        }
                    }
                }
            }
            eventType = parser.next()
        }

    } catch (e: XmlPullParserException) {
        e.printStackTrace()
    } catch (e: IOException) {
        e.printStackTrace()
    } finally {
        parser.close()
    }

    return rutas
}
