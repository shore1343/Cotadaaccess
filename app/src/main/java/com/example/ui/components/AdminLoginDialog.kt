package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.theme.LocalCotadaColors

@Composable
fun AdminLoginDialog(
  isAdminConfigured: Boolean,
  errorMessage: String?,
  noticeText: String?,
  onDismiss: () -> Unit,
  onSetupAdmin: (username: String, password: String, confirmPassword: String) -> Unit,
  onLogin: (username: String, password: String) -> Unit
) {
  val cotadaColors = LocalCotadaColors.current
  var username by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("admin_login_dialog"),
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
      border = BorderStroke(1.dp, cotadaColors.border)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(22.dp)
      ) {
        // Header Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.dp, cotadaColors.accentBlue, CircleShape)
                .padding(2.dp),
              contentAlignment = Alignment.Center
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_ufpel_logo),
                contentDescription = "Logo UFPel",
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape),
                contentScale = ContentScale.Fit
              )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
              Text(
                text = if (isAdminConfigured) "Acesso do Administrador" else "Configurar Administrador",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Black,
                  color = cotadaColors.headingPrimary
                )
              )
              Text(
                text = "Direção e Coordenação CEng",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = cotadaColors.accentBlue,
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp
                )
              )
            }
          }

          IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Notice or First-Run Setup Explanation
        val effectiveNotice = noticeText ?: if (!isAdminConfigured) {
          "Primeiro acesso: defina um usuário e senha de Administrador para proteger exclusões e configurações de salas."
        } else null

        if (effectiveNotice != null) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(cotadaColors.softSurface)
              .border(1.dp, cotadaColors.accentBlue.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
              .padding(10.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = null,
                tint = cotadaColors.headingPrimary,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = effectiveNotice,
                style = MaterialTheme.typography.bodySmall.copy(
                  color = cotadaColors.headingPrimary,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium
                )
              )
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
        }

        // Username
        OutlinedTextField(
          value = username,
          onValueChange = { username = it },
          label = { Text("Usuário de Administrador") },
          placeholder = { Text("Mínimo 3 caracteres") },
          leadingIcon = {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = cotadaColors.headingPrimary)
          },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_username_input"),
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cotadaColors.accentBlue,
            unfocusedBorderColor = cotadaColors.border,
            focusedContainerColor = cotadaColors.softSurface,
            unfocusedContainerColor = cotadaColors.cardSurface
          )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Password
        OutlinedTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text(if (isAdminConfigured) "Senha" else "Criar Senha (mín. 4 caracteres)") },
          placeholder = { Text("Digite sua senha") },
          leadingIcon = {
            Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = cotadaColors.headingPrimary)
          },
          trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
              Icon(
                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                contentDescription = "Mostrar senha",
                tint = cotadaColors.headingPrimary
              )
            }
          },
          visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            imeAction = if (isAdminConfigured) ImeAction.Done else ImeAction.Next
          ),
          keyboardActions = KeyboardActions(
            onDone = {
              if (isAdminConfigured) onLogin(username, password)
            }
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_password_input"),
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cotadaColors.accentBlue,
            unfocusedBorderColor = cotadaColors.border,
            focusedContainerColor = cotadaColors.softSurface,
            unfocusedContainerColor = cotadaColors.cardSurface
          )
        )

        if (!isAdminConfigured) {
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirmar Senha") },
            placeholder = { Text("Repita a senha") },
            leadingIcon = {
              Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = cotadaColors.headingPrimary)
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
              onDone = { onSetupAdmin(username, password, confirmPassword) }
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_confirm_password_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = cotadaColors.accentBlue,
              unfocusedBorderColor = cotadaColors.border,
              focusedContainerColor = cotadaColors.softSurface,
              unfocusedContainerColor = cotadaColors.cardSurface
            )
          )
        }

        // Error message
        if (errorMessage != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodySmall.copy(
              color = cotadaColors.deniedFg,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp
            )
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(onClick = onDismiss) {
            Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          Spacer(modifier = Modifier.width(8.dp))

          Button(
            onClick = {
              if (isAdminConfigured) {
                onLogin(username, password)
              } else {
                onSetupAdmin(username, password, confirmPassword)
              }
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("admin_submit_button")
          ) {
            Text(
              text = if (isAdminConfigured) "Entrar como Admin" else "Criar e Entrar",
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}

@Composable
fun ChangeAdminPasswordDialog(
  errorMessage: String?,
  onDismiss: () -> Unit,
  onChangePassword: (current: String, newPass: String, confirm: String) -> Unit
) {
  val cotadaColors = LocalCotadaColors.current
  var currentPass by remember { mutableStateOf("") }
  var newPass by remember { mutableStateOf("") }
  var confirmPass by remember { mutableStateOf("") }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("change_password_dialog"),
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
      border = BorderStroke(1.dp, cotadaColors.border)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(22.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Key,
              contentDescription = null,
              tint = cotadaColors.headingPrimary,
              modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Alterar Senha Admin",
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

        OutlinedTextField(
          value = currentPass,
          onValueChange = { currentPass = it },
          label = { Text("Senha Atual") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = newPass,
          onValueChange = { newPass = it },
          label = { Text("Nova Senha (mín. 4 caracteres)") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = confirmPass,
          onValueChange = { confirmPass = it },
          label = { Text("Confirmar Nova Senha") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp)
        )

        if (errorMessage != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodySmall.copy(
              color = cotadaColors.deniedFg,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp
            )
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(onClick = onDismiss) {
            Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = { onChangePassword(currentPass, newPass, confirmPass) },
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Atualizar Senha", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
