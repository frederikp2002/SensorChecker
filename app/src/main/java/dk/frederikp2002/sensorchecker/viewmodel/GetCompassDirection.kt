package dk.frederikp2002.sensorchecker.viewmodel

class GetCompassDirection {

    fun getCompassDirection(azimuth: Float): String {
        if (azimuth >= 337.5f || azimuth < 22.5f) {
            return "North"
        }

        if (azimuth >= 22.5f && azimuth < 67.5f) {
            return "North-East"
        }

        if (azimuth >= 67.5f && azimuth < 112.5f) {
            return "East"
        }

        if (azimuth >= 112.5f && azimuth < 157.5f) {
            return "South-East"
        }

        if (azimuth >= 157.5f && azimuth < 202.5f) {
            return "South"
        }

        if (azimuth >= 202.5f && azimuth < 247.5f) {
            return "South-West"
        }

        if (azimuth >= 247.5f && azimuth < 292.5f) {
            return "West"
        }

        return "North-West"
    }

}