package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.toColorInt
import com.example.data.model.UfpelUser
import com.example.ui.theme.LocalCotadaColors
import com.example.ui.theme.UfpelLightBlue
import com.example.ui.viewmodel.UserDialogState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DatabaseScreen(
  users: List<UfpelUser>,
  totalUsersCount: Int,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  bondFilter: String,
  onSetBondFilter: (String) -> Unit,
  userDialogState: UserDialogState?,
  userFormError: String?,
  onOpenAddUser: () -> Unit,
  onOpenEditUser: (UfpelUser) -> Unit,
  onCloseUserDialog: () -> Unit,
  onSaveUser: (UfpelUser) -> Unit,
  onDeleteUser: (UfpelUser) -> Unit,
  onOpenBadge: (UfpelUser) -> Unit,
  onReseedDatabase: () -> Unit,
  isAdminLoggedIn: Boolean,
  onRequireAdminLogin: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current
  var userToDelete by remember { mutableStateOf<UfpelUser?>(null) }
  var showConfirmReseed by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .testTag("database_screen")
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // 1. Header with Import Simulation
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = cotadaColors.cardSurface),
          border = BorderStroke(1.dp, cotadaColors.border),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Base Cadastral CEng / Cobalto",
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.Black,
                  color = cotadaColors.headingPrimary
                )
              )
              val countText = if (users.size == totalUsersCount) {
                "$totalUsersCount pessoas cadastradas na base UFPel"
              } else {
                "Exibindo ${users.size} de $totalUsersCount pessoas na base UFPel"
              }
              Text(
                text = countText,
                style = MaterialTheme.typography.bodySmall.copy(
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              )
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedButton(
              onClick = {
                if (isAdminLoggedIn) {
                  showConfirmReseed = true
                } else {
                  onRequireAdminLogin("Apenas Administradores do CEng podem restaurar a base acadêmica padrão.")
                }
              },
              modifier = Modifier.testTag("reseed_database_button"),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              border = BorderStroke(1.dp, cotadaColors.accentBlue)
            ) {
              Icon(
                imageVector = Icons.Default.CloudDownload,
                contentDescription = null,
                tint = cotadaColors.headingPrimary,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Restaurar Base", fontSize = 11.sp, color = cotadaColors.headingPrimary, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      // 2. Search bar
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = onSearchQueryChange,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("database_search_input"),
          placeholder = { Text("Buscar por nome, matrícula, SIAPE ou curso...") },
          leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar", tint = cotadaColors.headingPrimary)
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cotadaColors.accentBlue,
            unfocusedBorderColor = cotadaColors.border,
            focusedContainerColor = cotadaColors.softSurface,
            unfocusedContainerColor = cotadaColors.cardSurface
          )
        )
      }

      // 3. Filter chips using FlowRow to avoid horizontal clipping on narrow screens
      item {
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          listOf("Todos", "Discentes", "Docentes", "Técnico-Administrativo").forEach { bond ->
            val selected = bondFilter == bond
            FilterChip(
              selected = selected,
              onClick = { onSetBondFilter(bond) },
              label = { Text(bond, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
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

      // 4. Users list
      if (users.isEmpty()) {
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
                text = "Nenhuma pessoa encontrada.",
                style = MaterialTheme.typography.bodyMedium.copy(
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              )
            }
          }
        }
      } else {
        items(users, key = { it.id }) { user ->
          UserCard(
            user = user,
            onOpenBadge = { onOpenBadge(user) },
            onEdit = { onOpenEditUser(user) },
            onDelete = {
              if (isAdminLoggedIn) {
                userToDelete = user
              } else {
                onRequireAdminLogin("Apenas Administradores do CEng podem excluir alunos ou professores da base de dados.")
              }
            }
          )
        }
      }
    }

    FloatingActionButton(
      onClick = onOpenAddUser,
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(16.dp)
        .testTag("add_user_fab")
    ) {
      Icon(imageVector = Icons.Default.Add, contentDescription = "Adicionar Pessoa")
    }
  }

  // Delete Confirmation Dialog
  userToDelete?.let { user ->
    AlertDialog(
      onDismissRequest = { userToDelete = null },
      title = { Text("Excluir Vínculo?") },
      text = {
        Text("Deseja realmente remover ${user.name} (${user.matriculaOrSiape}) da base cadastral?")
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteUser(user)
            userToDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = cotadaColors.deniedFg)
        ) {
          Text("Excluir")
        }
      },
      dismissButton = {
        TextButton(onClick = { userToDelete = null }) {
          Text("Cancelar")
        }
      }
    )
  }

  // Reseed Confirmation Dialog
  if (showConfirmReseed) {
    AlertDialog(
      onDismissRequest = { showConfirmReseed = false },
      title = { Text("Restaurar Base Padrão?") },
      text = {
        Text("Esta ação substituirá a lista atual de pessoas pelos registros padrão do sistema Cobalto/UFPel. Deseja continuar?")
      },
      confirmButton = {
        Button(
          onClick = {
            onReseedDatabase()
            showConfirmReseed = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Text("Restaurar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showConfirmReseed = false }) {
          Text("Cancelar")
        }
      }
    )
  }

  // Add/Edit User Dialog
  userDialogState?.let { state ->
    UserFormDialog(
      dialogState = state,
      errorMessage = userFormError,
      onDismiss = onCloseUserDialog,
      onSave = onSaveUser
    )
  }
}

@Composable
fun UserCard(
  user: UfpelUser,
  onOpenBadge: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current
  val avatarColor = try {
    Color(user.avatarColorHex.toColorInt())
  } catch (_: Exception) {
    UfpelLightBlue
  }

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
      // Avatar Initials
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(CircleShape)
          .background(avatarColor),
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
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = user.name,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.Bold,
            color = cotadaColors.headingPrimary
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(cotadaColors.softSurface)
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = if (user.bond == "Docente") "SIAPE: ${user.matriculaOrSiape}" else "MATR.: ${user.matriculaOrSiape}",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = cotadaColors.headingPrimary
              )
            )
          }

          Spacer(modifier = Modifier.width(6.dp))

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(
                if (user.status == "Ativo") cotadaColors.allowedBg
                else cotadaColors.warningBg
              )
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = user.status,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = if (user.status == "Ativo") cotadaColors.allowedFg else cotadaColors.warningFg
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = "${user.bond} • ${user.courseOrDept}",
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      // Actions: Credential Badge, Edit, Delete
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onOpenBadge, modifier = Modifier.size(36.dp)) {
          Icon(
            imageVector = Icons.Default.Badge,
            contentDescription = "Ver Credencial Acadêmica",
            tint = cotadaColors.accentBlue,
            modifier = Modifier.size(20.dp)
          )
        }

        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
          Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Editar Pessoa",
            tint = cotadaColors.headingPrimary,
            modifier = Modifier.size(18.dp)
          )
        }

        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
          Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Excluir Pessoa",
            tint = cotadaColors.deniedFg,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserFormDialog(
  dialogState: UserDialogState,
  errorMessage: String? = null,
  onDismiss: () -> Unit,
  onSave: (UfpelUser) -> Unit
) {
  val cotadaColors = LocalCotadaColors.current
  val initial = dialogState.user
  var name by remember(initial) { mutableStateOf(initial.name) }
  var matricula by remember(initial) { mutableStateOf(initial.matriculaOrSiape) }
  var bond by remember(initial) { mutableStateOf(initial.bond) }
  var course by remember(initial) { mutableStateOf(initial.courseOrDept) }
  var email by remember(initial) { mutableStateOf(initial.email) }
  var status by remember(initial) { mutableStateOf(initial.status) }

  var bondExpanded by remember { mutableStateOf(false) }
  var statusExpanded by remember { mutableStateOf(false) }

  val bondOptions = listOf("Discente", "Docente", "Técnico-Administrativo")
  val statusOptions = listOf("Ativo", "Trancado", "Inativo")

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("user_form_dialog"),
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
        Text(
          text = if (dialogState.isEditing) "Editar Pessoa (UFPel)" else "Adicionar Nova Pessoa",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Black,
            color = cotadaColors.headingPrimary
          )
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Nome Completo") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = matricula,
          onValueChange = { matricula = it },
          label = { Text("Matrícula (Discente) ou SIAPE (Docente)") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExposedDropdownMenuBox(
          expanded = bondExpanded,
          onExpandedChange = { bondExpanded = it }
        ) {
          OutlinedTextField(
            value = bond,
            onValueChange = {},
            readOnly = true,
            label = { Text("Vínculo Institucional") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bondExpanded) },
            modifier = Modifier
              .fillMaxWidth()
              .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            shape = RoundedCornerShape(10.dp)
          )
          ExposedDropdownMenu(
            expanded = bondExpanded,
            onDismissRequest = { bondExpanded = false }
          ) {
            bondOptions.forEach { opt ->
              DropdownMenuItem(
                text = { Text(opt) },
                onClick = {
                  bond = opt
                  bondExpanded = false
                }
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = course,
          onValueChange = { course = it },
          label = { Text("Curso / Departamento CEng") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("E-mail Institucional (@ufpel.edu.br)") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExposedDropdownMenuBox(
          expanded = statusExpanded,
          onExpandedChange = { statusExpanded = it }
        ) {
          OutlinedTextField(
            value = status,
            onValueChange = {},
            readOnly = true,
            label = { Text("Status Acadêmico") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
            modifier = Modifier
              .fillMaxWidth()
              .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            shape = RoundedCornerShape(10.dp)
          )
          ExposedDropdownMenu(
            expanded = statusExpanded,
            onDismissRequest = { statusExpanded = false }
          ) {
            statusOptions.forEach { opt ->
              DropdownMenuItem(
                text = { Text(opt) },
                onClick = {
                  status = opt
                  statusExpanded = false
                }
              )
            }
          }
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
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(onClick = onDismiss) {
            Text("Cancelar")
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              if (name.isNotBlank() && matricula.isNotBlank()) {
                val cleanMat = matricula.trim()
                val updatedUser = initial.copy(
                  name = name.trim(),
                  matriculaOrSiape = cleanMat,
                  bond = bond,
                  courseOrDept = course.trim().ifEmpty { "Centro de Engenharias" },
                  email = email.trim().ifEmpty { "${cleanMat.filterNot { it.isWhitespace() }.lowercase()}@ufpel.edu.br" },
                  status = status
                )
                onSave(updatedUser)
              }
            },
            enabled = name.isNotBlank() && matricula.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Salvar")
          }
        }
      }
    }
  }
}
