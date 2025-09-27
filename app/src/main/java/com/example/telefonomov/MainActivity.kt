package com.example.telefonomov

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import com.example.telefonomov.Configuraciones.ConfigPreferences

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // inicializa las configuraciones

        ConfigPreferences.initializeDefaultConfig(this)

        // Configurar cada botón con su evento de clic
        findViewById<Button>(R.id.buttonImportarDatos).setOnClickListener {
            Toast.makeText(this, "Importar Datos seleccionado", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ImportarDatosActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.buttonCapturarLecturas).setOnClickListener {
           // Toast.makeText(this, "Capturar Lecturas seleccionado", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, CapturarLecturasActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.buttonLecturasCapturadas).setOnClickListener {
            Toast.makeText(this, "Lecturas Capturadas seleccionado", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LecturasCapturadasActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.buttonLecturasFaltantes).setOnClickListener {
            Toast.makeText(this, "Lecturas Faltantes seleccionado", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LecturasFaltantesActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.buttonEntregarDatos).setOnClickListener {
            val intent = Intent(this, EnviarDatosActivity::class.java)
            startActivity(intent)

            Toast.makeText(this, "Entregar los Datos seleccionado", Toast.LENGTH_SHORT).show()
        }

        val fabConfig = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fab_config)

        // Acción para abrir la actividad de configuración
        fabConfig.setOnClickListener {
            val intent = Intent(this, ConfigActivity::class.java)
            startActivity(intent)
        }
    }
}