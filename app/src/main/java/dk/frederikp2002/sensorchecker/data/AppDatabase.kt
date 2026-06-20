package dk.frederikp2002.sensorchecker.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [AzimuthEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun azimuthDao(): AzimuthDAO
}