package com.example.plantillaiot

class ConnectionBridge(
    private val mqtt: MqttHelper,
    private val bt: bluetoothHelper) {
    var mode: String = "AUTO" // "AUTO", "WIFI", "BT"

    fun send(topic: String, message: String) {
        try {
            when (mode) {
                "WIFI" -> if (mqtt.isConnected()) mqtt.publish(topic, message)// (esp32/led , 1)
                "BT" -> bt.send(message)
                "AUTO" -> {
                    if (mqtt.isConnected()) mqtt.publish(topic, message)
                    else bt.send(message)
                }
            }
        } catch (e: Exception) {
            // Esto evita que la App se cierre ("Crash") si falla el envío
            android.util.Log.e("Bridge", "Error al enviar: ${e.message}")
        }
    }
}