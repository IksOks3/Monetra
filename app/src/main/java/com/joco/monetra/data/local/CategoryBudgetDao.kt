package com.joco.monetra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO interface used for managing category budget data in Room database.
@Dao
interface CategoryBudgetDao {

    // Returns all saved category budgets as a Flow for real-time updates.
    @Query("SELECT * FROM category_budgets")
    fun getAllCategoryBudgets(): Flow<List<CategoryBudgetEntity>>

    // Saves or updates a category budget in the database.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCategoryBudget(
        budget: CategoryBudgetEntity
    )

    // Deletes all category budgets from the database.
    @Query("DELETE FROM category_budgets")
    suspend fun deleteAllCategoryBudgets()
}