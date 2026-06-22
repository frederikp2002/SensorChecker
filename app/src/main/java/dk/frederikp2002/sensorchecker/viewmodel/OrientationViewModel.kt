package dk.frederikp2002.sensorchecker.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dk.frederikp2002.sensorchecker.repositories.OrientationRepository
import dk.frederikp2002.sensorchecker.model.getCompassDirection
import kotlinx.coroutines.launch

class OrientationViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = OrientationRepository(application)

    var azimuth by mutableFloatStateOf(0f)
        private set

    val direction: String get() = getCompassDirection(azimuth)

    val history = repo.history()

    init {
        repo.startListening { newAzimuth ->
            azimuth = newAzimuth
        }
    }

    fun save() { viewModelScope.launch { repo.save(azimuth) } }
    fun clear() { viewModelScope.launch { repo.clear() } }

    override fun onCleared() { repo.stopListening() }

}