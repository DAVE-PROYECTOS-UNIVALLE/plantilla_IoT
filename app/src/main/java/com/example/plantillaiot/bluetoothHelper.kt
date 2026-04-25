package com.example.plantillaiot

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import java.util.UUID

class bluetoothHelper(private val context: Context) {
    private var btSocket: BluetoothSocket? = null
    private val uuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private var onMessageReceived: ((String) -> Unit)? = null
    fun connect(address: String): Boolean { // 00:dd:45:89:
        return try {
            val device = BluetoothAdapter.getDefaultAdapter().getRemoteDevice(address)
            btSocket = device.createRfcommSocketToServiceRecord(uuid)
            btSocket?.connect()
            startListening()
            true
        } catch (e: Exception) { false }
    }

    // MÉTODO 2: NUEVO - Conectar por Nombre del dispositivo
    @SuppressLint("MissingPermission")
    fun connectByName(deviceName: String): Boolean {
        return try {
            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

            // Obtenemos la lista de dispositivos ya vinculados
            val pairedDevices: Set<BluetoothDevice> = bluetoothAdapter.bondedDevices

            // Buscamos el que coincida con el nombre (ignorando mayúsculas/minúsculas)
            val device = pairedDevices.find { it.name.equals(deviceName, ignoreCase = true) }

            if (device != null) {
                // Si lo encuentra, usamos su dirección MAC para conectar normalmente
                return connect(device.address)
            } else {
                false // No se encontró ningún dispositivo vinculado con ese nombre
            }
        } catch (e: Exception) { false }
    }
    private fun startListening() {
        Thread {
            val reader = btSocket?.inputStream?.bufferedReader()
            try {
                while (isConnected()) {
                    // Espera una línea de texto del ESP32 (SerialBT.println) obligatorio usar ln en el ESP32
                    val line = reader?.readLine()
                    if (line != null) {
                        onMessageReceived?.invoke(line)
                    }
                }
            } catch (e: Exception) { /* Conexión cerrada */ }
        }.start()
    }
    fun send(message: String) {
        try {
            btSocket?.outputStream?.write(message.toByteArray())
        } catch (e: Exception) { /* Manejar error */ }
    }
    fun setOnMessageReceived(callback: (String) -> Unit) {
        this.onMessageReceived = callback
    }
    fun isConnected(): Boolean = btSocket?.isConnected ?: false
}