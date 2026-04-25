package com.example.plantillaiot

import android.app.Application
import android.util.Log

class IoTApp: Application() {
    lateinit var btHelper: bluetoothHelper
    lateinit var mqttHelper: MqttHelper
    lateinit var bridge: ConnectionBridge

    override fun onCreate() {
        super.onCreate()
        btHelper = bluetoothHelper(this)
        // Callback para recibir datos y distribuirlos (puedes usar LiveData aquí)
        mqttHelper = MqttHelper({ data -> }, { status ->
            // Por ahora vacío o un Log
            Log.d("MQTT_STATUS", status)
        })
        bridge = ConnectionBridge(mqttHelper, btHelper)
    }
}