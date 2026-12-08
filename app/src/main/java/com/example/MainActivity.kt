package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AdminLoginDialog
import com.example.ui.components.ChangeAdminPasswordDialog
import com.example.ui.components.ClassroomConfigDialog
import com.example.ui.components.CotadaBottomNav
import com.example.ui.components.CotadaTopBar
import com.example.ui.components.VirtualBadgeDialog
import com.example.ui.screens.DatabaseScreen
import com.example.ui.screens.DirectionScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.screens.ValidationScreen
import com.example.ui.theme.CotadaAccessTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.CotadaViewModel

class MainActivity : ComponentActivity() {

  private val viewModel: CotadaViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CotadaApp(viewModel = viewModel)
    }
  }
}

@Composable
fun CotadaApp(viewModel: CotadaViewModel) {
  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsStateWithLifecycle()
  val isAdminConfigured by viewModel.isAdminConfigured.collectAsStateWithLifecycle()

  // Handle Android physical/gesture back button to return to first tab if not already there
  BackHandler(enabled = activeTab != AppTab.VALIDATION) {
    viewModel.setTab(AppTab.VALIDATION)
  }

  CotadaAccessTheme(darkTheme = isDarkMode) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        CotadaTopBar(
          isDarkMode = isDarkMode,
          isAdminLoggedIn = isAdminLoggedIn,
          onAdminLoginClick = { viewModel.openAdminLoginDialog() },
          onAdminLogoutClick = { viewModel.logoutAdmin() },
          onChangeAdminPasswordClick = { viewModel.openChangePasswordDialog() },
          onToggleTheme = { viewModel.toggleTheme() }
        )
      },
      bottomBar = {
        CotadaBottomNav(
          currentTab = activeTab,
          onTabSelected = { viewModel.setTab(it) }
        )
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        when (activeTab) {
          AppTab.VALIDATION -> {
            val inputCode by viewModel.inputCode.collectAsStateWithLifecycle()
            val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
            val lastResult by viewModel.lastValidationResult.collectAsStateWithLifecycle()
            val showOverlay by viewModel.showValidationOverlay.collectAsStateWithLifecycle()
            val logs by viewModel.accessLogs.collectAsStateWithLifecycle()
            val logFilter by viewModel.logFilter.collectAsStateWithLifecycle()

            ValidationScreen(
              inputCode = inputCode,
              onCodeChange = { viewModel.onCodeInputChange(it) },
              onValidate = { viewModel.validateCode(it) },
              isScanning = isScanning,
              lastValidationResult = lastResult,
              showValidationOverlay = showOverlay,
              onDismissValidationOverlay = { viewModel.dismissValidationOverlay() },
              accessLogs = logs,
              logFilter = logFilter,
              onSetLogFilter = { viewModel.setLogFilter(it) },
              onClearLogs = { viewModel.clearLogs() }
            )
          }

          AppTab.ROOMS -> {
            val allClassrooms by viewModel.allClassrooms.collectAsStateWithLifecycle()
            val classrooms by viewModel.classrooms.collectAsStateWithLifecycle()
            val roomFilter by viewModel.roomFilter.collectAsStateWithLifecycle()
            val roomToOccupy by viewModel.roomToOccupy.collectAsStateWithLifecycle()

            RoomsScreen(
              classrooms = classrooms,
              totalFreeRooms = allClassrooms.count { !it.isOccupied },
              totalOccupiedRooms = allClassrooms.count { it.isOccupied },
              totalRooms = allClassrooms.size,
              roomFilter = roomFilter,
              onSetRoomFilter = { viewModel.setRoomFilter(it) },
              roomToOccupy = roomToOccupy,
              onOpenOccupyDialog = { viewModel.openOccupyDialog(it) },
              onCloseOccupyDialog = { viewModel.closeOccupyDialog() },
              onSaveOccupancy = { roomId, occupancy, leader, subject, start, end ->
                viewModel.saveRoomOccupancy(roomId, occupancy, leader, subject, start, end)
              },
              onReleaseRoom = { viewModel.releaseRoom(it) },
              onAdjustOccupancy = { roomId, delta ->
                viewModel.adjustRoomOccupancy(roomId, delta)
              },
              isAdminLoggedIn = isAdminLoggedIn,
              onOpenAddClassroom = { viewModel.openAddClassroomDialog() },
              onOpenEditClassroomConfig = { viewModel.openEditClassroomConfigDialog(it) }
            )
          }

          AppTab.DATABASE -> {
            val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
            val users by viewModel.users.collectAsStateWithLifecycle()
            val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
            val bondFilter by viewModel.bondFilter.collectAsStateWithLifecycle()
            val userDialogState by viewModel.userDialogState.collectAsStateWithLifecycle()
            val userFormError by viewModel.userFormError.collectAsStateWithLifecycle()

            DatabaseScreen(
              users = users,
              totalUsersCount = allUsers.size,
              searchQuery = searchQuery,
              onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
              bondFilter = bondFilter,
              onSetBondFilter = { viewModel.setBondFilter(it) },
              userDialogState = userDialogState,
              userFormError = userFormError,
              onOpenAddUser = { viewModel.openAddUserDialog() },
              onOpenEditUser = { viewModel.openEditUserDialog(it) },
              onCloseUserDialog = { viewModel.closeUserDialog() },
              onSaveUser = { viewModel.saveUser(it) },
              onDeleteUser = { viewModel.deleteUser(it) },
              onOpenBadge = { viewModel.openBadgeDialog(it) },
              onReseedDatabase = { viewModel.reseedCobaltoBase() },
              isAdminLoggedIn = isAdminLoggedIn,
              onRequireAdminLogin = { notice -> viewModel.openAdminLoginDialog(notice) }
            )
          }

          AppTab.DIRECTION -> {
            val tickets by viewModel.tickets.collectAsStateWithLifecycle()
            val selectedTicket by viewModel.selectedTicket.collectAsStateWithLifecycle()
            val successMessage by viewModel.ticketSuccessMessage.collectAsStateWithLifecycle()

            DirectionScreen(
              tickets = tickets,
              onSendTicket = { subject, urgency, name, matricula, email, message ->
                viewModel.sendTicket(subject, urgency, name, matricula, email, message)
              },
              selectedTicket = selectedTicket,
              onOpenTicketDetails = { viewModel.openTicketDetails(it) },
              onCloseTicketDetails = { viewModel.closeTicketDetails() },
              successMessage = successMessage,
              onDismissSuccessMessage = { viewModel.dismissSuccessMessage() }
            )
          }
        }
      }
    }

    // Virtual Badge dialog preview
    val userForBadge by viewModel.userForBadge.collectAsStateWithLifecycle()
    userForBadge?.let { user ->
      VirtualBadgeDialog(
        user = user,
        onDismiss = { viewModel.closeBadgeDialog() },
        onValidateImmediately = { code ->
          viewModel.setTab(AppTab.VALIDATION)
          viewModel.validateCode(code)
        }
      )
    }

    // Administrator Setup / Login Dialog
    val showAdminLoginDialog by viewModel.showAdminLoginDialog.collectAsStateWithLifecycle()
    val adminLoginError by viewModel.adminLoginError.collectAsStateWithLifecycle()
    val adminNotice by viewModel.adminNotice.collectAsStateWithLifecycle()
    if (showAdminLoginDialog) {
      AdminLoginDialog(
        isAdminConfigured = isAdminConfigured,
        errorMessage = adminLoginError,
        noticeText = adminNotice,
        onDismiss = { viewModel.closeAdminLoginDialog() },
        onSetupAdmin = { u, p, confirm -> viewModel.setupAdminAccount(u, p, confirm) },
        onLogin = { u, p -> viewModel.loginAsAdmin(u, p) }
      )
    }

    // Change Admin Password Dialog
    val showChangePasswordDialog by viewModel.showChangePasswordDialog.collectAsStateWithLifecycle()
    val changePasswordMessage by viewModel.changePasswordMessage.collectAsStateWithLifecycle()
    if (showChangePasswordDialog) {
      ChangeAdminPasswordDialog(
        errorMessage = changePasswordMessage,
        onDismiss = { viewModel.closeChangePasswordDialog() },
        onChangePassword = { curr, newPass, confirm ->
          viewModel.changeAdminPassword(curr, newPass, confirm)
        }
      )
    }

    // Classroom Configuration Dialog (Admin Only)
    val classroomConfigState by viewModel.classroomConfigState.collectAsStateWithLifecycle()
    val classroomFormError by viewModel.classroomFormError.collectAsStateWithLifecycle()
    classroomConfigState?.let { configState ->
      ClassroomConfigDialog(
        configState = configState,
        errorMessage = classroomFormError,
        onDismiss = { viewModel.closeClassroomConfigDialog() },
        onSave = { classroom -> viewModel.saveClassroomConfig(classroom) },
        onDelete = { classroom -> viewModel.deleteClassroom(classroom) }
      )
    }
  }
}
