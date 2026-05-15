package com.joco.monetra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import androidx.room.Delete
import androidx.room.Update

@Dao
interface RecurringBillDao {

    @Query(
        "SELECT * FROM recurring_bills ORDER BY dueDay ASC"
    )
    fun getRecurringBills(): Flow<List<RecurringBillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringBill(
        bill: RecurringBillEntity
    )

    @Delete
    suspend fun deleteRecurringBill(bill: RecurringBillEntity)

    @Update
    suspend fun updateRecurringBill(bill: RecurringBillEntity)

    @Query("DELETE FROM recurring_bills")
    suspend fun deleteAllRecurringBills()
}