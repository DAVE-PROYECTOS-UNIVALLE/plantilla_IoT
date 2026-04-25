package com.example.plantillaiot

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SensorGroupActivityA : AppCompatActivity() {
    // Declaración de los 4 botones
    private lateinit var btnLed1: Button
    private lateinit var btnLed2: Button
    private lateinit var btnLed3: Button
    private lateinit var btnLed4: Button
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sensor_group_activity)

        val bridge = (application as IoTApp).bridge
        btnLed1 = findViewById(R.id.btnLed1)
        btnLed2 = findViewById(R.id.btnLed2)
        btnLed3 = findViewById(R.id.btnLed3)
        btnLed4 = findViewById(R.id.btnLed4)
        tvStatus = findViewById(R.id.tvLiveValue)

        btnLed1.setOnClickListener {
            bridge.send("esp32/leds", "1")
            tvStatus.text = "Enviado: 1"
        }

        btnLed2.setOnClickListener {
            bridge.send("esp32/leds", "2")
            tvStatus.text = "Enviado: 2"
        }

        btnLed3.setOnClickListener {
            bridge.send("esp32/leds", "3")
            tvStatus.text = "Enviado: 3"
        }

        btnLed4.setOnClickListener {
            bridge.send("esp32/leds", "4")
            tvStatus.text = "Enviado: 4"
        }

        // --- RECEPCIÓN WIFI (MQTT) ---
        // Reconfiguramos el callback del helper que ya existe
        (application as IoTApp).mqttHelper.updateCallback{ datos ->
            runOnUiThread {
                tvStatus.text = "MQTT Sensor: $datos"
            }
        }
        (application as IoTApp).mqttHelper.updateStatusCallback { estado ->
            runOnUiThread {
                // si el esp32 manda muchos errores seguidos se llenaria de toast por lo que se deberia usar un textview
                // pero esta bien por el momento usar toast
                Toast.makeText(this, estado, Toast.LENGTH_SHORT).show()
            }
        }

        // --- RECEPCIÓN BLUETOOTH ---
        (application as IoTApp).btHelper.setOnMessageReceived { datos ->
            runOnUiThread {
                // Aquí 'datos' es lo que el ESP32 envió con SerialBT.println()
                tvStatus.text = "BT Sensor: $datos"
            }
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}