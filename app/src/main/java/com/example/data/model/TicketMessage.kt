package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "ticket_messages",
  indices = [Index(value = ["protocol"], unique = true)]
)
data class TicketMessage(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val protocol: String,
  val senderName: String,
  val senderMatricula: String,
  val senderEmail: String,
  val subject: String,
  val urgency: String, // "Baixa", "Média", "Alta"
  val message: String,
  val status: String = "Enviado", // "Enviado", "Em Análise", "Respondido"
  val adminResponse: String = "",
  val timestamp: Long = System.currentTimeMillis()
)
