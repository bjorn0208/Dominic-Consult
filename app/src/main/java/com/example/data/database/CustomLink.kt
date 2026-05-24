package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_links")
data class CustomLink(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val url: String,
    val iconName: String = "Link" // Or "Language", "Security", etc.
)
