package com.example.plantillaiot

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ConnectivityActivity : AppCompatActivity() {
    lateinit var btnConnectAll : Button
    lateinit var rgModeSlection: RadioGroup
    lateinit var etBroker : EditText
    lateinit var etMac : EditText
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_connectivity)
        val app = application as IoTApp
        btnConnectAll = findViewById(R.id.btnConnectAll)
        rgModeSlection = findViewById(R.id.rgModeSelection)
        etBroker = findViewById(R.id.etMqttBroker)
        etMac = findViewById(R.id.etBtMac)

        // --- AQUÍ: CARGAR DATOS GUARDADOS ---
        val prefs = getSharedPreferences("IoTConfig", MODE_PRIVATE)
        etBroker.setText(prefs.getString("last_broker", "tcp://broker.hivemq.com:1883"))
        etMac.setText(prefs.getString("last_mac", ""))

        btnConnectAll.setOnClickListener {
            val broker = etBroker.text.toString()
            val mac = etMac.text.toString()

            // --- AQUÍ: GUARDAR DATOS PARA LA PRÓXIMA VEZ ---
            prefs.edit().apply {
                putString("last_broker", broker)
                putString("last_mac", mac)
                apply()
            }

            // Actualizar modo en el Bridge
            app.bridge.mode = when(
                rgModeSlection.checkedRadioButtonId) {
                R.id.rbModeWifi -> "WIFI"
                R.id.rbModeBT -> "BT"
                else -> "AUTO"
            }

            // Conectar en hilos secundarios
            // igual hacer uin verificador en el esp32 para ver sio se conecto por bluetooth un cliente
            Thread {
                val btsuccess = if (mac.isNotEmpty()) {
                    // LÓGICA INTELIGENTE:
                    if (mac.contains(":")) {
                        // Si tiene ":", es una MAC (ej: AA:BB:CC...)
                        app.btHelper.connect(mac)
                    } else {
                        // Si no, es un nombre (ej: ESP32-GROVER)
                        app.btHelper.connectByName(mac)
                    }
                } else false
                val mqttsuccess = if (broker.isNotEmpty()) {
                    app.mqttHelper.connect(broker, "esp32/datos")
                    app.mqttHelper.isConnected()
                } else false

                runOnUiThread {
                    if (btsuccess || mqttsuccess) {
                        val medio = if (btsuccess) "Bluetooth" else "MQTT"
                        Toast.makeText(
                            this,
                            "Conectado vía $medio",
                            Toast.LENGTH_SHORT).show()
                        // Opcional: Ir automáticamente a la pantalla de sensores
                        // startIntent(Intent(this, SensorGroupActivityA::class.java))
                    } else {
                        Toast.makeText(this, "Error: Revisa el Bluetooth o el Broker", Toast.LENGTH_LONG).show()
                    }
                }
            }.start()
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}