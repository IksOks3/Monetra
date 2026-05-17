package com.joco.monetra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Room entity that stores app settings like selected currency.
@Entity(tableName = "app_settings")
data class AppSettingsEntity(

    // Fixed ID used for storing a single settings record.
    @PrimaryKey
    val id: Int = 1,

    // Selected currency code used across the app.
    val currencyCode: String = "EUR",

    // Currency symbol displayed in the UI.
    val currencySymbol: String = "€"
)