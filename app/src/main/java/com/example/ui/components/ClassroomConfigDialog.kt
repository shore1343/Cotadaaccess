package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Classroom
import com.example.ui.theme.LocalCotadaColors
import com.example.ui.viewmodel.ClassroomConfigState

@Composable
fun ClassroomConfigDialog(
  configState: ClassroomConfigState,
  errorMessage: String? = null,
  onDismiss: () -> Unit,
  onSave: (Classroom) -> Unit,
  onDelete: ((Classroom) -> Unit)? = null
) {
  val cotadaColors = LocalCotadaColors.current
  val initial = configState.classroom
  var code by remember(initial) { mutableStateOf(initial.code) }
  var name by remember(initial) { mutableStateOf(initial.name) }
  var floor by remember(initial) { mutableStateOf(initial.floor) }
  var capacityText by remember(initial) { mutableStateOf(initial.capacity.toString()) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("classroom_config_dialog"),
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
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.MeetingRoom,
              contentDescription = null,
              tint = cotadaColors.headingPrimary,
              modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (configState.isEditing) "Configurar Sala" else "Adicionar Nova Sala",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                color = cotadaColors.headingPrimary
              )
            )
          }

          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Code (e.g. Sala 101, Lab 201)
        OutlinedTextField(
          value = code,
          onValueChange = { code = it },
          label = { Text("Código da Sala") },
          placeholder = { Text("Ex: Sala 103 ou Lab 204") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cotadaColors.accentBlue,
            unfocusedBorderColor = cotadaColors.border,
            focusedContainerColor = cotadaColors.softSurface,
            unfocusedContainerColor = cotadaColors.cardSurface
          )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Name (e.g. Lab de Redes de Computadores)
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Nome / Descrição da Sala") },
          placeholder = { Text("Ex: Lab. de Automação ou Auditório") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cotadaColors.accentBlue,
            unfocusedBorderColor = cotadaColors.border,
            focusedContainerColor = cotadaColors.softSurface,
            unfocusedContainerColor = cotadaColors.cardSurface
          )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // Floor
          OutlinedTextField(
            value = floor,
            onValueChange = { floor = it },
            label = { Text("Andar / Bloco") },
            placeholder = { Text("Ex: 1º Andar") },
            modifier = Modifier.weight(1.1f),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = cotadaColors.accentBlue,
              unfocusedBorderColor = cotadaColors.border,
              focusedContainerColor = cotadaColors.softSurface,
              unfocusedContainerColor = cotadaColors.cardSurface
            )
          )

          // Capacity
          OutlinedTextField(
            value = capacityText,
            onValueChange = { capacityText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Capacidade") },
            placeholder = { Text("Ex: 40") },
            modifier = Modifier.weight(0.9f),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = cotadaColors.accentBlue,
              unfocusedBorderColor = cotadaColors.border,
              focusedContainerColor = cotadaColors.softSurface,
              unfocusedContainerColor = cotadaColors.cardSurface
            )
          )
        }

        if (errorMessage != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodySmall.copy(
              color = cotadaColors.deniedFg,
              fontWeight = FontWeight.Bold
            )
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Delete button if editing
          if (configState.isEditing && onDelete != null) {
            OutlinedButton(
              onClick = { onDelete(initial) },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = cotadaColors.deniedFg),
              border = BorderStroke(1.dp, cotadaColors.deniedFg.copy(alpha = 0.5f)),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Excluir")
            }
          } else {
            Spacer(modifier = Modifier.width(1.dp))
          }

          Row {
            TextButton(onClick = onDismiss) {
              Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.width(6.dp))

            Button(
              onClick = {
                val cap = (capacityText.toIntOrNull() ?: 30).coerceAtLeast(1)
                if (code.isNotBlank() && name.isNotBlank()) {
                  val updated = initial.copy(
                    code = code.trim(),
                    name = name.trim(),
                    floor = floor.trim().ifEmpty { "Prédio Cotada" },
                    capacity = cap
                  )
                  onSave(updated)
                }
              },
              enabled = code.isNotBlank() && name.isNotBlank(),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
              ),
              shape = RoundedCornerShape(10.dp)
            ) {
              Text("Salvar Sala", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
