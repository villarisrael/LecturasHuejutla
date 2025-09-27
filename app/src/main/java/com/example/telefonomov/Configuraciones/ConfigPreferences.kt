package com.example.telefonomov.Configuraciones
import android.content.Context
import android.content.SharedPreferences

class ConfigPreferences(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        const val PREFS_NAME = "ConfigPreferences"
        const val KEY_URL = "URL"
        const val KEY_TIMEOUT = "Timeout"
        const val KEY_MAX_RETRIES = "MaxRetries"
        const val KEY_RETRY_INTERVAL = "RetryInterval"
        const val KEY_LECTURISTA = "Lecturista"
        const val KEY_IMPRESORA ="Impresora"

        const val DEFAULT_URL = "http://192.168.0.82"
        const val DEFAULT_TIMEOUT = 60
        const val DEFAULT_MAX_RETRIES = 3
        const val DEFAULT_RETRY_INTERVAL = 5
        const val DEFAULT_LECTURISTA = 2
        const val DEFAULT_IMPRESORA ="00:00:00:00:00:00"

        fun initializeDefaultConfig(context: Context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val editor = prefs.edit()

            if (!prefs.contains(KEY_URL)) editor.putString(KEY_URL, DEFAULT_URL)
            if (!prefs.contains(KEY_TIMEOUT)) editor.putInt(KEY_TIMEOUT, DEFAULT_TIMEOUT)
            if (!prefs.contains(KEY_MAX_RETRIES)) editor.putInt(KEY_MAX_RETRIES, DEFAULT_MAX_RETRIES)
            if (!prefs.contains(KEY_RETRY_INTERVAL)) editor.putInt(KEY_RETRY_INTERVAL, DEFAULT_RETRY_INTERVAL)
            if (!prefs.contains(KEY_LECTURISTA)) editor.putInt(KEY_LECTURISTA, DEFAULT_LECTURISTA)
            if (!prefs.contains(KEY_IMPRESORA)) editor.putString(KEY_IMPRESORA, DEFAULT_IMPRESORA)
            editor.apply()
        }
    }

    fun getUrl(): String = sharedPreferences.getString(KEY_URL, DEFAULT_URL) ?: DEFAULT_URL
    fun setUrl(url: String) {
        sharedPreferences.edit().putString(KEY_URL, url).apply()
    }

    fun getTimeout(): Int = sharedPreferences.getInt(KEY_TIMEOUT, DEFAULT_TIMEOUT)
    fun setTimeout(timeout: Int) {
        sharedPreferences.edit().putInt(KEY_TIMEOUT, timeout).apply()
    }

    fun getMaxRetries(): Int = sharedPreferences.getInt(KEY_MAX_RETRIES, DEFAULT_MAX_RETRIES)
    fun setMaxRetries(maxRetries: Int) {
        sharedPreferences.edit().putInt(KEY_MAX_RETRIES, maxRetries).apply()
    }

    fun getRetryInterval(): Int = sharedPreferences.getInt(KEY_RETRY_INTERVAL, DEFAULT_RETRY_INTERVAL)
    fun setRetryInterval(retryInterval: Int) {
        sharedPreferences.edit().putInt(KEY_RETRY_INTERVAL, retryInterval).apply()
    }

    fun getImpresora():  String = sharedPreferences.getString(KEY_IMPRESORA, DEFAULT_IMPRESORA) ?: DEFAULT_IMPRESORA
    fun setImpresora(impresora: String) {
        sharedPreferences.edit().putString(KEY_IMPRESORA, impresora).apply()
    }


    fun getLecturista(): Int = sharedPreferences.getInt(KEY_LECTURISTA, DEFAULT_LECTURISTA)
    fun setLecturista(lecturista: Int) {
        sharedPreferences.edit().putInt(KEY_LECTURISTA, lecturista).apply()
    }


    fun setCurrentLecturaId(id: Int) {
        val editor = sharedPreferences.edit()
        editor.putInt("currentLecturaId", id)
        editor.apply()
    }
}

