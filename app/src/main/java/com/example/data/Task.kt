package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val category: String = "Quest", // Retro name for Tag/Category: Quest, Work, Side-Quest, Boss
    val priority: Int = 1, // 1: Low, 2: Mid, 3: High
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
