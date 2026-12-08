package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AccessLog
import com.example.ui.theme.LocalCotadaColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ValidationScreen(
  inputCode: String,
  onCodeChange: (String) -> Unit,
  onValidate: (String) -> Unit,
  isScanning: Boolean,
  lastValidationResult: AccessLog?,
  showValidationOverlay: Boolean,
  onDismissValidationOverlay: () -> Unit,
  accessLogs: List<AccessLog>,
  logFilter: String,
  onSetLogFilter: (String) -> Unit,
  onClearLogs: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current
  var showConfirmClearLogs by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("validation_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // 1. Terminal Header Card with UFPel Logo
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("terminal_header_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, cotadaColors.border)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.dp, cotadaColors.accentBlue, CircleShape)
                .padding(2.dp),
              contentAlignment = Alignment.Center
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_ufpel_logo),
                contentDescription = "Logo da UFPel",
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape),
                contentScale = ContentScale.Fit
              )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Terminal de Controle de Acesso",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Black,
                  color = cotadaColors.headingPrimary
                )
              )
              Text(
                text = "Centro de Engenharias • Prédio Cotada",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = cotadaColors.accentBlue,
                  fontWeight = FontWeight.Bold
                )
              )
              Text(
                text = "Validação autônoma de discentes e docentes da UFPel",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
          HorizontalDivider(color = cotadaColors.border)
          Spacer(modifier = Modifier.height(16.dp))

          // Identification Input Field
          Text(
            text = "Identificação do Usuário:",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = cotadaColors.headingPrimary
            )
          )
          Text(
            text = "Insira a Matrícula acadêmica (Discente) ou o número de SIAPE (Docente):",
            style = MaterialTheme.typography.bodySmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontSize = 12.sp
            )
          )

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = inputCode,
              onValueChange = { onCodeChange(it.filter { ch -> ch.isDigit() }) },
              modifier = Modifier
                .weight(1f)
                .testTag("manual_matricula_input"),
              placeholder = { Text("Ex: 20210045 ou 1894521") },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Badge,
                  contentDescription = null,
                  tint = cotadaColors.headingPrimary
                )
              },
              trailingIcon = {
                if (inputCode.isNotEmpty()) {
                  IconButton(onClick = { onCodeChange("") }) {
                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Limpar")
                  }
                }
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
              ),
              keyboardActions = KeyboardActions(
                onDone = {
                  if (inputCode.isNotBlank() && !isScanning) {
                    onValidate(inputCode)
                  }
                }
              ),
              shape = RoundedCornerShape(12.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = cotadaColors.accentBlue,
                unfocusedBorderColor = cotadaColors.border,
                focusedContainerColor = cotadaColors.softSurface,
                unfocusedContainerColor = cotadaColors.cardSurface
              )
            )

            Spacer(modifier = Modifier.width(10.dp))

            Button(
              onClick = { onValidate(inputCode) },
              modifier = Modifier
                .height(54.dp)
                .testTag("validate_button"),
              shape = RoundedCornerShape(12.dp),
              enabled = inputCode.isNotBlank() && !isScanning,
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
              )
            ) {
              if (isScanning) {
                CircularProgressIndicator(
                  color = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(20.dp)
                )
              } else {
                Icon(
                  imageVector = Icons.Default.LockOpen,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Validar", fontWeight = FontWeight.Bold)
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Quick University ID simulation shortcuts
          Text(
            text = "Atalhos de Simulação Institucional:",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )

          Spacer(modifier = Modifier.height(6.dp))

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = { onValidate("20210045") },
              modifier = Modifier.testTag("quick_test_student"),
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              border = BorderStroke(1.dp, cotadaColors.accentBlue.copy(alpha = 0.5f))
            ) {
              Text("Aluno: 20210045 (Ativo)", fontSize = 11.sp, color = cotadaColors.headingPrimary)
            }

            OutlinedButton(
              onClick = { onValidate("1894521") },
              modifier = Modifier.testTag("quick_test_teacher"),
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              border = BorderStroke(1.dp, cotadaColors.accentBlue.copy(alpha = 0.5f))
            ) {
              Text("Docente: 1894521 (SIAPE)", fontSize = 11.sp, color = cotadaColors.headingPrimary)
            }

            OutlinedButton(
              onClick = { onValidate("20190332") },
              modifier = Modifier.testTag("quick_test_blocked"),
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              border = BorderStroke(1.dp, cotadaColors.warningFg.copy(alpha = 0.5f))
            ) {
              Text("Status: Trancado (20190332)", fontSize = 11.sp, color = cotadaColors.warningFg)
            }

            OutlinedButton(
              onClick = { onValidate("99999999") },
              modifier = Modifier.testTag("quick_test_invalid"),
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              border = BorderStroke(1.dp, cotadaColors.deniedFg.copy(alpha = 0.5f))
            ) {
              Text("Não Cadastrado (99999999)", fontSize = 11.sp, color = cotadaColors.deniedFg)
            }
          }
        }
      }
    }

    // 2. High-Contrast Autonomous Validation Result
    item {
      AnimatedVisibility(
        visible = showValidationOverlay && lastValidationResult != null,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut()
      ) {
        lastValidationResult?.let { result ->
          val isAllowed = result.granted
          val bgContainer = if (isAllowed) cotadaColors.allowedBg else cotadaColors.deniedBg
          val accentColor = if (isAllowed) cotadaColors.allowedFg else cotadaColors.deniedFg
          val secondaryText = if (isAllowed) cotadaColors.allowedTextSecondary else cotadaColors.deniedTextSecondary

          Card(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("validation_result_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = bgContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = BorderStroke(2.dp, accentColor)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(
                    imageVector = if (isAllowed) Icons.Default.CheckCircle else Icons.Default.Block,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(
                      text = if (isAllowed) "ACESSO AUTORIZADO" else "ACESSO RECUSADO",
                      style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = accentColor,
                        letterSpacing = 0.5.sp
                      )
                    )
                    Text(
                      text = if (isAllowed) "Catraca Principal Liberada • Entrada Cotada" else "Catraca Travada • Acesso Não Permitido",
                      style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = secondaryText
                      )
                    )
                  }
                }

                IconButton(onClick = onDismissValidationOverlay) {
                  Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Fechar",
                    tint = accentColor
                  )
                }
              }

              Spacer(modifier = Modifier.height(16.dp))
              HorizontalDivider(color = accentColor.copy(alpha = 0.25f))
              Spacer(modifier = Modifier.height(16.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(cotadaColors.cardSurface)
                    .border(2.dp, accentColor, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = if (isAllowed) Icons.Default.Person else Icons.Default.Warning,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(30.dp)
                  )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = result.userName,
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontWeight = FontWeight.Black,
                      color = cotadaColors.headingPrimary
                    )
                  )
                  Text(
                    text = "${result.bond} • Matrícula/SIAPE: ${result.matriculaOrSiape}",
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = MaterialTheme.colorScheme.onSurface,
                      fontWeight = FontWeight.Medium
                    )
                  )
                  Text(
                    text = result.courseOrDept,
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = if (isAllowed) cotadaColors.accentBlue else accentColor,
                      fontWeight = FontWeight.Bold
                    )
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(cotadaColors.cardSurface)
                  .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                  .padding(12.dp)
              ) {
                Text(
                  text = result.reason,
                  style = MaterialTheme.typography.bodyMedium.copy(
                    color = secondaryText,
                    fontWeight = FontWeight.SemiBold
                  ),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth()
                )
              }
            }
          }
        }
      }
    }

    // 3. Access History Header & Filters
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Histórico de Acessos Recentes",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Black,
              color = cotadaColors.headingPrimary
            )
          )
          Text(
            text = "${accessLogs.size} registros de portaria arquivados",
            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
          )
        }

        IconButton(
          onClick = { if (accessLogs.isNotEmpty()) showConfirmClearLogs = true },
          enabled = accessLogs.isNotEmpty(),
          modifier = Modifier.testTag("clear_logs_button")
        ) {
          Icon(
            imageVector = Icons.Default.DeleteSweep,
            contentDescription = "Limpar Histórico",
            tint = if (accessLogs.isNotEmpty()) cotadaColors.headingPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf("Todos", "Permitidos", "Negados").forEach { filter ->
          val selected = logFilter == filter
          FilterChip(
            selected = selected,
            onClick = { onSetLogFilter(filter) },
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

    // 4. Access Logs List
    if (accessLogs.isEmpty()) {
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
              text = "Nenhum acesso registrado no momento.",
              style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            )
          }
        }
      }
    } else {
      items(accessLogs, key = { it.id }) { log ->
        AccessLogCard(log = log)
      }
    }
  }

  if (showConfirmClearLogs) {
    AlertDialog(
      onDismissRequest = { showConfirmClearLogs = false },
      title = { Text("Limpar Histórico de Acessos?") },
      text = { Text("Todos os registros recentes da portaria serão removidos deste dispositivo.") },
      confirmButton = {
        Button(
          onClick = {
            onClearLogs()
            showConfirmClearLogs = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = cotadaColors.deniedFg)
        ) {
          Text("Limpar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showConfirmClearLogs = false }) {
          Text("Cancelar")
        }
      }
    )
  }
}

@Composable
fun AccessLogCard(log: AccessLog, modifier: Modifier = Modifier) {
  val cotadaColors = LocalCotadaColors.current
  val timeFormat = remember { SimpleDateFormat("HH:mm:ss • dd/MM", Locale.getDefault()) }
  val timeStr = timeFormat.format(Date(log.timestamp))

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    border = BorderStroke(1.dp, cotadaColors.border)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(
            if (log.granted) cotadaColors.allowedBg else cotadaColors.deniedBg
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = if (log.granted) Icons.Default.CheckCircle else Icons.Default.Block,
          contentDescription = null,
          tint = if (log.granted) cotadaColors.allowedFg else cotadaColors.deniedFg,
          modifier = Modifier.size(22.dp)
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = log.userName,
            style = MaterialTheme.typography.bodyMedium.copy(
              fontWeight = FontWeight.Bold,
              color = cotadaColors.headingPrimary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = timeStr,
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 10.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = "${log.bond} • Matrícula/SIAPE: ${log.matriculaOrSiape}",
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Text(
          text = log.reason,
          style = MaterialTheme.typography.bodySmall.copy(
            color = if (log.granted) cotadaColors.allowedFg else cotadaColors.deniedFg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}
