package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "access_logs")
data class AccessLog(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val matriculaOrSiape: String,
  val userName: String,
  val bond: String,
  val courseOrDept: String,
  val granted: Boolean,
  val reason: String,
  val doorName: String = "Catraca Principal - Prédio Cotada",
  val timestamp: Long = System.currentTimeMillis()
)
