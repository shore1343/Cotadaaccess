package com.example.data.repository

import com.example.data.local.CotadaDao
import com.example.data.local.SeedData
import com.example.data.model.AccessLog
import com.example.data.model.Classroom
import com.example.data.model.TicketMessage
import com.example.data.model.UfpelUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.random.Random

class CotadaRepository(private val dao: CotadaDao) {

  private val seedMutex = Mutex()

  val allUsers: Flow<List<UfpelUser>> = dao.getAllUsers()
  val allLogs: Flow<List<AccessLog>> = dao.getAllLogs()
  val allClassrooms: Flow<List<Classroom>> = dao.getAllClassrooms()
  val allTickets: Flow<List<TicketMessage>> = dao.getAllTickets()

  suspend fun ensureDataSeeded() = withContext(Dispatchers.IO) {
    seedMutex.withLock {
      if (dao.countUsers() == 0) {
        dao.insertUsers(SeedData.getInitialUsers())
      }
      if (dao.countClassrooms() == 0) {
        dao.insertClassrooms(SeedData.getInitialClassrooms())
      }
      if (dao.countLogs() == 0) {
        dao.insertLogs(SeedData.getInitialLogs())
      }
      if (dao.countTickets() == 0) {
        dao.insertTickets(SeedData.getInitialTickets())
      }
    }
  }

  suspend fun reseedAcademicBase() = withContext(Dispatchers.IO) {
    seedMutex.withLock {
      dao.clearUsers()
      dao.insertUsers(SeedData.getInitialUsers())
      if (dao.countClassrooms() == 0) {
        dao.insertClassrooms(SeedData.getInitialClassrooms())
      }
    }
  }

  suspend fun validateAccess(
    rawCode: String,
    doorName: String = "Catraca Principal - Prédio Cotada"
  ): AccessLog = withContext(Dispatchers.IO) {
    val cleanCode = rawCode.trim()
    val user = dao.getUserByMatriculaOrSiape(cleanCode)

    val log = if (user != null) {
      val isGranted = user.status.equals("Ativo", ignoreCase = true)
      val reason = if (isGranted) {
        "Acesso Autorizado (${user.bond} - ${user.courseOrDept})"
      } else {
        "Acesso Negado: Vínculo ${user.status} no Cobalto/UFPel"
      }
      AccessLog(
        matriculaOrSiape = user.matriculaOrSiape,
        userName = user.name,
        bond = user.bond,
        courseOrDept = user.courseOrDept,
        granted = isGranted,
        reason = reason,
        doorName = doorName,
        timestamp = System.currentTimeMillis()
      )
    } else {
      AccessLog(
        matriculaOrSiape = cleanCode.ifEmpty { "00000000" },
        userName = "Pessoa Não Cadastrada",
        bond = "Visitante / Desconhecido",
        courseOrDept = "Não Localizado",
        granted = false,
        reason = "Acesso Negado: Matrícula ou SIAPE não registrado na base CEng/UFPel",
        doorName = doorName,
        timestamp = System.currentTimeMillis()
      )
    }

    dao.insertLog(log)
    log
  }

  suspend fun clearLogs() = withContext(Dispatchers.IO) {
    dao.clearLogs()
  }

  suspend fun insertUser(user: UfpelUser) = withContext(Dispatchers.IO) {
    dao.insertUser(user)
  }

  suspend fun updateUser(user: UfpelUser) = withContext(Dispatchers.IO) {
    dao.updateUser(user)
  }

  suspend fun saveUserChecked(user: UfpelUser): Result<Unit> = withContext(Dispatchers.IO) {
    val cleanCode = user.matriculaOrSiape.trim()
    val cleanName = user.name.trim()
    if (cleanCode.isEmpty() || cleanName.isEmpty()) {
      return@withContext Result.failure(IllegalArgumentException("Preencha o nome e a matrícula ou SIAPE."))
    }

    val existing = dao.getUserByMatriculaOrSiape(cleanCode)
    if (existing != null && existing.id != user.id) {
      return@withContext Result.failure(
        IllegalArgumentException("Já existe uma pessoa cadastrada com a matrícula/SIAPE $cleanCode.")
      )
    }

    val normalized = user.copy(
      matriculaOrSiape = cleanCode,
      name = cleanName,
      courseOrDept = user.courseOrDept.trim().ifEmpty { "Centro de Engenharias" },
      email = user.email.trim().ifEmpty { "${cleanCode.filterNot { it.isWhitespace() }.lowercase()}@ufpel.edu.br" }
    )
    if (normalized.id == 0L) {
      dao.insertUser(normalized)
    } else {
      dao.updateUser(normalized)
    }
    Result.success(Unit)
  }

  suspend fun deleteUser(user: UfpelUser) = withContext(Dispatchers.IO) {
    dao.deleteUser(user)
  }

  suspend fun deleteUserById(id: Long) = withContext(Dispatchers.IO) {
    dao.deleteUserById(id)
  }

  suspend fun insertClassroom(classroom: Classroom) = withContext(Dispatchers.IO) {
    dao.insertClassroom(classroom)
  }

  suspend fun updateClassroomConfig(
    roomId: Long,
    code: String,
    name: String,
    floor: String,
    capacity: Int
  ) = withContext(Dispatchers.IO) {
    val room = dao.getClassroomById(roomId) ?: return@withContext
    val safeCapacity = capacity.coerceAtLeast(1)
    val updated = room.copy(
      code = code.trim(),
      name = name.trim(),
      floor = floor.trim(),
      capacity = safeCapacity,
      currentOccupancy = room.currentOccupancy.coerceIn(0, safeCapacity)
    )
    dao.updateClassroom(updated)
  }

  suspend fun saveClassroomConfigChecked(classroom: Classroom): Result<Unit> = withContext(Dispatchers.IO) {
    val cleanCode = classroom.code.trim()
    val cleanName = classroom.name.trim()
    if (cleanCode.isEmpty() || cleanName.isEmpty()) {
      return@withContext Result.failure(IllegalArgumentException("Informe o código e o nome da sala."))
    }

    val existing = dao.getClassroomByCode(cleanCode)
    if (existing != null && existing.id != classroom.id) {
      return@withContext Result.failure(
        IllegalArgumentException("Já existe uma sala cadastrada com o código \"$cleanCode\".")
      )
    }

    val safeCapacity = classroom.capacity.coerceAtLeast(1)
    if (classroom.id == 0L) {
      dao.insertClassroom(
        classroom.copy(
          code = cleanCode,
          name = cleanName,
          floor = classroom.floor.trim().ifEmpty { "Prédio Cotada" },
          capacity = safeCapacity
        )
      )
    } else {
      val current = dao.getClassroomById(classroom.id) ?: return@withContext Result.failure(
        IllegalStateException("Sala não encontrada.")
      )
      dao.updateClassroom(
        current.copy(
          code = cleanCode,
          name = cleanName,
          floor = classroom.floor.trim().ifEmpty { "Prédio Cotada" },
          capacity = safeCapacity,
          currentOccupancy = current.currentOccupancy.coerceIn(0, safeCapacity)
        )
      )
    }
    Result.success(Unit)
  }

  suspend fun deleteClassroomById(id: Long) = withContext(Dispatchers.IO) {
    dao.deleteClassroomById(id)
  }

  suspend fun occupyRoom(
    roomId: Long,
    occupancy: Int,
    leader: String,
    subject: String,
    startTime: String,
    endTime: String
  ) = withContext(Dispatchers.IO) {
    val room = dao.getClassroomById(roomId) ?: return@withContext
    val clampedOccupancy = occupancy.coerceIn(0, room.capacity)
    val updated = room.copy(
      isOccupied = true,
      currentOccupancy = clampedOccupancy,
      currentLeader = leader.trim(),
      subject = subject.trim(),
      startTime = startTime.trim(),
      endTime = endTime.trim()
    )
    dao.updateClassroom(updated)
  }

  suspend fun releaseRoom(roomId: Long) = withContext(Dispatchers.IO) {
    val room = dao.getClassroomById(roomId) ?: return@withContext
    val updated = room.copy(
      isOccupied = false,
      currentOccupancy = 0,
      currentLeader = "",
      subject = "",
      startTime = "",
      endTime = ""
    )
    dao.updateClassroom(updated)
  }

  suspend fun updateRoomOccupancy(roomId: Long, delta: Int) = withContext(Dispatchers.IO) {
    val room = dao.getClassroomById(roomId) ?: return@withContext
    val newOccupancy = (room.currentOccupancy + delta).coerceIn(0, room.capacity)
    val isStillOccupied = newOccupancy > 0 || room.currentLeader.isNotEmpty()
    val updated = room.copy(
      currentOccupancy = newOccupancy,
      isOccupied = isStillOccupied
    )
    dao.updateClassroom(updated)
  }

  suspend fun submitTicket(
    senderName: String,
    senderMatricula: String,
    senderEmail: String,
    subject: String,
    urgency: String,
    message: String
  ): TicketMessage = withContext(Dispatchers.IO) {
    val randomId = Random.nextInt(100, 999)
    val protocol = "DIR-2026-$randomId-${System.currentTimeMillis() % 100}"

    val autoResponse = when (urgency) {
      "Alta" -> "Recebido com prioridade alta. O chamado foi encaminhado para a Diretoria do CEng e para a equipe técnica de plantão."
      "Média" -> "Chamado protocolado no sistema CEng Cotada. A Direção responderá dentro de 24 a 48 horas úteis."
      else -> "Mensagem recebida e registrada na pauta administrativa da Direção do Centro de Engenharias."
    }

    val ticket = TicketMessage(
      protocol = protocol,
      senderName = senderName.trim(),
      senderMatricula = senderMatricula.trim(),
      senderEmail = senderEmail.trim(),
      subject = subject.trim(),
      urgency = urgency,
      message = message.trim(),
      status = if (urgency == "Alta") "Em Análise" else "Enviado",
      adminResponse = autoResponse,
      timestamp = System.currentTimeMillis()
    )
    dao.insertTicket(ticket)
    ticket
  }
}
