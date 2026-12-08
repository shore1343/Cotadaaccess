package com.example

import com.example.data.local.CotadaDao
import com.example.data.local.SeedData
import com.example.data.model.AccessLog
import com.example.data.model.Classroom
import com.example.data.model.TicketMessage
import com.example.data.model.UfpelUser
import com.example.data.repository.CotadaRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CotadaRepositoryTest {

  private lateinit var fakeDao: InMemoryCotadaDao
  private lateinit var repository: CotadaRepository

  @Before
  fun setup() {
    fakeDao = InMemoryCotadaDao()
    repository = CotadaRepository(fakeDao)
  }

  @Test
  fun `ensureDataSeeded is idempotent across concurrent calls`() = runTest {
    val jobs = (1..5).map { async { repository.ensureDataSeeded() } }
    jobs.awaitAll()

    assertEquals(SeedData.getInitialUsers().size, fakeDao.countUsers())
    assertEquals(SeedData.getInitialClassrooms().size, fakeDao.countClassrooms())
    assertEquals(SeedData.getInitialLogs().size, fakeDao.countLogs())
    assertEquals(SeedData.getInitialTickets().size, fakeDao.countTickets())
  }

  @Test
  fun `validateAccess grants active discente and docente and denies trancado or unknown`() = runTest {
    repository.ensureDataSeeded()

    val studentLog = repository.validateAccess("20210045")
    assertTrue(studentLog.granted)
    assertEquals("Discente", studentLog.bond)

    val professorLog = repository.validateAccess("1894521")
    assertTrue(professorLog.granted)
    assertEquals("Docente", professorLog.bond)

    val lockedStudentLog = repository.validateAccess("20190332")
    assertFalse(lockedStudentLog.granted)

    val unknownLog = repository.validateAccess("99999999")
    assertFalse(unknownLog.granted)
  }

  @Test
  fun `classroom occupancy and capacity updates are clamped to valid bounds`() = runTest {
    repository.ensureDataSeeded()
    val room = repository.allClassrooms.first().first { !it.isOccupied }

    repository.occupyRoom(
      roomId = room.id,
      occupancy = room.capacity + 50,
      leader = "Prof. Dr. Ricardo Silva",
      subject = "Engenharia de Software",
      startTime = "14:00",
      endTime = "16:00"
    )

    val occupied = fakeDao.getClassroomById(room.id)!!
    assertTrue(occupied.isOccupied)
    assertEquals(room.capacity, occupied.currentOccupancy)

    // Reducing capacity below current occupancy clamps occupancy safely
    repository.updateClassroomConfig(
      roomId = room.id,
      code = occupied.code,
      name = "Sala Configurada",
      floor = occupied.floor,
      capacity = 10
    )
    val resized = fakeDao.getClassroomById(room.id)!!
    assertEquals(10, resized.capacity)
    assertEquals(10, resized.currentOccupancy)

    repository.releaseRoom(room.id)
    val released = fakeDao.getClassroomById(room.id)!!
    assertFalse(released.isOccupied)
    assertEquals(0, released.currentOccupancy)
    assertEquals("", released.currentLeader)
  }

  @Test
  fun `submitTicket assigns urgency status and protocol`() = runTest {
    val highTicket = repository.submitTicket(
      senderName = "Lucas Martins",
      senderMatricula = "20210045",
      senderEmail = "lucas@ufpel.edu.br",
      subject = "Falta de energia",
      urgency = "Alta",
      message = "Bloco A sem energia elétrica."
    )
    assertEquals("Em Análise", highTicket.status)
    assertTrue(highTicket.protocol.startsWith("DIR-2026-"))

    val mediumTicket = repository.submitTicket(
      senderName = "Beatriz Dornelles",
      senderMatricula = "20220118",
      senderEmail = "beatriz@ufpel.edu.br",
      subject = "Reserva de Auditório",
      urgency = "Média",
      message = "Solicito reserva para semana acadêmica."
    )
    assertEquals("Enviado", mediumTicket.status)
  }

  @Test
  fun `saveUserChecked rejects duplicate matricula without overwriting existing user`() = runTest {
    repository.ensureDataSeeded()
    val existing = repository.allUsers.first().first { it.matriculaOrSiape == "20210045" }

    val duplicateInsert = repository.saveUserChecked(
      UfpelUser(
        matriculaOrSiape = "20210045",
        name = "Usuário Duplicado",
        bond = "Discente",
        courseOrDept = "Engenharia Civil",
        email = ""
      )
    )
    assertTrue(duplicateInsert.isFailure)
    assertEquals(existing.name, fakeDao.getUserByMatriculaOrSiape("20210045")?.name)

    val selfUpdate = repository.saveUserChecked(existing.copy(courseOrDept = "Engenharia Elétrica"))
    assertTrue(selfUpdate.isSuccess)
    assertEquals("Engenharia Elétrica", fakeDao.getUserByMatriculaOrSiape("20210045")?.courseOrDept)
  }

  @Test
  fun `saveClassroomConfigChecked rejects duplicate room code without overwriting`() = runTest {
    repository.ensureDataSeeded()
    val room101 = repository.allClassrooms.first().first { it.code == "Sala 101" }
    val room102 = repository.allClassrooms.first().first { it.code == "Sala 102" }

    val duplicateInsert = repository.saveClassroomConfigChecked(
      Classroom(
        code = "sala 101",
        name = "Outra Sala",
        floor = "Térreo",
        capacity = 20
      )
    )
    assertTrue(duplicateInsert.isFailure)
    assertEquals(room101.name, fakeDao.getClassroomByCode("Sala 101")?.name)

    val conflictingRename = repository.saveClassroomConfigChecked(
      room102.copy(code = "Sala 101")
    )
    assertTrue(conflictingRename.isFailure)

    val validRename = repository.saveClassroomConfigChecked(
      room102.copy(name = "Sala Teórica Renovada", capacity = 50)
    )
    assertTrue(validRename.isSuccess)
    assertEquals("Sala Teórica Renovada", fakeDao.getClassroomById(room102.id)?.name)
  }
}

private class InMemoryCotadaDao : CotadaDao {
  private val users = MutableStateFlow<List<UfpelUser>>(emptyList())
  private val logs = MutableStateFlow<List<AccessLog>>(emptyList())
  private val classrooms = MutableStateFlow<List<Classroom>>(emptyList())
  private val tickets = MutableStateFlow<List<TicketMessage>>(emptyList())
  private var nextId = 1L

  override fun getAllUsers(): Flow<List<UfpelUser>> = users.map { it.sortedBy { u -> u.name } }

  override suspend fun getUserByMatriculaOrSiape(idStr: String): UfpelUser? =
    users.value.firstOrNull { it.matriculaOrSiape.equals(idStr, ignoreCase = true) }

  override suspend fun insertUser(user: UfpelUser): Long {
    val assignedId = if (user.id == 0L) nextId++ else user.id
    val stored = user.copy(id = assignedId)
    users.value = users.value.filterNot { it.matriculaOrSiape == stored.matriculaOrSiape || it.id == assignedId } + stored
    return assignedId
  }

  override suspend fun insertUsers(users: List<UfpelUser>) {
    users.forEach { insertUser(it) }
  }

  override suspend fun updateUser(user: UfpelUser) {
    users.value = users.value.map { if (it.id == user.id) user else it }
  }

  override suspend fun deleteUser(user: UfpelUser) {
    users.value = users.value.filterNot { it.id == user.id }
  }

  override suspend fun deleteUserById(id: Long) {
    users.value = users.value.filterNot { it.id == id }
  }

  override suspend fun clearUsers() {
    users.value = emptyList()
  }

  override suspend fun countUsers(): Int = users.value.size

  override fun getAllLogs(): Flow<List<AccessLog>> = logs.map { it.sortedByDescending { l -> l.timestamp } }

  override suspend fun insertLog(log: AccessLog): Long {
    val assignedId = if (log.id == 0L) nextId++ else log.id
    logs.value = logs.value + log.copy(id = assignedId)
    return assignedId
  }

  override suspend fun insertLogs(logs: List<AccessLog>) {
    logs.forEach { insertLog(it) }
  }

  override suspend fun countLogs(): Int = logs.value.size

  override suspend fun clearLogs() {
    logs.value = emptyList()
  }

  override fun getAllClassrooms(): Flow<List<Classroom>> = classrooms.map { it.sortedBy { c -> c.code } }

  override suspend fun getClassroomById(id: Long): Classroom? = classrooms.value.firstOrNull { it.id == id }

  override suspend fun getClassroomByCode(code: String): Classroom? =
    classrooms.value.firstOrNull { it.code.equals(code, ignoreCase = true) }

  override suspend fun insertClassroom(classroom: Classroom): Long {
    val assignedId = if (classroom.id == 0L) nextId++ else classroom.id
    val stored = classroom.copy(id = assignedId)
    classrooms.value = classrooms.value.filterNot { it.code == stored.code || it.id == assignedId } + stored
    return assignedId
  }

  override suspend fun insertClassrooms(classrooms: List<Classroom>) {
    classrooms.forEach { insertClassroom(it) }
  }

  override suspend fun updateClassroom(classroom: Classroom) {
    classrooms.value = classrooms.value.map { if (it.id == classroom.id) classroom else it }
  }

  override suspend fun deleteClassroom(classroom: Classroom) {
    classrooms.value = classrooms.value.filterNot { it.id == classroom.id }
  }

  override suspend fun deleteClassroomById(id: Long) {
    classrooms.value = classrooms.value.filterNot { it.id == id }
  }

  override suspend fun countClassrooms(): Int = classrooms.value.size

  override fun getAllTickets(): Flow<List<TicketMessage>> = tickets.map { it.sortedByDescending { t -> t.timestamp } }

  override suspend fun insertTicket(ticket: TicketMessage): Long {
    val assignedId = if (ticket.id == 0L) nextId++ else ticket.id
    val stored = ticket.copy(id = assignedId)
    tickets.value = tickets.value.filterNot { it.protocol == stored.protocol || it.id == assignedId } + stored
    return assignedId
  }

  override suspend fun insertTickets(tickets: List<TicketMessage>) {
    tickets.forEach { insertTicket(it) }
  }

  override suspend fun updateTicket(ticket: TicketMessage) {
    tickets.value = tickets.value.map { if (it.id == ticket.id) ticket else it }
  }

  override suspend fun countTickets(): Int = tickets.value.size
}
