package com.joco.monetra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import androidx.room.Delete
import androidx.room.Update

// DAO interface used for managing recurring bills in Room database.
@Dao
interface RecurringBillDao {

    // Returns all recurring bills sorted by due day.
    @Query(
        "SELECT * FROM recurring_bills ORDER BY dueDay ASC"
    )
    fun getRecurringBills(): Flow<List<RecurringBillEntity>>

    // Inserts a new recurring bill or replaces an existing one.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringBill(
        bill: RecurringBillEntity
    )

    // Deletes a selected recurring bill from the database.
    @Delete
    suspend fun deleteRecurringBill(bill: RecurringBillEntity)

    // Updates an existing recurring bill with new data.
    @Update
    suspend fun updateRecurringBill(bill: RecurringBillEntity)

    // Deletes all recurring bills from the database.
    @Query("DELETE FROM recurring_bills")
    suspend fun deleteAllRecurringBills()
}