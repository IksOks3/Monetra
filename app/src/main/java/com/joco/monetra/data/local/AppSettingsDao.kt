package com.joco.monetra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO interface used for accessing app settings data from Room database.
@Dao
interface AppSettingsDao {

    // Returns app settings as a Flow to observe changes in real time.
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun getSettings(): Flow<AppSettingsEntity?>

    // Saves or updates app settings in the database.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettingsEntity)

    // Deletes all saved app settings from the database.
    @Query("DELETE FROM app_settings")
    suspend fun deleteSettings()
}