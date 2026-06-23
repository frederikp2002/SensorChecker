package dk.frederikp2002.sensorchecker.model

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.util.Log
import kotlin.math.roundToInt

fun createSensorListener(
    onAzimuthChanged: (Float) -> Unit): SensorEventListener {
    return object : SensorEventListener {

        override fun onSensorChanged(event: SensorEvent) {
            val azimuth = calculateAzimuth(event)
            Log.d("SensorChecker", "Value: ${azimuth.roundToInt()}° (${getCompassDirection(azimuth)})")

            onAzimuthChanged(azimuth)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            // NOT USED
        }
    }
}