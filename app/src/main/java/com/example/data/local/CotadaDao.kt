package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AccessLog
import com.example.data.model.Classroom
import com.example.data.model.TicketMessage
import com.example.data.model.UfpelUser
import kotlinx.coroutines.flow.Flow

@Dao
interface CotadaDao {
  // --- UFPel Users ---
  @Query("SELECT * FROM ufpel_users ORDER BY name ASC")
  fun getAllUsers(): Flow<List<UfpelUser>>

  @Query("SELECT * FROM ufpel_users WHERE LOWER(matriculaOrSiape) = LOWER(:idStr) LIMIT 1")
  suspend fun getUserByMatriculaOrSiape(idStr: String): UfpelUser?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertUser(user: UfpelUser): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertUsers(users: List<UfpelUser>)

  @Update
  suspend fun updateUser(user: UfpelUser)

  @Delete
  suspend fun deleteUser(user: UfpelUser)

  @Query("DELETE FROM ufpel_users WHERE id = :id")
  suspend fun deleteUserById(id: Long)

  @Query("DELETE FROM ufpel_users")
  suspend fun clearUsers()

  @Query("SELECT COUNT(*) FROM ufpel_users")
  suspend fun countUsers(): Int

  // --- Access Logs ---
  @Query("SELECT * FROM access_logs ORDER BY timestamp DESC")
  fun getAllLogs(): Flow<List<AccessLog>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: AccessLog): Long

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertLogs(logs: List<AccessLog>)

  @Query("SELECT COUNT(*) FROM access_logs")
  suspend fun countLogs(): Int

  @Query("DELETE FROM access_logs")
  suspend fun clearLogs()

  // --- Classrooms ---
  @Query("SELECT * FROM classrooms ORDER BY code ASC")
  fun getAllClassrooms(): Flow<List<Classroom>>

  @Query("SELECT * FROM classrooms WHERE id = :id LIMIT 1")
  suspend fun getClassroomById(id: Long): Classroom?

  @Query("SELECT * FROM classrooms WHERE LOWER(code) = LOWER(:code) LIMIT 1")
  suspend fun getClassroomByCode(code: String): Classroom?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertClassroom(classroom: Classroom): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertClassrooms(classrooms: List<Classroom>)

  @Update
  suspend fun updateClassroom(classroom: Classroom)

  @Delete
  suspend fun deleteClassroom(classroom: Classroom)

  @Query("DELETE FROM classrooms WHERE id = :id")
  suspend fun deleteClassroomById(id: Long)

  @Query("SELECT COUNT(*) FROM classrooms")
  suspend fun countClassrooms(): Int

  // --- Direction Tickets ---
  @Query("SELECT * FROM ticket_messages ORDER BY timestamp DESC")
  fun getAllTickets(): Flow<List<TicketMessage>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTicket(ticket: TicketMessage): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTickets(tickets: List<TicketMessage>)

  @Update
  suspend fun updateTicket(ticket: TicketMessage)

  @Query("SELECT COUNT(*) FROM ticket_messages")
  suspend fun countTickets(): Int
}
