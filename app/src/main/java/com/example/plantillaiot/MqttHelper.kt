package com.example.plantillaiot

import android.util.Log
import android.widget.Toast
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence

class MqttHelper(
    private var onMessageReceived: (String) -> Unit,
    private var onStatusChanged: (String) -> Unit) {
    private var mqttClient: MqttClient? = null
    private val TAG = "MqttHelper"

    fun connect(brokerUrl: String, topic: String) {// tcp://broker.hivemp.com:1883, ruta de esp32
        try {
            // EVITAR DUPLICADOS: Si ya está conectado, no creamos otro cliente
            if (mqttClient?.isConnected == true) {
                Log.d(TAG, "Ya conectado. Evitando duplicidad de suscripción.")
                return
            }

            // LIMPIEZA: Si existe un cliente desconectado, lo cerramos antes de crear uno nuevo
            mqttClient?.let {
                if (!it.isConnected) it.close()
            }

            val persistence = MemoryPersistence()
            // Generamos un ID de cliente único para evitar que el broker nos rechace
            val clientId = MqttClient.generateClientId()
            mqttClient = MqttClient(brokerUrl, clientId, persistence)

            val options = MqttConnectOptions().apply {
                isCleanSession = true // Esto limpia suscripciones viejas en el broker
                connectionTimeout = 10
                keepAliveInterval = 60
                // Opcional: si usas HiveMQ con usuario/pass, se pondrían aquí
            }

            mqttClient?.setCallback(object : MqttCallback {
                override fun connectionLost(cause: Throwable?) {
                    Log.e(TAG, "Conexión perdida: ${cause?.message}")
                    onStatusChanged("Desconectado")
                }

                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    message?.let {
                        val payload = String(it.payload)
                        // Log único para evitar spam
                        Log.d(TAG, "Dato de [$topic]: $payload")
                        onMessageReceived(payload)
                    }
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {}
            })

            mqttClient?.connect(options)
            mqttClient?.subscribe(topic, 1)
            Log.d(TAG, "Conectado exitosamente con ID: $clientId")
            onStatusChanged("Conectado")

        } catch (e: MqttException) {
            Log.e(TAG, "Error al conectar: ${e.reasonCode} - ${e.message}")
            onStatusChanged("Error: ${e.message}")
        }
    }

    fun publish(topic: String, message: String) {
        try {
            if (isConnected()) {
                val mqttMessage = MqttMessage(message.toByteArray())
                mqttMessage.qos = 1
                mqttClient?.publish(topic, mqttMessage)
                Log.d(TAG, "Mensaje publicado en $topic: $message")
            } else {
                Log.w(TAG, "No se pudo publicar, cliente MQTT desconectado")
            }
        } catch (e: MqttException) {
            Log.e(TAG, "Error al publicar: ${e.message}")
        }
    }

    fun isConnected(): Boolean {
        return mqttClient?.isConnected ?: false
    }

    fun disconnect() {
        try {
            if (mqttClient?.isConnected == true) {
                mqttClient?.disconnect()
                mqttClient?.close() // Importante cerrar el recurso
                Log.d(TAG, "Desconectado y cerrado correctamente")
            }
        } catch (e: MqttException) {
            Log.e(TAG, "Error al desconectar: ${e.message}")
        }
    }
    fun updateCallback(newCallback: (String) -> Unit) {
        this.onMessageReceived = newCallback
    }
    fun updateStatusCallback(newCallback: (String) -> Unit) {
        this.onStatusChanged = newCallback
    }
}