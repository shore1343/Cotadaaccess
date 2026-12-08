package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.TicketMessage
import com.example.ui.theme.LocalCotadaColors
import com.example.ui.theme.UfpelDarkBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DirectionScreen(
  tickets: List<TicketMessage>,
  onSendTicket: (subject: String, urgency: String, name: String, matricula: String, email: String, message: String) -> Unit,
  selectedTicket: TicketMessage?,
  onOpenTicketDetails: (TicketMessage) -> Unit,
  onCloseTicketDetails: () -> Unit,
  successMessage: String?,
  onDismissSuccessMessage: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current
  var subject by remember { mutableStateOf("") }
  var urgency by remember { mutableStateOf("Média") }
  var senderName by remember { mutableStateOf("") }
  var senderMatricula by remember { mutableStateOf("") }
  var senderEmail by remember { mutableStateOf("") }
  var messageText by remember { mutableStateOf("") }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("direction_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // 1. Direction Info Banner in UfpelDarkBlue with UFPel Logo
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = UfpelDarkBlue)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(50.dp)
              .clip(CircleShape)
              .background(Color.White)
              .padding(2.dp),
            contentAlignment = Alignment.Center
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_ufpel_logo),
              contentDescription = "UFPel",
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape),
              contentScale = ContentScale.Fit
            )
          }

          Spacer(modifier = Modifier.width(14.dp))

          Column {
            Text(
              text = "Gabinete da Direção • CEng/UFPel",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            )
            Text(
              text = "Canal oficial para solicitações prediais, chaves, laboratórios e requerimentos do Cotada.",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFFBAE6FD),
                fontSize = 11.sp
              )
            )
          }
        }
      }
    }

    // Success notification banner
    item {
      AnimatedVisibility(
        visible = successMessage != null,
        enter = fadeIn(),
        exit = fadeOut()
      ) {
        successMessage?.let { msg ->
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = cotadaColors.allowedBg),
            border = BorderStroke(1.dp, cotadaColors.allowedFg)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = cotadaColors.allowedFg
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = msg,
                  style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = cotadaColors.allowedTextSecondary
                  )
                )
              }
              IconButton(onClick = onDismissSuccessMessage, modifier = Modifier.size(28.dp)) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar", tint = cotadaColors.allowedFg)
              }
            }
          }
        }
      }
    }

    // 2. New Ticket Form Card
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("direction_form_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, cotadaColors.border)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp)
        ) {
          Text(
            text = "Novo Chamado para a Direção",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Black,
              color = cotadaColors.headingPrimary
            )
          )

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = "Sugestões de Assuntos:",
            style = MaterialTheme.typography.labelSmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = FontWeight.Bold
            )
          )

          Spacer(modifier = Modifier.height(6.dp))

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf(
              "Manutenção de Ar-Condicionado",
              "Acesso Noturno / Chaves",
              "Liberação de Sala/Laboratório",
              "Equipamentos CEng"
            ).forEach { sug ->
              SuggestionChip(
                onClick = { subject = sug },
                label = { Text(sug, fontSize = 11.sp, color = cotadaColors.headingPrimary) },
                colors = SuggestionChipDefaults.suggestionChipColors(
                  containerColor = cotadaColors.softSurface
                ),
                border = SuggestionChipDefaults.suggestionChipBorder(
                  borderColor = cotadaColors.border,
                  enabled = true
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Assunto do Chamado") },
            placeholder = { Text("Ex: Manutenção ou solicitação de espaço") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = cotadaColors.accentBlue,
              unfocusedBorderColor = cotadaColors.border,
              focusedContainerColor = cotadaColors.softSurface,
              unfocusedContainerColor = cotadaColors.cardSurface
            )
          )

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = "Nível de Urgência:",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = cotadaColors.headingPrimary
            )
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            listOf("Baixa", "Média", "Alta").forEach { level ->
              val isSelected = urgency == level
              val chipColor = when (level) {
                "Baixa" -> cotadaColors.allowedFg
                "Média" -> cotadaColors.warningFg
                else -> cotadaColors.deniedFg
              }

              FilterChip(
                selected = isSelected,
                onClick = { urgency = level },
                label = { Text(level, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = chipColor.copy(alpha = 0.16f),
                  selectedLabelColor = chipColor,
                  containerColor = cotadaColors.cardSurface
                ),
                border = FilterChipDefaults.filterChipBorder(
                  borderColor = if (isSelected) chipColor else cotadaColors.border,
                  enabled = true,
                  selected = isSelected
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = senderName,
              onValueChange = { senderName = it },
              label = { Text("Seu Nome") },
              modifier = Modifier.weight(1.2f),
              singleLine = true,
              shape = RoundedCornerShape(10.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = cotadaColors.accentBlue,
                unfocusedBorderColor = cotadaColors.border,
                focusedContainerColor = cotadaColors.softSurface,
                unfocusedContainerColor = cotadaColors.cardSurface
              )
            )

            OutlinedTextField(
              value = senderMatricula,
              onValueChange = { senderMatricula = it.filter { ch -> ch.isDigit() } },
              label = { Text("Matrícula/SIAPE") },
              modifier = Modifier.weight(1f),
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

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = senderEmail,
            onValueChange = { senderEmail = it },
            label = { Text("E-mail Institucional (@ufpel.edu.br)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = cotadaColors.accentBlue,
              unfocusedBorderColor = cotadaColors.border,
              focusedContainerColor = cotadaColors.softSurface,
              unfocusedContainerColor = cotadaColors.cardSurface
            )
          )

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = messageText,
            onValueChange = { messageText = it },
            label = { Text("Mensagem Detalhada para a Direção") },
            placeholder = { Text("Descreva com detalhes a situação, sala e necessidade...") },
            modifier = Modifier
              .fillMaxWidth()
              .height(110.dp),
            maxLines = 5,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = cotadaColors.accentBlue,
              unfocusedBorderColor = cotadaColors.border,
              focusedContainerColor = cotadaColors.softSurface,
              unfocusedContainerColor = cotadaColors.cardSurface
            )
          )

          Spacer(modifier = Modifier.height(16.dp))

          Button(
            onClick = {
              onSendTicket(
                subject,
                urgency,
                senderName,
                senderMatricula,
                senderEmail,
                messageText
              )
              subject = ""
              messageText = ""
            },
            enabled = subject.isNotBlank() && senderName.isNotBlank() && messageText.isNotBlank(),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("send_ticket_button"),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Enviar Chamado à Direção", fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // 3. Sent Tickets / History
    item {
      Text(
        text = "Chamados Protocolados na Direção (${tickets.size})",
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.Black,
          color = cotadaColors.headingPrimary
        )
      )
    }

    if (tickets.isEmpty()) {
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
              .padding(24.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "Nenhum chamado enviado ainda.",
              style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            )
          }
        }
      }
    } else {
      items(tickets, key = { it.id }) { ticket ->
        TicketCard(
          ticket = ticket,
          onClick = { onOpenTicketDetails(ticket) }
        )
      }
    }
  }

  // Ticket Details Dialog
  selectedTicket?.let { ticket ->
    TicketDetailsDialog(
      ticket = ticket,
      onDismiss = onCloseTicketDetails
    )
  }
}

@Composable
fun TicketCard(
  ticket: TicketMessage,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current
  val timeFormat = remember { SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()) }
  val timeStr = timeFormat.format(Date(ticket.timestamp))

  val urgencyColor = when (ticket.urgency) {
    "Alta" -> cotadaColors.deniedFg
    "Média" -> cotadaColors.warningFg
    else -> cotadaColors.allowedFg
  }

  val statusColor = when (ticket.status) {
    "Respondido" -> cotadaColors.allowedFg
    "Em Análise" -> cotadaColors.accentBlue
    else -> MaterialTheme.colorScheme.onSurfaceVariant
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, cotadaColors.border)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(cotadaColors.chipSelectedBg)
            .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
          Text(
            text = ticket.protocol,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = cotadaColors.chipSelectedText
            )
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(urgencyColor.copy(alpha = 0.14f))
              .padding(horizontal = 8.dp, vertical = 2.dp)
          ) {
            Text(
              text = "Urgência ${ticket.urgency}",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = urgencyColor,
                fontSize = 10.sp
              )
            )
          }

          Spacer(modifier = Modifier.width(6.dp))

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(statusColor.copy(alpha = 0.14f))
              .padding(horizontal = 8.dp, vertical = 2.dp)
          ) {
            Text(
              text = ticket.status,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = statusColor,
                fontSize = 10.sp
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = ticket.subject,
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.Bold,
          color = cotadaColors.headingPrimary
        )
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = ticket.message,
        style = MaterialTheme.typography.bodySmall.copy(
          color = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )

      if (ticket.adminResponse.isNotBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(cotadaColors.softSurface)
            .border(1.dp, cotadaColors.border, RoundedCornerShape(8.dp))
            .padding(8.dp)
        ) {
          Row(verticalAlignment = Alignment.Top) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
              tint = cotadaColors.headingPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Direção CEng: ${ticket.adminResponse}",
              style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = cotadaColors.headingPrimary
              ),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      HorizontalDivider(color = cotadaColors.border)
      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = "Por: ${ticket.senderName}",
          style = MaterialTheme.typography.labelSmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = timeStr,
          style = MaterialTheme.typography.labelSmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp
          )
        )
      }
    }
  }
}

@Composable
fun TicketDetailsDialog(
  ticket: TicketMessage,
  onDismiss: () -> Unit
) {
  val cotadaColors = LocalCotadaColors.current
  val timeFormat = remember { SimpleDateFormat("dd/MM/yyyy às HH:mm", Locale.getDefault()) }
  val timeStr = timeFormat.format(Date(ticket.timestamp))

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("ticket_details_dialog"),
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
              text = "Protocolo ${ticket.protocol}",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                color = cotadaColors.headingPrimary
              )
            )
            Text(
              text = "Enviado em $timeStr",
              style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = ticket.subject,
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
            color = cotadaColors.headingPrimary
          )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = "Remetente: ${ticket.senderName}" + if (ticket.senderMatricula.isNotBlank()) " (${ticket.senderMatricula})" else "",
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        )

        if (ticket.senderEmail.isNotBlank()) {
          Text(
            text = "E-mail: ${ticket.senderEmail}",
            style = MaterialTheme.typography.bodySmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(cotadaColors.softSurface)
            .border(1.dp, cotadaColors.border, RoundedCornerShape(10.dp))
            .padding(12.dp)
        ) {
          Text(
            text = ticket.message,
            style = MaterialTheme.typography.bodyMedium
          )
        }

        if (ticket.adminResponse.isNotBlank()) {
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "Despacho da Direção do CEng:",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = cotadaColors.headingPrimary
            )
          )
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(cotadaColors.chipSelectedBg)
              .padding(12.dp)
          ) {
            Text(
              text = ticket.adminResponse,
              style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                color = cotadaColors.chipSelectedText
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        TextButton(
          onClick = onDismiss,
          modifier = Modifier.align(Alignment.End)
        ) {
          Text("Fechar", color = cotadaColors.headingPrimary, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
