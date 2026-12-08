package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "classrooms",
  indices = [Index(value = ["code"], unique = true)]
)
data class Classroom(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val code: String, // e.g., "Sala 101", "Lab 201"
  val name: String, // e.g., "Lab. de Computação CEng"
  val floor: String, // "Térreo", "1º Andar", "2º Andar", "3º Andar"
  val capacity: Int,
  val currentOccupancy: Int = 0,
  val isOccupied: Boolean = false,
  val currentLeader: String = "",
  val subject: String = "",
  val startTime: String = "",
  val endTime: String = ""
)
