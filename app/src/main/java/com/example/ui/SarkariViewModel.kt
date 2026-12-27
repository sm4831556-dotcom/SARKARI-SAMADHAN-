package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CivicDirectory
import com.example.data.Complaint
import com.example.data.ComplaintStatus
import com.example.data.EscalationLevel
import com.example.data.MinisterContact
import com.example.data.MinisterMessage
import com.example.data.NotificationLog
import com.example.data.PriorityLevel
import com.example.data.SarkariRepository
import com.example.data.Sector
import com.example.data.TimelineEvent
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class NotificationEvent(val title: String, val body: String, val id: Int)

@OptIn(ExperimentalCoroutinesApi::class)
class SarkariViewModel(
    private val repository: SarkariRepository,
    val currentUserId: String,
    initialLanguageCode: String,
) : ViewModel() {

    val isAdmin: Boolean = repository.isVerifiedAdmin()

    private val _selectedComplaintId = MutableStateFlow<String?>(null)
    val selectedComplaintId: StateFlow<String?> = _selectedComplaintId.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _pushNotificationEvent = MutableSharedFlow<NotificationEvent>(extraBufferCapacity = 8)
    val pushNotificationEvent: SharedFlow<NotificationEvent> = _pushNotificationEvent.asSharedFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialLanguageCode)
        }
    }

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing profile", fsError ?: error)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val publicComplaints: StateFlow<UiState<List<Complaint>>> =
        repository.observePublicComplaints(currentUserId)
            .map<List<Complaint>, UiState<List<Complaint>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing public complaints", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load public complaints"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val myComplaints: StateFlow<UiState<List<Complaint>>> =
        repository.observeMyComplaints(currentUserId)
            .map<List<Complaint>, UiState<List<Complaint>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing user complaints", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load your complaints"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val notifications: StateFlow<UiState<List<NotificationLog>>> =
        repository.observeNotifications(currentUserId)
            .map<List<NotificationLog>, UiState<List<NotificationLog>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing notifications", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load alerts"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val ministerMessages: StateFlow<UiState<List<MinisterMessage>>> =
        repository.observeMinisterMessages(currentUserId, isAdmin)
            .map<List<MinisterMessage>, UiState<List<MinisterMessage>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing minister messages", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load messages"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val selectedTimeline: StateFlow<UiState<List<TimelineEvent>>> =
        _selectedComplaintId
            .flatMapLatest { id ->
                if (id.isNullOrBlank()) {
                    flowOf<UiState<List<TimelineEvent>>>(UiState.Success(emptyList()))
                } else {
                    repository.observeTimeline(id, currentUserId)
                        .map<List<TimelineEvent>, UiState<List<TimelineEvent>>> { UiState.Success(it) }
                        .catch { error ->
                            val fsError = unwrapFirestoreError(error)
                            if (fsError == null && error is CancellationException) throw error
                            val root = fsError ?: error
                            Log.w(TAG, "Error observing timeline", root)
                            emit(UiState.Error(root.localizedMessage ?: "Failed to load timeline"))
                        }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

    fun selectComplaint(complaintId: String?) {
        _selectedComplaintId.value = complaintId
    }

    fun submitComplaint(
        sector: Sector,
        state: String,
        department: String,
        companyName: String,
        title: String,
        description: String,
        location: String,
        priority: PriorityLevel,
        escalationLevel: EscalationLevel,
        photoThumbnailBase64: String,
        videoEvidenceLabel: String,
        phoneForSms: String,
        smsOptIn: Boolean,
        onSuccess: () -> Unit,
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.submitComplaint(
                sector = sector,
                state = state,
                department = department,
                companyName = companyName,
                title = title,
                description = description,
                location = location,
                priority = priority,
                escalationLevel = escalationLevel,
                photoThumbnailBase64 = photoThumbnailBase64,
                videoEvidenceLabel = videoEvidenceLabel,
                phoneForSms = phoneForSms,
                smsOptIn = smsOptIn,
            )
            _isSubmitting.value = false
            result.onSuccess { ref ->
                _toastMessage.tryEmit("Registered $ref • 29h inquiry SLA started")
                _pushNotificationEvent.tryEmit(
                    NotificationEvent(
                        title = "Sarkari Kaam • $ref",
                        body = "Complaint registered! 29-hour inquiry SLA active.",
                        id = ref.hashCode(),
                    )
                )
                onSuccess()
            }.onFailure { err ->
                _toastMessage.tryEmit(err.localizedMessage ?: "Could not submit complaint.")
            }
        }
    }

    fun updateComplaintStatus(
        complaint: Complaint,
        newStatus: ComplaintStatus,
        newEscalation: EscalationLevel = complaint.escalationEnum,
        remark: String = "",
    ) {
        viewModelScope.launch {
            val result = repository.transitionComplaintStatus(
                complaint = complaint,
                newStatus = newStatus,
                newEscalation = newEscalation,
                remark = remark,
            )
            result.onSuccess {
                val msg = if (newStatus == ComplaintStatus.VERIFIED) {
                    "${complaint.referenceCode} verified! ₹${CivicDirectory.REWARD_AMOUNT_INR} reward unlocked."
                } else {
                    "${complaint.referenceCode} → ${newStatus.labelEn} (${newEscalation.labelEn})"
                }
                _toastMessage.tryEmit(msg)
                _pushNotificationEvent.tryEmit(
                    NotificationEvent(
                        title = "Status Update • ${complaint.referenceCode}",
                        body = msg,
                        id = (complaint.id + newStatus.name).hashCode(),
                    )
                )
            }.onFailure { err ->
                _toastMessage.tryEmit(err.localizedMessage ?: "Action not permitted for this account.")
            }
        }
    }

    fun escalateComplaint(complaint: Complaint, remark: String) {
        val nextLevel = complaint.escalationEnum.nextLevel()
        updateComplaintStatus(
            complaint = complaint,
            newStatus = ComplaintStatus.ESCALATED,
            newEscalation = nextLevel,
            remark = remark.ifBlank {
                "Auto-escalated past review window to ${nextLevel.labelEn}."
            },
        )
    }

    fun logVideoCallLaunch(complaint: Complaint) {
        viewModelScope.launch {
            repository.logVideoHearingEvent(complaint)
        }
    }

    fun deleteComplaint(complaintId: String) {
        viewModelScope.launch {
            repository.deleteComplaint(complaintId)
                .onSuccess {
                    if (_selectedComplaintId.value == complaintId) {
                        _selectedComplaintId.value = null
                    }
                    _toastMessage.tryEmit("Complaint removed.")
                }
                .onFailure { err ->
                    _toastMessage.tryEmit(err.localizedMessage ?: "Delete failed.")
                }
        }
    }

    fun sendMinisterMessage(
        minister: MinisterContact,
        subject: String,
        body: String,
        priority: PriorityLevel,
        onSuccess: () -> Unit,
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.sendMinisterMessage(minister, subject, body, priority)
            _isSubmitting.value = false
            result.onSuccess {
                _toastMessage.tryEmit("Message sent to ${minister.name}")
                _pushNotificationEvent.tryEmit(
                    NotificationEvent(
                        title = "Sent to ${minister.name}",
                        body = subject,
                        id = subject.hashCode(),
                    )
                )
                onSuccess()
            }.onFailure { err ->
                _toastMessage.tryEmit(err.localizedMessage ?: "Failed to send message.")
            }
        }
    }

    fun replyToMessage(messageId: String, reply: String) {
        viewModelScope.launch {
            repository.replyToMinisterMessage(messageId, reply)
                .onSuccess { _toastMessage.tryEmit("Official reply posted.") }
                .onFailure { err -> _toastMessage.tryEmit(err.localizedMessage ?: "Reply failed.") }
        }
    }

    fun savePreferences(
        phone: String,
        state: String,
        languageCode: String,
        pushEnabled: Boolean,
        smsEnabled: Boolean,
        rewardTotal: Long,
    ) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                phone = phone,
                state = state,
                languageCode = languageCode,
                pushEnabled = pushEnabled,
                smsEnabled = smsEnabled,
                rewardTotal = rewardTotal,
            ).onSuccess {
                _toastMessage.tryEmit("Preferences saved.")
            }.onFailure { err ->
                _toastMessage.tryEmit(err.localizedMessage ?: "Could not save preferences.")
            }
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "SarkariVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
