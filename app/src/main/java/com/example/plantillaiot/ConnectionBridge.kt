package com.example.plantillaiot

class ConnectionBridge(
    private val mqtt: MqttHelper,
    private val bt: bluetoothHelper) {
    var mode: String = "AUTO" // "AUTO", "WIFI", "BT"

    fun send(topic: String, message: String) {
        // Usamos un hilo para no bloquear la UI y evitar el lag del Logcat
        Thread {
            try {
                when (mode) {
                    "BT" -> bt.send(message)
                    "WIFI" -> if (mqtt.isConnected()) mqtt.publish(topic, message)
                    "AUTO" -> {
                        // --- PRIORIDAD BLUETOOTH PRIMERO ---
                        if (bt.isConnected()) {
                            bt.send(message)
                            android.util.Log.d("Bridge", "Enviado por BT (Prioridad)")
                        } else if (mqtt.isConnected()) {
                            mqtt.publish(topic, message)
                            android.util.Log.d("Bridge", "BT desconectado, enviado por WIFI")
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("Bridge", "Error al enviar: ${e.message}")
            }
        }.start()
    }
}