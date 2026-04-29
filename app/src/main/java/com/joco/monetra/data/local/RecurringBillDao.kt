package com.joco.monetra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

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
}