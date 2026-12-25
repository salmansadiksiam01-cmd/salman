package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceSession
import com.example.data.AuditLogEntry
import com.example.data.ChatMessage
import com.example.data.ChatRoom
import com.example.data.ClubRepository
import com.example.data.ClubSettings
import com.example.data.FundTransaction
import com.example.data.HeroSlide
import com.example.data.MemberPrivateInfo
import com.example.data.MemberProfile
import com.example.data.ModerationReport
import com.example.data.NoticeItem
import com.example.data.ResourceItem
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    HOME("Home"),
    DIRECTORY("Members"),
    CHAT("Chat"),
    CLUB("Club"),
    ADMIN("Admin"),
}

enum class ClubSubTab(val label: String) {
    ATTENDANCE("Attendance"),
    NOTICES("Notices"),
    RESOURCES("Resources"),
    FUND("Fund"),
    ID_CARD("ID Card QR"),
}

enum class AdminSubTab(val label: String) {
    OVERVIEW("Overview"),
    MEMBERS("Members"),
    SLIDES("Slider"),
    REPORTS("Reports"),
    AUDIT("Audit Log"),
    SETTINGS("Settings"),
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: ClubRepository,
    val currentUserId: String,
) : ViewModel() {

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _clubSubTab = MutableStateFlow(ClubSubTab.ATTENDANCE)
    val clubSubTab: StateFlow<ClubSubTab> = _clubSubTab.asStateFlow()

    private val _adminSubTab = MutableStateFlow(AdminSubTab.OVERVIEW)
    val adminSubTab: StateFlow<AdminSubTab> = _adminSubTab.asStateFlow()

    private val _selectedRoom = MutableStateFlow<ChatRoom?>(null)
    val selectedRoom: StateFlow<ChatRoom?> = _selectedRoom.asStateFlow()

    private val _viewIdMember = MutableStateFlow<MemberProfile?>(null)
    val viewIdMember: StateFlow<MemberProfile?> = _viewIdMember.asStateFlow()

    private val _bootstrapping = MutableStateFlow(true)
    val bootstrapping: StateFlow<Boolean> = _bootstrapping.asStateFlow()

    private val _bootstrapError = MutableStateFlow<String?>(null)
    val bootstrapError: StateFlow<String?> = _bootstrapError.asStateFlow()

    val myProfile: StateFlow<UiState<MemberProfile?>> =
        repository.observeMyProfile(currentUserId).toUiState("profile")

    val myPrivateInfo: StateFlow<MemberPrivateInfo?> =
        repository.observeMyPrivateInfo(currentUserId)
            .catch { error -> unwrapOrRethrow(error, "privateInfo") }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    val settings: StateFlow<ClubSettings> =
        repository.observeSettings(currentUserId)
            .catch { error -> unwrapOrRethrow(error, "settings"); emit(ClubSettings()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), ClubSettings())

    private val activeMemberGate: Flow<Boolean> = myProfile
        .map { state -> (state as? UiState.Success)?.data?.activeMember == true }
        .distinctUntilChanged()

    private val adminGate: Flow<Boolean> = myProfile
        .map { state -> (state as? UiState.Success)?.data?.admin == true }
        .distinctUntilChanged()

    val members: StateFlow<List<MemberProfile>> = activeMemberGate
        .flatMapLatest { active -> if (active) repository.observeMembers(currentUserId) else flowOf(emptyList()) }
        .catch { error -> unwrapOrRethrow(error, "members"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val notices: StateFlow<List<NoticeItem>> = activeMemberGate
        .flatMapLatest { active -> if (active) repository.observeNotices(currentUserId) else flowOf(emptyList()) }
        .catch { error -> unwrapOrRethrow(error, "notices"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val resources: StateFlow<List<ResourceItem>> = activeMemberGate
        .flatMapLatest { active -> if (active) repository.observeResources(currentUserId) else flowOf(emptyList()) }
        .catch { error -> unwrapOrRethrow(error, "resources"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val attendance: StateFlow<List<AttendanceSession>> = activeMemberGate
        .flatMapLatest { active -> if (active) repository.observeAttendance(currentUserId) else flowOf(emptyList()) }
        .catch { error -> unwrapOrRethrow(error, "attendance"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val finance: StateFlow<List<FundTransaction>> = activeMemberGate
        .flatMapLatest { active -> if (active) repository.observeFinance(currentUserId) else flowOf(emptyList()) }
        .catch { error -> unwrapOrRethrow(error, "finance"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val slides: StateFlow<List<HeroSlide>> = activeMemberGate
        .flatMapLatest { active -> if (active) repository.observeSlides(currentUserId) else flowOf(emptyList()) }
        .catch { error -> unwrapOrRethrow(error, "slides"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val conversations: StateFlow<List<ChatRoom>> = activeMemberGate
        .flatMapLatest { active ->
            if (!active) flowOf(emptyList())
            else adminGate.flatMapLatest { isAdmin -> repository.observeConversations(currentUserId, isAdmin) }
        }
        .catch { error -> unwrapOrRethrow(error, "conversations"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val activeMessages: StateFlow<UiState<List<ChatMessage>>> = _selectedRoom
        .flatMapLatest { room ->
            if (room == null) flowOf(UiState.Success(emptyList()))
            else repository.observeMessages(room, currentUserId)
                .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                .catch { error ->
                    val fsErr = findFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(UiState.Error((fsErr ?: error).message ?: "Failed to load messages"))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    val reports: StateFlow<List<ModerationReport>> = adminGate
        .flatMapLatest { isAdmin -> if (isAdmin) repository.observeReports(currentUserId) else flowOf(emptyList()) }
        .catch { error -> unwrapOrRethrow(error, "reports"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntry>> = adminGate
        .flatMapLatest { isAdmin -> if (isAdmin) repository.observeAuditLogs(currentUserId) else flowOf(emptyList()) }
        .catch { error -> unwrapOrRethrow(error, "auditLogs"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    init {
        bootstrap()
    }

    fun bootstrap() {
        viewModelScope.launch {
            _bootstrapping.value = true
            _bootstrapError.value = null
            repository.ensureMemberBootstrapped()
                .onFailure { _bootstrapError.value = it.localizedMessage ?: "Failed to initialize profile" }
            _bootstrapping.value = false
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun openClubSub(sub: ClubSubTab, idMember: MemberProfile? = null) {
        if (idMember != null) _viewIdMember.value = idMember
        _clubSubTab.value = sub
        _activeTab.value = AppTab.CLUB
    }

    fun openAdminSub(sub: AdminSubTab) {
        _adminSubTab.value = sub
        _activeTab.value = AppTab.ADMIN
    }

    fun selectRoom(room: ChatRoom?) {
        _selectedRoom.value = room
    }

    fun openDirectMessage(target: MemberProfile) {
        val me = currentProfileOrNull() ?: return
        if (target.uid == me.uid) return
        viewModelScope.launch {
            repository.openOrCreateDm(me, target)
                .onSuccess { room ->
                    _selectedRoom.value = room
                    _activeTab.value = AppTab.CHAT
                }
                .onFailure { emitToast(it.localizedMessage ?: "Could not open chat") }
        }
    }

    fun sendMessage(text: String, code: String = "", replySender: String = "", replyText: String = "") {
        val room = _selectedRoom.value ?: return
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.sendMessage(room, me, text, code, replySender, replyText)
                .onFailure { emitToast(it.localizedMessage ?: "Failed to send message") }
        }
    }

    fun toggleReaction(msg: ChatMessage, emoji: String) {
        val room = _selectedRoom.value ?: return
        viewModelScope.launch {
            repository.toggleReaction(room, msg, emoji)
                .onFailure { emitToast("Could not update reaction") }
        }
    }

    fun deleteMessage(msg: ChatMessage) {
        val room = _selectedRoom.value ?: return
        viewModelScope.launch {
            repository.deleteMessage(room.id, msg.id)
                .onSuccess { emitToast("Message deleted") }
                .onFailure { emitToast("Could not delete message") }
        }
    }

    fun reportMessage(msg: ChatMessage) {
        val room = _selectedRoom.value ?: return
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.reportMessage(room.name, room.id, msg, me)
                .onSuccess { emitToast("Reported to Admin moderation queue") }
                .onFailure { emitToast("Report failed") }
        }
    }

    fun saveOwnProfile(name: String, nameBn: String, semester: String, bio: String, phone: String, boardRoll: String, email: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.updateOwnProfile(name, nameBn, semester, bio, phone, boardRoll, email)
                .onSuccess { emitToast("Profile updated!"); onDone() }
                .onFailure { emitToast(it.localizedMessage ?: "Update failed") }
        }
    }

    fun approveMember(target: MemberProfile) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.approveMember(me, target)
                .onSuccess { emitToast("${target.name} approved!") }
                .onFailure { emitToast(it.localizedMessage ?: "Approval failed") }
        }
    }

    fun rejectPendingMember(target: MemberProfile) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.rejectPendingMember(me, target)
                .onSuccess { emitToast("Removed pending request") }
                .onFailure { emitToast("Action failed") }
        }
    }

    fun adminUpdateMember(
        target: MemberProfile,
        name: String,
        position: String,
        role: String,
        status: String,
        session: String,
        courses: List<String>,
        onDone: () -> Unit,
    ) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.adminUpdateMember(me, target, name, position, role, status, session, courses)
                .onSuccess { emitToast("Member updated & audited!"); onDone() }
                .onFailure { emitToast(it.localizedMessage ?: "Update failed") }
        }
    }

    fun addNotice(title: String, category: String, pinned: Boolean, body: String, onDone: () -> Unit = {}) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.addNotice(me, title, category, pinned, body)
                .onSuccess { emitToast("Notice published!"); onDone() }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to publish notice") }
        }
    }

    fun deleteNotice(item: NoticeItem) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.deleteNotice(me, item)
                .onSuccess { emitToast("Notice deleted") }
                .onFailure { emitToast("Delete failed") }
        }
    }

    fun addResource(course: String, title: String, type: String, url: String, onDone: () -> Unit = {}) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.addResource(me, course, title, type, url)
                .onSuccess { emitToast("Resource added!"); onDone() }
                .onFailure { emitToast(it.localizedMessage ?: "Invalid resource details") }
        }
    }

    fun deleteResource(id: String) {
        viewModelScope.launch {
            repository.deleteResource(id)
                .onSuccess { emitToast("Resource removed") }
                .onFailure { emitToast("Delete failed") }
        }
    }

    fun saveAttendance(course: String, dateLabel: String, records: Map<String, String>, onDone: () -> Unit = {}) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.saveAttendance(me, course, dateLabel, records)
                .onSuccess { emitToast("Attendance saved!"); onDone() }
                .onFailure { emitToast("Could not save attendance") }
        }
    }

    fun addFund(txType: String, category: String, amount: Long, note: String, onDone: () -> Unit = {}) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.addFundTransaction(me, txType, category, amount, note)
                .onSuccess { emitToast("Ledger updated!"); onDone() }
                .onFailure { emitToast(it.localizedMessage ?: "Invalid entry") }
        }
    }

    fun deleteFund(tx: FundTransaction) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.deleteFundTransaction(me, tx)
                .onSuccess { emitToast("Entry deleted") }
                .onFailure { emitToast("Delete failed") }
        }
    }

    fun addSlide(tag: String, themeKey: String, title: String, body: String, cta: String, actionKey: String, onDone: () -> Unit = {}) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.addHeroSlide(me, tag, themeKey, title, body, cta, actionKey)
                .onSuccess { emitToast("Hero slide added!"); onDone() }
                .onFailure { emitToast(it.localizedMessage ?: "Could not add slide") }
        }
    }

    fun toggleSlide(slide: HeroSlide) {
        viewModelScope.launch {
            repository.toggleSlideVisibility(slide)
                .onFailure { emitToast("Failed to update slide") }
        }
    }

    fun deleteSlide(id: String) {
        viewModelScope.launch {
            repository.deleteSlide(id)
                .onSuccess { emitToast("Slide removed") }
                .onFailure { emitToast("Delete failed") }
        }
    }

    fun resolveReport(report: ModerationReport, deleteMsg: Boolean) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.resolveReport(me, report, deleteMsg)
                .onSuccess { emitToast(if (deleteMsg) "Reported message deleted" else "Report dismissed") }
                .onFailure { emitToast("Action failed") }
        }
    }

    fun saveSettings(updated: ClubSettings) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.updateClubSettings(me, updated)
                .onSuccess { emitToast("Club settings & flags saved!") }
                .onFailure { emitToast(it.localizedMessage ?: "Could not save settings") }
        }
    }

    fun emitToast(msg: String) {
        _toastEvents.tryEmit(msg)
    }

    private fun currentProfileOrNull(): MemberProfile? =
        (myProfile.value as? UiState.Success)?.data

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = findFirestoreException(error)
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Stream error ($label)", root)
                emit(UiState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    private fun findFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun unwrapOrRethrow(error: Throwable, label: String) {
        val fsErr = findFirestoreException(error)
        if (fsErr == null && error is CancellationException) throw error
        Log.w(TAG, "Error observing $label", fsErr ?: error)
    }

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT = 5000L
    }
}
