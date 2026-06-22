package dk.frederikp2002.sensorchecker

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import dk.frederikp2002.sensorchecker.ui.theme.SensorCheckerTheme
import dk.frederikp2002.sensorchecker.viewmodel.OrientationViewModel
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SensorCheckerTheme() {
                val viewModel: OrientationViewModel = viewModel()
                val history by viewModel.history.collectAsState(initial = emptyList())

                Column(modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    // Show current orientation based on the sensor
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(fontSize = 16.sp)) {
                                append("Your orientation is " )
                            }

                            withStyle(style = SpanStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)) {
                                append("${viewModel.direction} (${viewModel.azimuth.roundToInt()}°)")
                            }
                        }
                    )

                    Row(modifier = Modifier) {
                        // "Save Orientation" button
                        Button(
                            onClick = { viewModel.save() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(178, 242, 187))
                        ) {

                            Text("Save Orientation", color = Color.Black, fontWeight = FontWeight.Black)
                        }

                        // Spacer
                        Spacer(modifier = Modifier.padding(8.dp))

                        // "Clear List" button
                        Button(
                            onClick = { viewModel.clear() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(255, 201, 201))
                        ) {
                            Text("Clear List", color = Color.Black, fontWeight = FontWeight.Black)
                        }
                    }

                    // Display list of azimuth values with compass direction
                    if (history.isNotEmpty()) {
                        history.forEach { item ->
                            Text("Azimuth: ${item.azimuth.roundToInt()}° (${item.compassDirection})")
                        }
                    } else {
                        Text("No saved orientations!")
                    }

                }
            }
        }
    }


}