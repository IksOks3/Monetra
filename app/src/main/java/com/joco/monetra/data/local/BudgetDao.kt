package com.joco.monetra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO interface used for managing monthly budget data in Room database.
@Dao
interface BudgetDao {

    // Returns the saved budget as a Flow for real-time updates.
    @Query("SELECT * FROM budget WHERE id = 1")
    fun getBudget(): Flow<BudgetEntity?>

    // Saves or updates the current budget in the database.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBudget(budget: BudgetEntity)

    // Deletes all stored budget data from the database.
    @Query("DELETE FROM budget")
    suspend fun deleteBudget()
}