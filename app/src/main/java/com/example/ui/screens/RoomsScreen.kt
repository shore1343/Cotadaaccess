package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Classroom
import com.example.ui.theme.LocalCotadaColors
import com.example.ui.theme.UfpelDarkBlue

@Composable
fun RoomsScreen(
  classrooms: List<Classroom>,
  totalFreeRooms: Int,
  totalOccupiedRooms: Int,
  totalRooms: Int,
  roomFilter: String,
  onSetRoomFilter: (String) -> Unit,
  roomToOccupy: Classroom?,
  onOpenOccupyDialog: (Classroom) -> Unit,
  onCloseOccupyDialog: () -> Unit,
  onSaveOccupancy: (roomId: Long, occupancy: Int, leader: String, subject: String, start: String, end: String) -> Unit,
  onReleaseRoom: (Long) -> Unit,
  onAdjustOccupancy: (roomId: Long, delta: Int) -> Unit,
  isAdminLoggedIn: Boolean,
  onOpenAddClassroom: () -> Unit,
  onOpenEditClassroomConfig: (Classroom) -> Unit,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("rooms_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // 1. Stats Overview Bar (always reflects total building state, independent of active filter)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        RoomStatCard(
          title = "Salas Livres",
          value = "$totalFreeRooms",
          accentColor = cotadaColors.allowedFg,
          modifier = Modifier.weight(1f)
        )
        RoomStatCard(
          title = "Salas em Uso",
          value = "$totalOccupiedRooms",
          accentColor = cotadaColors.accentBlue,
          modifier = Modifier.weight(1f)
        )
        RoomStatCard(
          title = "Total de Salas",
          value = "$totalRooms",
          accentColor = cotadaColors.headingPrimary,
          modifier = Modifier.weight(1f)
        )
      }
    }

    // 2. Administrator Management Header Card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (isAdminLoggedIn) cotadaColors.softSurface else cotadaColors.cardSurface
        ),
        border = BorderStroke(
          1.dp,
          if (isAdminLoggedIn) cotadaColors.accentBlue else cotadaColors.border
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isAdminLoggedIn) UfpelDarkBlue else cotadaColors.softSurface),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = if (isAdminLoggedIn) Icons.Default.AdminPanelSettings else Icons.Default.Lock,
                contentDescription = null,
                tint = if (isAdminLoggedIn) Color.White else cotadaColors.headingPrimary,
                modifier = Modifier.size(20.dp)
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
              Text(
                text = if (isAdminLoggedIn) "Gerenciamento de Salas (Admin)" else "Configuração da Estrutura de Salas",
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = cotadaColors.headingPrimary
                )
              )
              Text(
                text = if (isAdminLoggedIn) "Adicione, renomeie ou exclua salas do Prédio Cotada" else "Ajuste de quantidade e nomes restrito ao Administrador",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              )
            }
          }

          Spacer(modifier = Modifier.width(8.dp))

          Button(
            onClick = onOpenAddClassroom,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("add_classroom_button")
          ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (isAdminLoggedIn) "Nova Sala" else "Configurar",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }

    // 3. Filter tabs
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf("Todas", "Livres", "Ocupadas").forEach { filter ->
          val selected = roomFilter == filter
          FilterChip(
            selected = selected,
            onClick = { onSetRoomFilter(filter) },
            label = { Text(filter, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = cotadaColors.chipSelectedBg,
              selectedLabelColor = cotadaColors.chipSelectedText,
              containerColor = cotadaColors.cardSurface
            ),
            border = FilterChipDefaults.filterChipBorder(
              borderColor = if (selected) cotadaColors.accentBlue else cotadaColors.border,
              enabled = true,
              selected = selected
            )
          )
        }
      }
    }

    // 4. Room Cards List
    if (classrooms.isEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
          border = BorderStroke(1.dp, cotadaColors.border)
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(32.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "Nenhuma sala cadastrada ou disponível neste filtro.",
              style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            )
          }
        }
      }
    } else {
      items(classrooms, key = { it.id }) { room ->
        ClassroomCard(
          classroom = room,
          isAdminLoggedIn = isAdminLoggedIn,
          onOccupy = { onOpenOccupyDialog(room) },
          onRelease = { onReleaseRoom(room.id) },
          onAdjustDelta = { delta -> onAdjustOccupancy(room.id, delta) },
          onConfigureRoom = { onOpenEditClassroomConfig(room) }
        )
      }
    }
  }

  // Occupy/Reserve Room Dialog
  roomToOccupy?.let { room ->
    OccupyRoomDialog(
      room = room,
      onDismiss = onCloseOccupyDialog,
      onConfirm = { occupancy, leader, subject, start, end ->
        onSaveOccupancy(room.id, occupancy, leader, subject, start, end)
      }
    )
  }
}

@Composable
fun RoomStatCard(
  title: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, cotadaColors.border)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Black,
          color = accentColor
        )
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun ClassroomCard(
  classroom: Classroom,
  isAdminLoggedIn: Boolean,
  onOccupy: () -> Unit,
  onRelease: () -> Unit,
  onAdjustDelta: (Int) -> Unit,
  onConfigureRoom: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current
  val occupancyRatio = if (classroom.capacity > 0) {
    classroom.currentOccupancy.toFloat() / classroom.capacity
  } else 0f

  val statusColor = when {
    !classroom.isOccupied -> cotadaColors.allowedFg
    occupancyRatio > 0.9f -> cotadaColors.deniedFg
    else -> cotadaColors.accentBlue
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, cotadaColors.border)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      // Header: Code, Name, Floor & Status Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = classroom.code,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                color = cotadaColors.headingPrimary
              )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(cotadaColors.softSurface)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = classroom.floor,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = cotadaColors.headingPrimary
                )
              )
            }
          }
          Text(
            text = classroom.name,
            style = MaterialTheme.typography.bodyMedium.copy(
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(statusColor.copy(alpha = 0.14f))
              .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = if (classroom.isOccupied) "EM USO" else "DISPONÍVEL",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = statusColor,
                fontSize = 10.sp
              )
            )
          }

          Spacer(modifier = Modifier.width(4.dp))

          IconButton(
            onClick = onConfigureRoom,
            modifier = Modifier.size(34.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Tune,
              contentDescription = "Configurar Sala",
              tint = if (isAdminLoggedIn) cotadaColors.headingPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Occupancy Progress Bar
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.EventSeat,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = cotadaColors.headingPrimary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Lotação Atual",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            )
          }

          Text(
            text = "${classroom.currentOccupancy} / ${classroom.capacity} lugares (${(occupancyRatio * 100).toInt()}%)",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = if (occupancyRatio > 0.9f) cotadaColors.deniedFg else cotadaColors.headingPrimary
            )
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
          progress = { occupancyRatio.coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
          color = statusColor,
          trackColor = cotadaColors.softSurface
        )
      }

      // If occupied: show leader, subject and schedule
      if (classroom.isOccupied) {
        Spacer(modifier = Modifier.height(12.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cotadaColors.softSurface)
            .border(1.dp, cotadaColors.border, RoundedCornerShape(12.dp))
            .padding(10.dp)
        ) {
          Column {
            if (classroom.currentLeader.isNotBlank()) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Person,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                  tint = cotadaColors.headingPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = classroom.currentLeader,
                  style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = cotadaColors.headingPrimary
                  )
                )
              }
            }

            if (classroom.subject.isNotBlank()) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.School,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                  tint = cotadaColors.accentBlue
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = classroom.subject,
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                )
              }
            }

            if (classroom.startTime.isNotBlank() && classroom.endTime.isNotBlank()) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Schedule,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                  tint = cotadaColors.accentBlue
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Horário: ${classroom.startTime} às ${classroom.endTime}",
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = cotadaColors.accentBlue,
                    fontWeight = FontWeight.Bold
                  )
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = cotadaColors.border)
      Spacer(modifier = Modifier.height(12.dp))

      // Action row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(cotadaColors.softSurface)
            .border(1.dp, cotadaColors.border, RoundedCornerShape(10.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
          IconButton(
            onClick = { onAdjustDelta(-1) },
            enabled = classroom.currentOccupancy > 0,
            modifier = Modifier.size(34.dp)
          ) {
            Icon(imageVector = Icons.Default.Remove, contentDescription = "Diminuir alunos", modifier = Modifier.size(16.dp))
          }

          Text(
            text = "${classroom.currentOccupancy}",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = cotadaColors.headingPrimary
            ),
            modifier = Modifier.padding(horizontal = 8.dp)
          )

          IconButton(
            onClick = { onAdjustDelta(1) },
            enabled = classroom.currentOccupancy < classroom.capacity,
            modifier = Modifier.size(34.dp)
          ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Aumentar alunos", modifier = Modifier.size(16.dp))
          }
        }

        if (classroom.isOccupied) {
          OutlinedButton(
            onClick = onRelease,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = cotadaColors.deniedFg),
            border = BorderStroke(1.dp, cotadaColors.deniedFg.copy(alpha = 0.5f))
          ) {
            Text("Liberar Sala", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
          }
        } else {
          Button(
            onClick = onOccupy,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            )
          ) {
            Text("Ocupar / Reservar", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
          }
        }
      }
    }
  }
}

@Composable
fun OccupyRoomDialog(
  room: Classroom,
  onDismiss: () -> Unit,
  onConfirm: (occupancy: Int, leader: String, subject: String, start: String, end: String) -> Unit
) {
  val cotadaColors = LocalCotadaColors.current
  var leader by remember(room) { mutableStateOf("") }
  var subject by remember(room) { mutableStateOf("") }
  var occupancyText by remember(room) { mutableStateOf(minOf(25, room.capacity).toString()) }
  var startTime by remember(room) { mutableStateOf("08:00") }
  var endTime by remember(room) { mutableStateOf("10:00") }

  val parsedOccupancy = occupancyText.toIntOrNull()
  val exceedsCapacity = parsedOccupancy != null && parsedOccupancy > room.capacity

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("occupy_room_dialog"),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
      border = BorderStroke(1.dp, cotadaColors.border)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Registrar Ocupação da Sala",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                color = cotadaColors.headingPrimary
              )
            )
            Text(
              text = "${room.code} • ${room.name} (Máx: ${room.capacity})",
              style = MaterialTheme.typography.bodySmall.copy(
                color = cotadaColors.accentBlue,
                fontWeight = FontWeight.Bold
              )
            )
          }

          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = leader,
          onValueChange = { leader = it },
          label = { Text("Docente ou Responsável") },
          placeholder = { Text("Ex: Prof. Dr. Silva") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = subject,
          onValueChange = { subject = it },
          label = { Text("Disciplina ou Atividade") },
          placeholder = { Text("Ex: Laboratório de Circuitos") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = occupancyText,
            onValueChange = { occupancyText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Lotação") },
            isError = exceedsCapacity,
            modifier = Modifier.weight(1f),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(10.dp)
          )

          OutlinedTextField(
            value = startTime,
            onValueChange = { startTime = it },
            label = { Text("Início") },
            modifier = Modifier.weight(0.9f),
            singleLine = true,
            shape = RoundedCornerShape(10.dp)
          )

          OutlinedTextField(
            value = endTime,
            onValueChange = { endTime = it },
            label = { Text("Fim") },
            modifier = Modifier.weight(0.9f),
            singleLine = true,
            shape = RoundedCornerShape(10.dp)
          )
        }

        if (exceedsCapacity) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "A lotação máxima desta sala é de ${room.capacity} pessoas.",
            style = MaterialTheme.typography.labelSmall.copy(color = cotadaColors.deniedFg)
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
          onClick = {
            val occ = (parsedOccupancy ?: minOf(20, room.capacity)).coerceIn(0, room.capacity)
            onConfirm(
              occ,
              leader.ifBlank { "Docente CEng" },
              subject.ifBlank { "Aula Teórica/Prática" },
              startTime.ifBlank { "08:00" },
              endTime.ifBlank { "10:00" }
            )
          },
          enabled = !exceedsCapacity,
          modifier = Modifier.fillMaxWidth(),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
          ),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Confirmar Ocupação", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
