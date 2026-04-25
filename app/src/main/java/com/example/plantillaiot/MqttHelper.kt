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
            // MemoryPersistence evita guardar mensajes en el disco del celular
            val persistence = MemoryPersistence()
            mqttClient = MqttClient(brokerUrl, MqttClient.generateClientId(), persistence)

            val options = MqttConnectOptions().apply {
                isCleanSession = true
                connectionTimeout = 10
                keepAliveInterval = 60
            }

            mqttClient?.setCallback(object : MqttCallback {
                override fun connectionLost(cause: Throwable?) {
                    onStatusChanged("Conexión perdida: ${cause?.message}")
                    Log.d(TAG, "Conexión perdida: ${cause?.message}")
                    // Usamos un Handler para enviar el Toast al hilo principal
                }

                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    val payload = String(message!!.payload)
                    Log.d(TAG, "Mensaje recibido de [$topic]: $payload")
                    // Enviamos el dato a la UI a través del callback
                    onMessageReceived(payload)
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {
                    // Confirmación de que el mensaje llegó al broker
                }
            })

            mqttClient?.connect(options)
            mqttClient?.subscribe(topic, 1) // QOS 1 asegura la entrega
            Log.d(TAG, "Conectado exitosamente al broker y suscrito a $topic")

        } catch (e: MqttException) {
            Log.e(TAG, "Error al conectar MQTT: ${e.message}")
            onStatusChanged("Error de conexión: ${e.message}")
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
            mqttClient?.disconnect()
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }
    fun updateCallback(newCallback: (String) -> Unit) {
        this.onMessageReceived = newCallback
    }
    fun updateStatusCallback(newCallback: (String) -> Unit) {
        this.onStatusChanged = newCallback
    }
}