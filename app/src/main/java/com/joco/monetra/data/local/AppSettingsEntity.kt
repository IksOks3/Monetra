package com.joco.monetra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val currencyCode: String = "EUR",
    val currencySymbol: String = "€"
)