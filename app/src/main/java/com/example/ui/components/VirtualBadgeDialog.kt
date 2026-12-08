package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.toColorInt
import com.example.R
import com.example.data.model.UfpelUser
import com.example.ui.theme.AccessAllowedGreen
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LightBlueContainer
import com.example.ui.theme.LocalCotadaColors
import com.example.ui.theme.SoftIceBlue
import com.example.ui.theme.UfpelDarkBlue
import com.example.ui.theme.UfpelLightBlue

@Composable
fun VirtualBadgeDialog(
  user: UfpelUser,
  onDismiss: () -> Unit,
  onValidateImmediately: (String) -> Unit
) {
  val cotadaColors = LocalCotadaColors.current

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("virtual_badge_dialog"),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Top Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.School,
              contentDescription = null,
              tint = cotadaColors.headingPrimary,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Credencial Acadêmica UFPel",
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = cotadaColors.headingPrimary
              )
            )
          }

          IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Official University Identity Card (Always rendered as crisp white physical card)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(2.dp, UfpelLightBlue.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
        ) {
          Column {
            // Card Banner Top Header in UFPel Dark Blue
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(UfpelDarkBlue)
                .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(2.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Image(
                    painter = painterResource(id = R.drawable.img_ufpel_logo),
                    contentDescription = "UFPel",
                    modifier = Modifier.size(36.dp),
                    contentScale = ContentScale.Fit
                  )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                  Text(
                    text = "UNIVERSIDADE FEDERAL DE PELOTAS",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = FontWeight.Black,
                      letterSpacing = 0.5.sp,
                      fontSize = 10.sp
                    ),
                    color = Color.White
                  )
                  Text(
                    text = "CENTRO DE ENGENHARIAS • PRÉDIO COTADA",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = FontWeight.Bold,
                      fontSize = 9.sp
                    ),
                    color = Color(0xFFBAE6FD)
                  )
                }
              }
            }

            // Card Body
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              val avatarColor = try {
                Color(user.avatarColorHex.toColorInt())
              } catch (_: Exception) {
                UfpelLightBlue
              }

              Box(
                modifier = Modifier
                  .size(68.dp)
                  .clip(CircleShape)
                  .background(avatarColor)
                  .border(2.dp, UfpelDarkBlue, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                val initials = user.name
                  .split(" ")
                  .filter { it.isNotBlank() }
                  .take(2)
                  .mapNotNull { it.firstOrNull()?.uppercase() }
                  .joinToString("")
                Text(
                  text = initials.ifEmpty { "U" },
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                  )
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              Text(
                text = user.name,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = UfpelDarkBlue
                ),
                textAlign = TextAlign.Center
              )

              Box(
                modifier = Modifier
                  .padding(vertical = 4.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(LightBlueContainer)
                  .padding(horizontal = 10.dp, vertical = 3.dp)
              ) {
                Text(
                  text = "${user.bond.uppercase()} • ${user.status.uppercase()}",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (user.status == "Ativo") AccessAllowedGreen else Color(0xFFD97706),
                    fontSize = 11.sp
                  )
                )
              }

              Text(
                text = user.courseOrDept,
                style = MaterialTheme.typography.bodySmall.copy(
                  color = Color(0xFF475569),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center
              )

              Spacer(modifier = Modifier.height(10.dp))

              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(SoftIceBlue)
                  .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                  .padding(10.dp),
                contentAlignment = Alignment.Center
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = if (user.bond == "Docente") "Nº DO SIAPE" else "Nº DE MATRÍCULA COBALTO",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF475569)
                    )
                  )
                  Text(
                    text = user.matriculaOrSiape,
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontWeight = FontWeight.Black,
                      letterSpacing = 1.5.sp,
                      color = UfpelDarkBlue
                    )
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = AccessAllowedGreen,
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = if (user.status == "Ativo") "Vínculo Regular UFPel" else "Vínculo ${user.status}",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontSize = 10.sp,
                      color = if (user.status == "Ativo") AccessAllowedGreen else Color(0xFFD97706),
                      fontWeight = FontWeight.SemiBold
                    )
                  )
                }

                Text(
                  text = "Cotada CEng",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    color = Color(0xFF475569)
                  )
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = {
            onValidateImmediately(user.matriculaOrSiape)
            onDismiss()
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("validate_badge_button"),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
          ),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(
            imageVector = Icons.Default.LockOpen,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "Validar Acesso na Catraca Cotada", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
