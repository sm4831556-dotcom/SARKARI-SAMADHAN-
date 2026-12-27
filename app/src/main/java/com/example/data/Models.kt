package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class Sector(val labelEn: String, val labelHi: String) {
    GOVERNMENT("Government", "सरकारी"),
    PRIVATE("Private Co.", "प्राइवेट कंपनी");

    companion object {
        fun fromRaw(raw: String?): Sector =
            entries.firstOrNull { it.name == raw } ?: GOVERNMENT
    }
}

enum class PriorityLevel(val labelEn: String, val labelHi: String) {
    LOW("Low", "सामान्य"),
    MEDIUM("Medium", "मध्यम"),
    HIGH("High", "उच्च"),
    URGENT("Urgent", "अति आवश्यक");

    companion object {
        fun fromRaw(raw: String?): PriorityLevel =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class ComplaintStatus(val stepIndex: Int, val labelEn: String, val labelHi: String) {
    SUBMITTED(0, "Submitted", "दर्ज हुई"),
    INQUIRY_29H(1, "29h Inquiry", "29h जांच"),
    IN_PROGRESS(2, "In Progress", "प्रगति पर"),
    ESCALATED(2, "Escalated", "फॉरवर्ड"),
    RESOLVED(3, "Resolved", "समाधान"),
    VERIFIED(4, "Verified • ₹1K", "सत्यापित • ₹1K");

    companion object {
        fun fromRaw(raw: String?): ComplaintStatus =
            entries.firstOrNull { it.name == raw } ?: SUBMITTED
    }
}

enum class EscalationLevel(
    val rank: Int,
    val labelEn: String,
    val labelHi: String,
    val defaultOfficer: String,
) {
    DEPARTMENT(0, "Dept. Officer", "विभाग अधिकारी", "Department Grievance Officer"),
    DISTRICT_OFFICER(1, "District Officer", "जिला अधिकारी", "District Magistrate / Collector"),
    STATE_MINISTER(2, "State Minister", "राज्य मंत्री", "Office of State Minister"),
    CM_OFFICE(3, "CM Office", "CM कार्यालय", "Chief Minister Grievance Cell"),
    PMO(4, "PMO Portal", "PMO पोर्टल", "PMO Public Grievance Desk");

    fun nextLevel(): EscalationLevel =
        entries.firstOrNull { it.rank == rank + 1 } ?: PMO

    companion object {
        fun fromRaw(raw: String?): EscalationLevel =
            entries.firstOrNull { it.name == raw } ?: DEPARTMENT
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val state: String = "Delhi",
    val role: String = "CITIZEN",
    val preferredLanguage: String = "en",
    val pushAlertsEnabled: Boolean = true,
    val smsAlertsEnabled: Boolean = true,
    val rewardAmountTotal: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Complaint(
    @DocumentId val id: String = "",
    val userId: String = "",
    val referenceCode: String = "",
    val title: String = "",
    val description: String = "",
    val sector: String = Sector.GOVERNMENT.name,
    val state: String = "",
    val department: String = "",
    val companyName: String = "",
    val location: String = "",
    val priority: String = PriorityLevel.MEDIUM.name,
    val status: String = ComplaintStatus.SUBMITTED.name,
    val escalationLevel: String = EscalationLevel.DEPARTMENT.name,
    val assignedOfficerName: String = "",
    val hasPhotoEvidence: Boolean = false,
    val photoThumbnailBase64: String = "",
    val videoEvidenceLabel: String = "",
    val smsAlertRequested: Boolean = false,
    val publicVisible: Boolean = true,
    val inquiryStarted: Boolean = false,
    val rewardEligible: Boolean = false,
    val latestRemark: String = "",
    val slaDeadlineEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val sectorEnum: Sector get() = Sector.fromRaw(sector)
    val priorityEnum: PriorityLevel get() = PriorityLevel.fromRaw(priority)
    val statusEnum: ComplaintStatus get() = ComplaintStatus.fromRaw(status)
    val escalationEnum: EscalationLevel get() = EscalationLevel.fromRaw(escalationLevel)

    fun isSlaOverdue(nowMs: Long): Boolean {
        if (statusEnum == ComplaintStatus.RESOLVED || statusEnum == ComplaintStatus.VERIFIED) {
            return false
        }
        return slaDeadlineEpochMs > 0L && nowMs > slaDeadlineEpochMs
    }
}

@Keep
@IgnoreExtraProperties
data class TimelineEvent(
    @DocumentId val id: String = "",
    val complaintOwnerId: String = "",
    val actorUid: String = "",
    val actorLabel: String = "",
    val eventType: String = "SUBMITTED",
    val remark: String = "",
    val escalationLevel: String = EscalationLevel.DEPARTMENT.name,
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NotificationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val channel: String = "PUSH",
    val referenceCode: String = "",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MinisterMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val ministerId: String = "",
    val ministerName: String = "",
    val department: String = "",
    val state: String = "",
    val subject: String = "",
    val message: String = "",
    val priority: String = PriorityLevel.MEDIUM.name,
    val status: String = "SENT",
    val replyText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class DepartmentOfficer(
    val name: String,
    val designation: String,
    val designationHi: String,
    val email: String,
    val phone: String,
)

data class MinisterContact(
    val id: String,
    val name: String,
    val portfolioEn: String,
    val portfolioHi: String,
    val department: String,
    val state: String,
    val email: String,
    val helplinePhone: String,
    val videoRoomUrl: String,
    val officers: List<DepartmentOfficer>,
)

data class HelplineEntry(
    val titleEn: String,
    val titleHi: String,
    val number: String,
    val noteEn: String,
    val noteHi: String,
)
