package com.joco.monetra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO interface used for managing monthly income data in Room database.
@Dao
interface IncomeDao {

    // Returns the saved income as a Flow for real-time updates.
    @Query("SELECT * FROM income WHERE id = 1")
    fun getIncome(): Flow<IncomeEntity?>

    // Saves or updates the current income in the database.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveIncome(income: IncomeEntity)

    // Deletes the stored income data from the database.
    @Query("DELETE FROM income")
    suspend fun deleteIncome()
}