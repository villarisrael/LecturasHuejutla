package com.example.telefonomov.database

import android.util.Log

data class ResultadoTarifa(
    val montoAgua: Double,
    val montoAlcantarillado: Double,
    val montoSaneamiento: Double,
    val ivaAgua: Double,
    val ivaAlcantarillado: Double,
    val ivaSaneamiento: Double,
    val total: Double
)

object TarifaCalculator {
    private const val IVA = 0.16
    private const val MONTO_ALCANTARILLADO = 16.56

    // Tarifa que NO causa IVA en consumo de agua
    private val tarifasSinIvaAgua = setOf("11", "14")


    // Saneamiento por tarifa
    private val saneamientos = mapOf(
        "10" to 0.84,
        "11" to 0.84,
        "12" to 0.84,
        "13" to 0.84,
        "14" to 0.84,
        "16" to 0.84
    )

    /**
     * Calcula el monto total a pagar dado:
     * @param claveTarifa - clave tipo "10", "11", etc.
     * @param consumo - cantidad en m³
     * @param rangos - lista de rangos desde DBHelper (Triple<RangoInf, RangoSup, Monto>)
     * @param cuotaMinima - cuota mínima si existe para esta tarifa
     */
    fun calcularTotalSinmemoria(
        claveTarifa: String,
        consumo: Int,
        rangos: List<Triple<Int, Int, Double>>,
        cuotaMinima: Double?
    ): ResultadoTarifa {
        val montoAgua = if (cuotaMinima != null && consumo <= rangos.firstOrNull()?.second ?: 0) {
            cuotaMinima
        } else {
            // Buscar el rango correcto
            rangos.firstOrNull { (inf, sup, _) -> consumo in inf..sup }?.let { (_, _, monto) ->
                consumo * monto
            } ?: 0.0
        }

        val montoAlc = MONTO_ALCANTARILLADO
        val montoSan:Double = saneamientos[claveTarifa] ?: 0.0

        val ivaAgua = if (tarifasSinIvaAgua.contains(claveTarifa)) 0.0 else montoAgua * IVA
        val ivaAlc = montoAlc * IVA
        val ivaSan = montoSan * IVA

        val total = montoAgua + montoAlc + montoSan + ivaAgua + ivaAlc + ivaSan

        return ResultadoTarifa(
            montoAgua = montoAgua,
            montoAlcantarillado = montoAlc,
            montoSaneamiento = montoSan,
            ivaAgua = ivaAgua,
            ivaAlcantarillado = ivaAlc,
            ivaSaneamiento = ivaSan,
            total = total
        )
    }

    fun calcularTotal(
        claveTarifa: String,
        consumo: Int,
        rangos: List<Triple<Int, Int, Double>>,
        cuotaMinima: Double?, consumominimo:Int
    ): ResultadoTarifa {
        // Verifica si el consumo entra completamente en el primer rango (cuota mínima)

        var consumoDentroMinimo:Boolean =false
        if (consumo<=consumominimo)
        { consumoDentroMinimo=true}
        else
        {
            consumoDentroMinimo=false
        }

        var montoAgua:Double =0.0

        if (consumoDentroMinimo) {
            // Si el consumo entra en el primer rango, se cobra la cuota mínima solamente
            montoAgua= cuotaMinima!!
        }
        else
        {
            var restante = consumo - consumominimo
            var total = cuotaMinima!!

            val rangosSinMinimo = rangos.filter { it.first > consumominimo }

            for ((inf, sup, tarifa) in rangosSinMinimo) {
                if (restante <= 0) break

                val capacidadDelRango = sup - inf + 1
                val metrosEnRango = if (restante <= capacidadDelRango) restante else capacidadDelRango

                total += metrosEnRango * tarifa
                restante -= metrosEnRango
            }

            montoAgua=total
        }

        val montoAlc = MONTO_ALCANTARILLADO
        val montoSan = consumo *( saneamientos[claveTarifa] ?: 0.0)

        val ivaAgua = if (tarifasSinIvaAgua.contains(claveTarifa)) 0.0 else montoAgua * IVA
        val ivaAlc = montoAlc * IVA
        val ivaSan = montoSan * IVA

        val total = montoAgua + montoAlc + montoSan + ivaAgua + ivaAlc + ivaSan

        return ResultadoTarifa(
            montoAgua = montoAgua,
            montoAlcantarillado = montoAlc,
            montoSaneamiento = montoSan,
            ivaAgua = ivaAgua,
            ivaAlcantarillado = ivaAlc,
            ivaSaneamiento = ivaSan,
            total = total
        )
    }




}

