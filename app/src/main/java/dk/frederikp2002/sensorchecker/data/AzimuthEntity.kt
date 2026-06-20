package dk.frederikp2002.sensorchecker.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class AzimuthEntity(
    @PrimaryKey (autoGenerate = true) val uid: Int = 0,
    @ColumnInfo(name = "azimuth_value") val azimuth: Float,
    @ColumnInfo(name = "compass_direction") val compassDirection: String
)