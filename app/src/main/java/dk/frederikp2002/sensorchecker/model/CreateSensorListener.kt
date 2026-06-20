package dk.frederikp2002.sensorchecker.model

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import dk.frederikp2002.sensorchecker.calculateAzimuth

class CreateSensorListener {

    fun createSensorListener(
        onAzimuthChanged: (Float) -> Unit): SensorEventListener {
        return object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent) {
                val azimuth = calculateAzimuth(event)

                onAzimuthChanged(azimuth)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // NOT USED
            }
        }
    }

}