package com.example.plantillaiot

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    lateinit var btnGoConfig : Button
    lateinit var btnGoSensor : Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        solicitarPermisos()
        btnGoConfig = findViewById(R.id.btnGoConfig)
        btnGoSensor = findViewById(R.id.btnGoSensors)

        btnGoConfig.setOnClickListener {
            startActivity(Intent(
                this,
                ConnectivityActivity::class.java))
        }
        btnGoSensor.setOnClickListener {
            // verificar si no hay una conexión previa
            val app = application as IoTApp
            if (!app.btHelper.isConnected() && !app.mqttHelper.isConnected()) {
                Toast.makeText(this, "Aviso: No hay conexión activa aún", Toast.LENGTH_SHORT).show()
            }
            startActivity(Intent(
                this,
                SensorGroupActivityA::class.java))
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    private fun solicitarPermisos() {
        val permisos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                android.Manifest.permission.BLUETOOTH_SCAN,
                android.Manifest.permission.BLUETOOTH_CONNECT,
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        } else {
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }

        requestPermissions(permisos, 100)
    }
}