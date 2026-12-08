package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdminAuthManager
import com.example.data.local.CotadaDatabase
import com.example.data.model.AccessLog
import com.example.data.model.Classroom
import com.example.data.model.TicketMessage
import com.example.data.model.UfpelUser
import com.example.data.repository.CotadaRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val title: String) {
  VALIDATION("Portaria"),
  ROOMS("Salas Cotada"),
  DATABASE("Base UFPel"),
  DIRECTION("Fale com a Direção")
}

data class UserDialogState(
  val isEditing: Boolean = false,
  val user: UfpelUser = UfpelUser(
    matriculaOrSiape = "",
    name = "",
    bond = "Discente",
    courseOrDept = "Engenharia de Computação",
    email = "",
    status = "Ativo",
    avatarColorHex = "#0284C7"
  )
)

data class ClassroomConfigState(
  val isEditing: Boolean = false,
  val classroom: Classroom = Classroom(
    code = "Sala 103",
    name = "Nova Sala de Aula",
    floor = "Térreo",
    capacity = 40
  )
)

class CotadaViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: CotadaRepository
  private val adminAuthManager: AdminAuthManager = AdminAuthManager(application)

  init {
    val database = CotadaDatabase.getInstance(application)
    repository = CotadaRepository(database.cotadaDao())
    viewModelScope.launch {
      repository.ensureDataSeeded()
    }
  }

  // --- Global App State ---
  private val _activeTab = MutableStateFlow(AppTab.VALIDATION)
  val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

  private val _isDarkMode = MutableStateFlow(false)
  val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

  // --- Administrator Authentication & Session ---
  private val _isAdminConfigured = MutableStateFlow(adminAuthManager.isAdminConfigured())
  val isAdminConfigured: StateFlow<Boolean> = _isAdminConfigured.asStateFlow()

  private val _isAdminLoggedIn = MutableStateFlow(false)
  val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

  private val _showAdminLoginDialog = MutableStateFlow(false)
  val showAdminLoginDialog: StateFlow<Boolean> = _showAdminLoginDialog.asStateFlow()

  private val _adminLoginError = MutableStateFlow<String?>(null)
  val adminLoginError: StateFlow<String?> = _adminLoginError.asStateFlow()

  private val _adminNotice = MutableStateFlow<String?>(null)
  val adminNotice: StateFlow<String?> = _adminNotice.asStateFlow()

  private val _showChangePasswordDialog = MutableStateFlow(false)
  val showChangePasswordDialog: StateFlow<Boolean> = _showChangePasswordDialog.asStateFlow()

  private val _changePasswordMessage = MutableStateFlow<String?>(null)
  val changePasswordMessage: StateFlow<String?> = _changePasswordMessage.asStateFlow()

  fun openAdminLoginDialog(notice: String? = null) {
    _isAdminConfigured.value = adminAuthManager.isAdminConfigured()
    _adminNotice.value = notice
    _adminLoginError.value = null
    _showAdminLoginDialog.value = true
  }

  fun closeAdminLoginDialog() {
    _showAdminLoginDialog.value = false
    _adminLoginError.value = null
    _adminNotice.value = null
  }

  fun setupAdminAccount(username: String, password: String, confirmPassword: String): Boolean {
    if (password.trim() != confirmPassword.trim()) {
      _adminLoginError.value = "As senhas não conferem."
      return false
    }
    val result = adminAuthManager.setupAdmin(username, password)
    return if (result.isSuccess) {
      _isAdminConfigured.value = true
      _isAdminLoggedIn.value = true
      _showAdminLoginDialog.value = false
      _adminLoginError.value = null
      _adminNotice.value = null
      true
    } else {
      _adminLoginError.value = result.exceptionOrNull()?.message ?: "Erro ao configurar administrador."
      false
    }
  }

  fun loginAsAdmin(username: String, pass: String): Boolean {
    if (!adminAuthManager.isAdminConfigured()) {
      _adminLoginError.value = "Nenhuma conta de administrador configurada ainda."
      return false
    }
    return if (adminAuthManager.verifyAdmin(username, pass)) {
      _isAdminLoggedIn.value = true
      _showAdminLoginDialog.value = false
      _adminLoginError.value = null
      _adminNotice.value = null
      true
    } else {
      _adminLoginError.value = "Usuário ou senha de Administrador incorretos."
      false
    }
  }

  fun openChangePasswordDialog() {
    if (!_isAdminLoggedIn.value) return
    _changePasswordMessage.value = null
    _showChangePasswordDialog.value = true
  }

  fun closeChangePasswordDialog() {
    _showChangePasswordDialog.value = false
    _changePasswordMessage.value = null
  }

  fun changeAdminPassword(currentPassword: String, newPassword: String, confirmPassword: String): Boolean {
    if (newPassword.trim() != confirmPassword.trim()) {
      _changePasswordMessage.value = "As novas senhas não conferem."
      return false
    }
    val result = adminAuthManager.changePassword(currentPassword, newPassword)
    return if (result.isSuccess) {
      _showChangePasswordDialog.value = false
      _changePasswordMessage.value = null
      true
    } else {
      _changePasswordMessage.value = result.exceptionOrNull()?.message ?: "Erro ao alterar senha."
      false
    }
  }

  fun logoutAdmin() {
    _isAdminLoggedIn.value = false
  }

  fun setTab(tab: AppTab) {
    _activeTab.value = tab
  }

  fun toggleTheme() {
    _isDarkMode.value = !_isDarkMode.value
  }

  // --- Tab 1: Portaria & Validação ---
  private val _inputCode = MutableStateFlow("")
  val inputCode: StateFlow<String> = _inputCode.asStateFlow()

  private val _isScanning = MutableStateFlow(false)
  val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

  private val _lastValidationResult = MutableStateFlow<AccessLog?>(null)
  val lastValidationResult: StateFlow<AccessLog?> = _lastValidationResult.asStateFlow()

  private val _showValidationOverlay = MutableStateFlow(false)
  val showValidationOverlay: StateFlow<Boolean> = _showValidationOverlay.asStateFlow()

  private val _logFilter = MutableStateFlow("Todos") // "Todos", "Permitidos", "Negados"
  val logFilter: StateFlow<String> = _logFilter.asStateFlow()

  val accessLogs: StateFlow<List<AccessLog>> = combine(
    repository.allLogs,
    _logFilter
  ) { logs, filter ->
    when (filter) {
      "Permitidos" -> logs.filter { it.granted }
      "Negados" -> logs.filter { !it.granted }
      else -> logs
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun onCodeInputChange(value: String) {
    _inputCode.value = value
  }

  fun setLogFilter(filter: String) {
    _logFilter.value = filter
  }

  fun clearLogs() {
    viewModelScope.launch {
      repository.clearLogs()
    }
  }

  fun validateCode(codeToValidate: String = _inputCode.value) {
    if (codeToValidate.isBlank() || _isScanning.value) return
    viewModelScope.launch {
      _isScanning.value = true
      delay(250)
      val result = repository.validateAccess(codeToValidate)
      _lastValidationResult.value = result
      _showValidationOverlay.value = true
      _isScanning.value = false
      _inputCode.value = ""
    }
  }

  fun dismissValidationOverlay() {
    _showValidationOverlay.value = false
  }

  // --- Tab 2: Ocupação e Configuração de Salas (Cotada) ---
  private val _roomFilter = MutableStateFlow("Todas") // "Todas", "Livres", "Ocupadas"
  val roomFilter: StateFlow<String> = _roomFilter.asStateFlow()

  val allClassrooms: StateFlow<List<Classroom>> = repository.allClassrooms
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val classrooms: StateFlow<List<Classroom>> = combine(
    repository.allClassrooms,
    _roomFilter
  ) { rooms, filter ->
    when (filter) {
      "Livres" -> rooms.filter { !it.isOccupied }
      "Ocupadas" -> rooms.filter { it.isOccupied }
      else -> rooms
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _roomToOccupy = MutableStateFlow<Classroom?>(null)
  val roomToOccupy: StateFlow<Classroom?> = _roomToOccupy.asStateFlow()

  private val _classroomConfigState = MutableStateFlow<ClassroomConfigState?>(null)
  val classroomConfigState: StateFlow<ClassroomConfigState?> = _classroomConfigState.asStateFlow()

  private val _classroomFormError = MutableStateFlow<String?>(null)
  val classroomFormError: StateFlow<String?> = _classroomFormError.asStateFlow()

  fun setRoomFilter(filter: String) {
    _roomFilter.value = filter
  }

  fun openOccupyDialog(room: Classroom) {
    _roomToOccupy.value = room
  }

  fun closeOccupyDialog() {
    _roomToOccupy.value = null
  }

  fun saveRoomOccupancy(
    roomId: Long,
    occupancy: Int,
    leader: String,
    subject: String,
    startTime: String,
    endTime: String
  ) {
    viewModelScope.launch {
      repository.occupyRoom(roomId, occupancy, leader, subject, startTime, endTime)
      _roomToOccupy.value = null
    }
  }

  fun releaseRoom(roomId: Long) {
    viewModelScope.launch {
      repository.releaseRoom(roomId)
    }
  }

  fun adjustRoomOccupancy(roomId: Long, delta: Int) {
    viewModelScope.launch {
      repository.updateRoomOccupancy(roomId, delta)
    }
  }

  // Administrator Classroom Management Methods
  fun openAddClassroomDialog() {
    if (!_isAdminLoggedIn.value) {
      openAdminLoginDialog("Apenas Administradores do CEng podem adicionar novas salas ou laboratórios ao Prédio Cotada.")
      return
    }
    _classroomFormError.value = null
    _classroomConfigState.value = ClassroomConfigState(
      isEditing = false,
      classroom = Classroom(
        code = "Sala " + (103..499).random(),
        name = "",
        floor = "1º Andar",
        capacity = 35
      )
    )
  }

  fun openEditClassroomConfigDialog(classroom: Classroom) {
    if (!_isAdminLoggedIn.value) {
      openAdminLoginDialog("Apenas Administradores do CEng podem configurar nomes, códigos e lotações das salas.")
      return
    }
    _classroomFormError.value = null
    _classroomConfigState.value = ClassroomConfigState(isEditing = true, classroom = classroom)
  }

  fun closeClassroomConfigDialog() {
    _classroomConfigState.value = null
    _classroomFormError.value = null
  }

  fun saveClassroomConfig(classroom: Classroom) {
    if (!_isAdminLoggedIn.value) return
    viewModelScope.launch {
      val result = repository.saveClassroomConfigChecked(classroom)
      if (result.isSuccess) {
        _classroomFormError.value = null
        _classroomConfigState.value = null
      } else {
        _classroomFormError.value = result.exceptionOrNull()?.message ?: "Erro ao salvar sala."
      }
    }
  }

  fun deleteClassroom(classroom: Classroom) {
    if (!_isAdminLoggedIn.value) {
      openAdminLoginDialog("Apenas Administradores podem excluir salas da estrutura do Prédio Cotada.")
      return
    }
    viewModelScope.launch {
      repository.deleteClassroomById(classroom.id)
      _classroomConfigState.value = null
    }
  }

  // --- Tab 3: Gestão da Base UFPel ---
  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _bondFilter = MutableStateFlow("Todos") // "Todos", "Discentes", "Docentes", "Técnico-Administrativo"
  val bondFilter: StateFlow<String> = _bondFilter.asStateFlow()

  val allUsers: StateFlow<List<UfpelUser>> = repository.allUsers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val users: StateFlow<List<UfpelUser>> = combine(
    repository.allUsers,
    _searchQuery,
    _bondFilter
  ) { list, query, bond ->
    val targetBond = when (bond) {
      "Discentes" -> "Discente"
      "Docentes" -> "Docente"
      else -> bond
    }
    list.filter { user ->
      val matchesQuery = query.isBlank() ||
        user.name.contains(query, ignoreCase = true) ||
        user.matriculaOrSiape.contains(query, ignoreCase = true) ||
        user.courseOrDept.contains(query, ignoreCase = true)

      val matchesBond = targetBond == "Todos" || user.bond.equals(targetBond, ignoreCase = true)
      matchesQuery && matchesBond
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _userDialogState = MutableStateFlow<UserDialogState?>(null)
  val userDialogState: StateFlow<UserDialogState?> = _userDialogState.asStateFlow()

  private val _userFormError = MutableStateFlow<String?>(null)
  val userFormError: StateFlow<String?> = _userFormError.asStateFlow()

  private val _userForBadge = MutableStateFlow<UfpelUser?>(null)
  val userForBadge: StateFlow<UfpelUser?> = _userForBadge.asStateFlow()

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
  }

  fun setBondFilter(bond: String) {
    _bondFilter.value = bond
  }

  fun openAddUserDialog() {
    _userFormError.value = null
    _userDialogState.value = UserDialogState(
      isEditing = false,
      user = UfpelUser(
        matriculaOrSiape = "2026" + (1000..9999).random(),
        name = "",
        bond = "Discente",
        courseOrDept = "Engenharia de Computação",
        email = "",
        status = "Ativo",
        avatarColorHex = listOf("#0284C7", "#059669", "#7C3AED", "#EC4899", "#D97706").random()
      )
    )
  }

  fun openEditUserDialog(user: UfpelUser) {
    _userFormError.value = null
    _userDialogState.value = UserDialogState(isEditing = true, user = user)
  }

  fun closeUserDialog() {
    _userDialogState.value = null
    _userFormError.value = null
  }

  fun saveUser(user: UfpelUser) {
    viewModelScope.launch {
      val result = repository.saveUserChecked(user)
      if (result.isSuccess) {
        _userFormError.value = null
        _userDialogState.value = null
      } else {
        _userFormError.value = result.exceptionOrNull()?.message ?: "Erro ao salvar cadastro."
      }
    }
  }

  fun deleteUser(user: UfpelUser) {
    if (!_isAdminLoggedIn.value) {
      openAdminLoginDialog("Apenas Administradores do CEng podem excluir alunos ou professores da base de dados.")
      return
    }
    viewModelScope.launch {
      repository.deleteUser(user)
    }
  }

  fun openBadgeDialog(user: UfpelUser) {
    _userForBadge.value = user
  }

  fun closeBadgeDialog() {
    _userForBadge.value = null
  }

  fun reseedCobaltoBase() {
    if (!_isAdminLoggedIn.value) {
      openAdminLoginDialog("Apenas Administradores do CEng podem restaurar a base acadêmica padrão.")
      return
    }
    viewModelScope.launch {
      repository.reseedAcademicBase()
    }
  }

  // --- Tab 4: Fale com a Direção ---
  val tickets: StateFlow<List<TicketMessage>> = repository.allTickets
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _selectedTicket = MutableStateFlow<TicketMessage?>(null)
  val selectedTicket: StateFlow<TicketMessage?> = _selectedTicket.asStateFlow()

  private val _ticketSuccessMessage = MutableStateFlow<String?>(null)
  val ticketSuccessMessage: StateFlow<String?> = _ticketSuccessMessage.asStateFlow()

  fun openTicketDetails(ticket: TicketMessage) {
    _selectedTicket.value = ticket
  }

  fun closeTicketDetails() {
    _selectedTicket.value = null
  }

  fun dismissSuccessMessage() {
    _ticketSuccessMessage.value = null
  }

  fun sendTicket(
    subject: String,
    urgency: String,
    senderName: String,
    senderMatricula: String,
    senderEmail: String,
    message: String
  ) {
    if (subject.isBlank() || message.isBlank() || senderName.isBlank()) return
    viewModelScope.launch {
      val ticket = repository.submitTicket(
        senderName = senderName,
        senderMatricula = senderMatricula,
        senderEmail = senderEmail,
        subject = subject,
        urgency = urgency,
        message = message
      )
      _ticketSuccessMessage.value = "Chamado ${ticket.protocol} enviado à Direção com sucesso!"
    }
  }
}
