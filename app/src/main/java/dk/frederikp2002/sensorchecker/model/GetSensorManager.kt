package dk.frederikp2002.sensorchecker.model

import android.content.Context
import android.hardware.SensorManager

class GetSensorManager {

    fun getSensorManager(context: Context): SensorManager {
        return context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

}