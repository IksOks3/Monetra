package com.joco.monetra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {

    @Query("SELECT * FROM income WHERE id = 1")
    fun getIncome(): Flow<IncomeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveIncome(income: IncomeEntity)

    @Query("DELETE FROM income")
    suspend fun deleteIncome()
}