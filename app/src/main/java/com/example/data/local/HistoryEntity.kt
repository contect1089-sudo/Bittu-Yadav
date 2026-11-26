package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class HistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val expression: String,
  val result: String,
  val mode: String,
  val timestamp: Long = System.currentTimeMillis(),
)
