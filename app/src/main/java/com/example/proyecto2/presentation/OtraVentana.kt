package com.example.proyecto2.presentation // Asegúrate de que el paquete es correcto

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.content.Context
import android.util.Log
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.example.proyecto2.R
import com.google.android.gms.wearable.Wearable

class OtraVentana : ComponentActivity(), SensorEventListener {

    private lateinit var sensorDataTextView: TextView // Declaración del TextView
    private lateinit var sensorManager: SensorManager
    private var sensor:Sensor?=null

    private var sensorType = Sensor.TYPE_ACCELEROMETER

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.otra_ventana)

        // **Inicialización del TextView usando el ID 'texto'**
        sensorDataTextView = findViewById(R.id.texto)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensor = sensorManager.getDefaultSensor(sensorType)

        // Comprobar si el sensor está disponible
        if (sensor == null) {
            sensorDataTextView.text = "Acelerómetro NO disponible en el dispositivo."
            Log.e("OtraVentana", "Acelerómetro no disponible.")
        } else {
            sensorDataTextView.text = "Acelerómetro Iniciado. Mueva el dispositivo..."
        }

        startSensor()
    }

    private fun sendMessage(){
        val sendMessageResult = Wearable.getMessageClient(activityContext!!)
            .sendMessage(nodeID, PAYLOAD_PATH, "hola mundo".toByteArray())
            .addOnSuccessListener {
                Log.d("sendMessage", "Mensaje enviado correctamente")
            }
            .addOnFailureListener { exception ->
                Log.d("sendMessage", "Error al enviar mensaje: ${e.message}")
            }
    }

    private fun startSensor() {
        // No se requiere comprobación de permisos para el Acelerómetro

        if (sensor != null) {
            // Registra el listener. Usamos SENSOR_DELAY_UI para actualizaciones visuales.
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
            Log.d("OtraVentana", "Acelerómetro registrado.")
        }
    }

    override fun onAccuracyChanged(p0: Sensor?, p1: Int) {
        // No se requiere acción aquí.
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == sensorType) {
            // El acelerómetro reporta las fuerzas en los tres ejes: X, Y, y Z.
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // **Actualiza el TextView con los datos de los tres ejes**
            sensorDataTextView.text = """
                Acelerómetro (m/s²):
                X: ${String.format("%.2f", x)}
                Y: ${String.format("%.2f", y)}
                Z: ${String.format("%.2f", z)}
            """.trimIndent()

            // Log.d eliminado del código final, pero se deja un Log más específico:
            // (La visualización en el TextView cumple el objetivo principal)
        }
    }

    override fun onPause() {
        super.onPause()
        // Es crucial desregistrar el listener
        sensorManager.unregisterListener(this)
    }

    override fun onResume() {
        super.onResume()
        // Vuelve a registrar el listener al reanudar la actividad
        sensor?.also { acc ->
            sensorManager.registerListener(this, acc, SensorManager.SENSOR_DELAY_UI)
        }
    }
}