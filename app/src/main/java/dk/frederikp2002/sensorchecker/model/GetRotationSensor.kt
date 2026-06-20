package dk.frederikp2002.sensorchecker.model

import android.hardware.Sensor
import android.hardware.SensorManager

class GetRotationSensor {

    fun getRotationSensor(sensorManager: SensorManager): Sensor? {
        return sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }

}