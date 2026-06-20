package dk.frederikp2002.sensorchecker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AzimuthDAO {
    @Query("SELECT * FROM AzimuthEntity")
    fun getAllAzimuth(): Flow<List<AzimuthEntity>>   // reactive list

    @Insert
    suspend fun insertAzimuth(azimuth: AzimuthEntity)

    @Query("DELETE FROM AzimuthEntity")
    suspend fun deleteAllAzimuth()
}