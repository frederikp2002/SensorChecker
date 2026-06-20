package dk.frederikp2002.sensorchecker.model

import android.hardware.SensorEvent
import android.hardware.SensorManager

class CalculateAzimuth {

    fun calculateAzimuth(event: SensorEvent): Float {
        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)

        SensorManager.getRotationMatrixFromVector(
            rotationMatrix,
            event.values
        )

        SensorManager.getOrientation(
            rotationMatrix,
            orientationAngles
        )

        val azimuthInRadians = orientationAngles[0]

        val azimuthInDegrees = Math.toDegrees(
            azimuthInRadians.toDouble()
        ).toFloat()

        val positiveAzimuth = (azimuthInDegrees + 360) % 360

        return positiveAzimuth
    }

}