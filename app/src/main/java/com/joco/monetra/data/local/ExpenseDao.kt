package com.joco.monetra.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import androidx.room.Update

// DAO interface used for managing expense data in Room database.
@Dao
interface ExpenseDao {

    // Returns all expenses sorted by newest first.
    @Query("SELECT * FROM expenses ORDER BY id DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    // Inserts a new expense or replaces an existing one if IDs match.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    // Deletes a selected expense from the database.
    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    // Updates an existing expense with new data.
    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    // Deletes all expenses from the database.
    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()
}