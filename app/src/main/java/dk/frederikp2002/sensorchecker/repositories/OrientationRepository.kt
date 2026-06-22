package dk.frederikp2002.sensorchecker.repositories

import android.content.Context
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.room.Room
import dk.frederikp2002.sensorchecker.data.AppDatabase
import dk.frederikp2002.sensorchecker.data.AzimuthEntity
import dk.frederikp2002.sensorchecker.model.createSensorListener
import dk.frederikp2002.sensorchecker.model.getCompassDirection
import dk.frederikp2002.sensorchecker.model.getRotationSensor
import dk.frederikp2002.sensorchecker.model.getSensorManager
import kotlinx.coroutines.flow.Flow

class OrientationRepository(context: Context) {

    // Build database and fetch DAO
    private val db = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "sensorchecker-database"
    )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    private val dao = db.azimuthDao()

    // Fetch all Azimuth entities
    fun history(): Flow<List<AzimuthEntity>> = dao.getAllAzimuth()

    // Save Azimuth value
    suspend fun save(azimuth: Float) {
        dao.insertAzimuth(
            AzimuthEntity(
                azimuth = azimuth,
                compassDirection = getCompassDirection(azimuth)
            )
        )
    }

    // Delete all Azimuth entities in database
    suspend fun clear() {
        dao.deleteAllAzimuth()
    }

    private val sensorManager = getSensorManager(context)
    private val rotationSensor = getRotationSensor(sensorManager)
    private var sensorListener: SensorEventListener? = null

    fun startListening(onAzimuth: (Float) -> Unit) {
        val listener = createSensorListener(onAzimuth)
        sensorListener = listener
        sensorManager.registerListener(
            listener,
            rotationSensor,
            SensorManager.SENSOR_DELAY_UI
        )
    }

    fun stopListening() {
        sensorManager.unregisterListener(sensorListener)
    }
}