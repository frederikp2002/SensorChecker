package dk.frederikp2002.sensorchecker

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import dk.frederikp2002.sensorchecker.ui.theme.SensorCheckerTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SensorCheckerTheme {
                App()
            }
        }
    }
}

fun getSensorManager(context: Context): SensorManager {
    return context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
}

fun getRotationSensor(sensorManager: SensorManager): Sensor? {
    return sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
}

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

@Composable
fun App() {
    val context = LocalContext.current

    val db = remember {
        Room.databaseBuilder(context, AppDatabase::class.java, "sensorchecker-database").build()
    }

    val azimuthValues by db.azimuthDao()
        .getAllAzimuth()
        .collectAsState(initial = emptyList())

    var azimuth by remember {
        mutableFloatStateOf(0f)
    }

    DisposableEffect(Unit) {
        val sensorManager = getSensorManager(context)

        val rotationSensor = getRotationSensor(sensorManager)

        val sensorListener = createSensorListener(
            onAzimuthChanged = { newAzimuth ->
                azimuth = newAzimuth
            }
        )

        sensorManager.registerListener(
            sensorListener,
            rotationSensor,
            SensorManager.SENSOR_DELAY_UI
        )

        // Unlistens the sensor if not used. Avoids draining the battery.
        onDispose {
            sensorManager.unregisterListener(sensorListener)
        }
    }

    Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally)
    {

        // "Your orientation is COMPASS-DIRECTION (AZIMUTH ORIENTATION)"
        Text(
            buildAnnotatedString {
                withStyle(style = SpanStyle(fontSize = 16.sp)) {
                    append("Your orientation is ")
                }

                withStyle(style = SpanStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)) {
                    append("${getCompassDirection(azimuth)} (${azimuth.roundToInt()}°)")
                }
            }
        )


        Row(modifier = Modifier) {
            // "Save Orientation" button

            val scope = rememberCoroutineScope()

            Button(
                onClick = {
                    scope.launch {
                        db.azimuthDao().insertAzimuth(
                            AzimuthDataEntity(
                                azimuth = azimuth,
                                compassDirection = getCompassDirection(azimuth)
                            )
                        )
                    }
                }, // TODO: Make the button actually save azimuth & compass orientation into Room DB
                colors = ButtonDefaults.buttonColors(containerColor = Color(178, 242, 187))
            ) {

                Text("Save Orientation", color = Color.Black, fontWeight = FontWeight.Black)
            }

            Spacer(modifier = Modifier.padding(8.dp))

            Button(
                onClick = {

                    scope.launch {
                        db.azimuthDao().deleteAllAzimuth()
                    }

                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(255, 201, 201))
            ) {
                Text("Clear List", color = Color.Black, fontWeight = FontWeight.Black)
            }
        }

        // History of saved azimuth values and compass directions
        if(azimuthValues.size > 0) {
            azimuthValues.forEach { azimuth ->
                Text("Azimuth: ${azimuth.azimuth.toInt()} (${azimuth.compassDirection})")
            }
        } else {
            Text("No saved orientations!")
        }

    }
}

@Entity
data class AzimuthDataEntity(
    @PrimaryKey (autoGenerate = true) val uid: Int = 0,
    @ColumnInfo(name = "azimuth_value") val azimuth: Float,
    @ColumnInfo(name = "compass_direction") val compassDirection: String
)

@Dao
interface AzimuthDao {
    @Query("SELECT * FROM AzimuthDataEntity")
    fun getAllAzimuth(): Flow<List<AzimuthDataEntity>>   // reactive list

    @Insert
    suspend fun insertAzimuth(azimuth: AzimuthDataEntity)

    @Query("DELETE FROM AzimuthDataEntity")
    suspend fun deleteAllAzimuth()
}

@Database(entities = [AzimuthDataEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun azimuthDao(): AzimuthDao
}