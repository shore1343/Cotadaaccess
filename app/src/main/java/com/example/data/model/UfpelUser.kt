package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "ufpel_users",
  indices = [Index(value = ["matriculaOrSiape"], unique = true)]
)
data class UfpelUser(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val matriculaOrSiape: String,
  val name: String,
  val bond: String, // "Discente", "Docente", "Técnico-Administrativo"
  val courseOrDept: String,
  val email: String,
  val status: String = "Ativo", // "Ativo", "Trancado", "Inativo"
  val avatarColorHex: String = "#0284C7"
)
