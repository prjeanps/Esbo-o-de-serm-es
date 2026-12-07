package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sermons")
data class SermonEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val church: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val scriptureText: String = "",
    val introduction: String = "",
    val topicsJson: String = "[]",
    val conclusion: String = "",
    val appeal: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
