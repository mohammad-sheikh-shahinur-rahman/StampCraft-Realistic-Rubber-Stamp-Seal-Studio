package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stamps")
data class StampEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val configJson: String,
    val timestamp: Long = System.currentTimeMillis()
)
