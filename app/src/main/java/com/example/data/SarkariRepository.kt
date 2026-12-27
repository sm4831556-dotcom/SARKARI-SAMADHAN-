package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.math.abs

class SarkariRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun isVerifiedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(CivicDirectory.ADMIN_EMAIL, ignoreCase = true)
    }

    suspend fun ensureUserProfile(preferredLanguage: String = "en"): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val user = auth.currentUser ?: error("Not signed in")
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to (user.displayName?.takeIf { it.isNotBlank() } ?: "Citizen").take(100),
                    "email" to (user.email ?: "").take(160),
                    "state" to "Delhi (NCT)",
                    "role" to "CITIZEN",
                    "preferredLanguage" to if (preferredLanguage == "hi") "hi" else "en",
                    "pushAlertsEnabled" to true,
                    "smsAlertsEnabled" to true,
                    "rewardAmountTotal" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observePublicComplaints(uid: String): Flow<List<Complaint>> = flow {
        val path = "complaints"
        emitAll(
            db.collection(path)
                .whereEqualTo("publicVisible", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Complaint::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyComplaints(uid: String): Flow<List<Complaint>> = flow {
        val path = "complaints"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Complaint::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTimeline(complaintId: String, uid: String): Flow<List<TimelineEvent>> = flow {
        val path = "complaints/$complaintId/timeline"
        emitAll(
            db.collection("complaints").document(complaintId).collection("timeline")
                .whereEqualTo("publicVisible", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TimelineEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeNotifications(uid: String): Flow<List<NotificationLog>> = flow {
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        NotificationLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMinisterMessages(uid: String, adminMode: Boolean): Flow<List<MinisterMessage>> = flow {
        val path = "minister_messages"
        val query = if (adminMode) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("userId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MinisterMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitComplaint(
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
    ): Result<String> {
        var docPath = "complaints"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanDesc = description.trim().take(2000)
            val cleanLocation = location.trim().take(200)
            require(cleanTitle.length >= 3) { "Title must be at least 3 characters." }
            require(cleanDesc.length >= 5) { "Description must be at least 5 characters." }
            require(cleanLocation.length >= 2) { "Location is required." }

            val complaintId = "cmp_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val refSuffix = (1000 + abs(complaintId.hashCode() % 9000)).toString()
            val referenceCode = "SK-2026-$refSuffix"
            val docRef = db.collection("complaints").document(complaintId)
            docPath = docRef.path

            val deadlineMs = System.currentTimeMillis() + CivicDirectory.SLA_MILLIS
            val assignedOfficer = CivicDirectory.defaultOfficerFor(sector, department, escalationLevel)

            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("referenceCode", referenceCode)
                put("title", cleanTitle)
                put("description", cleanDesc)
                put("sector", sector.name)
                put("state", state.trim().take(80))
                put("department", department.trim().take(100))
                if (sector == Sector.PRIVATE && companyName.isNotBlank()) {
                    put("companyName", companyName.trim().take(120))
                }
                put("location", cleanLocation)
                put("priority", priority.name)
                put("status", ComplaintStatus.SUBMITTED.name)
                put("escalationLevel", escalationLevel.name)
                put("assignedOfficerName", assignedOfficer.take(120))
                put("hasPhotoEvidence", photoThumbnailBase64.isNotBlank())
                if (photoThumbnailBase64.isNotBlank()) {
                    put("photoThumbnailBase64", photoThumbnailBase64.take(149_000))
                }
                if (videoEvidenceLabel.isNotBlank()) {
                    put("videoEvidenceLabel", videoEvidenceLabel.trim().take(200))
                }
                put("smsAlertRequested", smsOptIn)
                put("publicVisible", true)
                put("inquiryStarted", false)
                put("rewardEligible", false)
                put("latestRemark", "Registered online. 29-hour inquiry SLA started.")
                put("slaDeadlineEpochMs", deadlineMs)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()

            // Initial immutable timeline event
            val eventId = "evt_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            db.collection("complaints").document(complaintId)
                .collection("timeline").document(eventId)
                .set(
                    mapOf(
                        "complaintOwnerId" to uid,
                        "actorUid" to uid,
                        "actorLabel" to (auth.currentUser?.displayName?.take(80) ?: "Citizen"),
                        "eventType" to "SUBMITTED",
                        "remark" to "Complaint registered with ${priority.labelEn} priority. 29-hour inquiry SLA active.",
                        "escalationLevel" to escalationLevel.name,
                        "publicVisible" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()

            // Private SMS phone contact (PII isolated under /users/{uid}/alert_contacts)
            val cleanPhone = phoneForSms.trim().take(20)
            if (smsOptIn && cleanPhone.length >= 7) {
                db.collection("users").document(uid)
                    .collection("alert_contacts").document(complaintId)
                    .set(
                        mapOf(
                            "userId" to uid,
                            "phoneNumber" to cleanPhone,
                            "referenceCode" to referenceCode,
                            "smsOptIn" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
            }

            // Notification history entry
            logNotification(
                targetUid = uid,
                title = "Registered: $referenceCode",
                body = "Your complaint '$cleanTitle' is live on the public dashboard. 29-hour inquiry SLA started.",
                channel = if (smsOptIn) "BOTH" else "PUSH",
                referenceCode = referenceCode,
            )

            Result.success(referenceCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun transitionComplaintStatus(
        complaint: Complaint,
        newStatus: ComplaintStatus,
        newEscalation: EscalationLevel,
        remark: String,
    ): Result<Unit> {
        val docPath = "complaints/${complaint.id}"
        return try {
            val uid = requireUserId()
            require(complaint.id.isNotBlank()) { "Complaint ID is required." }
            val cleanRemark = remark.trim().ifBlank { "Status updated to ${newStatus.labelEn}." }.take(500)
            val assignedOfficer = CivicDirectory.defaultOfficerFor(
                complaint.sectorEnum,
                complaint.department,
                newEscalation,
            ).take(120)
            val inquiryStarted = complaint.inquiryStarted ||
                newStatus == ComplaintStatus.INQUIRY_29H ||
                newStatus == ComplaintStatus.IN_PROGRESS ||
                newStatus == ComplaintStatus.RESOLVED ||
                newStatus == ComplaintStatus.VERIFIED
            val rewardEligible = complaint.rewardEligible || newStatus == ComplaintStatus.VERIFIED

            db.collection("complaints").document(complaint.id).update(
                mapOf(
                    "status" to newStatus.name,
                    "escalationLevel" to newEscalation.name,
                    "assignedOfficerName" to assignedOfficer,
                    "inquiryStarted" to inquiryStarted,
                    "rewardEligible" to rewardEligible,
                    "latestRemark" to cleanRemark,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val eventId = "evt_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            db.collection("complaints").document(complaint.id)
                .collection("timeline").document(eventId)
                .set(
                    mapOf(
                        "complaintOwnerId" to complaint.userId,
                        "actorUid" to uid,
                        "actorLabel" to if (isVerifiedAdmin()) "Officer / Admin" else (auth.currentUser?.displayName?.take(80) ?: "Citizen"),
                        "eventType" to when (newStatus) {
                            ComplaintStatus.INQUIRY_29H -> "INQUIRY_29H"
                            ComplaintStatus.IN_PROGRESS -> "IN_PROGRESS"
                            ComplaintStatus.ESCALATED -> "ESCALATED"
                            ComplaintStatus.RESOLVED -> "RESOLVED"
                            ComplaintStatus.VERIFIED -> "VERIFIED"
                            else -> "SUBMITTED"
                        },
                        "remark" to cleanRemark,
                        "escalationLevel" to newEscalation.name,
                        "publicVisible" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()

            // Log notification for the complaint owner (allowed for owner or verified admin)
            if (complaint.userId == uid || isVerifiedAdmin()) {
                val notifTitle = if (newStatus == ComplaintStatus.VERIFIED) {
                    "₹1,000 Reward Approved • ${complaint.referenceCode}"
                } else {
                    "${complaint.referenceCode}: ${newStatus.labelEn}"
                }
                logNotification(
                    targetUid = complaint.userId,
                    title = notifTitle.take(120),
                    body = "$cleanRemark (${newEscalation.labelEn})".take(500),
                    channel = if (complaint.smsAlertRequested) "BOTH" else "PUSH",
                    referenceCode = complaint.referenceCode,
                )
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logVideoHearingEvent(complaint: Complaint): Result<Unit> {
        val docPath = "complaints/${complaint.id}/timeline"
        return try {
            val uid = requireUserId()
            if (complaint.userId != uid && !isVerifiedAdmin()) {
                return Result.success(Unit)
            }
            val eventId = "evt_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            db.collection("complaints").document(complaint.id)
                .collection("timeline").document(eventId)
                .set(
                    mapOf(
                        "complaintOwnerId" to complaint.userId,
                        "actorUid" to uid,
                        "actorLabel" to (auth.currentUser?.displayName?.take(80) ?: "Citizen"),
                        "eventType" to "VIDEO_REQUEST",
                        "remark" to "Video consultation room launched with ${complaint.assignedOfficerName}.",
                        "escalationLevel" to complaint.escalationLevel,
                        "publicVisible" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteComplaint(complaintId: String): Result<Unit> {
        val docPath = "complaints/$complaintId"
        return try {
            requireUserId()
            db.collection("complaints").document(complaintId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendMinisterMessage(
        minister: MinisterContact,
        subject: String,
        body: String,
        priority: PriorityLevel,
    ): Result<Unit> {
        val path = "minister_messages"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().take(140)
            val cleanBody = body.trim().take(2000)
            require(cleanSubject.length >= 3) { "Subject must be at least 3 characters." }
            require(cleanBody.length >= 5) { "Message must be at least 5 characters." }

            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(14)}"
            db.collection(path).document(msgId).set(
                mapOf(
                    "userId" to uid,
                    "senderName" to (auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Citizen").take(100),
                    "ministerId" to minister.id.take(64),
                    "ministerName" to minister.name.take(120),
                    "department" to minister.department.take(100),
                    "state" to minister.state.take(80),
                    "subject" to cleanSubject,
                    "message" to cleanBody,
                    "priority" to priority.name,
                    "status" to "SENT",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            logNotification(
                targetUid = uid,
                title = "Message Sent to ${minister.name}".take(120),
                body = cleanSubject.take(500),
                channel = "PUSH",
                referenceCode = minister.id.take(40),
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun replyToMinisterMessage(messageId: String, reply: String): Result<Unit> {
        val path = "minister_messages/$messageId"
        return try {
            requireUserId()
            val cleanReply = reply.trim().take(1000)
            require(cleanReply.isNotEmpty()) { "Reply cannot be empty." }
            db.collection("minister_messages").document(messageId).update(
                mapOf(
                    "status" to "REPLIED",
                    "replyText" to cleanReply,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        phone: String,
        state: String,
        languageCode: String,
        pushEnabled: Boolean,
        smsEnabled: Boolean,
        rewardTotal: Long,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "phone" to phone.trim().take(20),
                    "state" to state.trim().take(80),
                    "preferredLanguage" to if (languageCode == "hi") "hi" else "en",
                    "pushAlertsEnabled" to pushEnabled,
                    "smsAlertsEnabled" to smsEnabled,
                    "rewardAmountTotal" to rewardTotal.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun logNotification(
        targetUid: String,
        title: String,
        body: String,
        channel: String,
        referenceCode: String,
    ) {
        val notifId = "ntf_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        try {
            db.collection("users").document(targetUid)
                .collection("notifications").document(notifId)
                .set(
                    mapOf(
                        "userId" to targetUid,
                        "title" to title.take(120),
                        "body" to body.take(500),
                        "channel" to channel,
                        "referenceCode" to referenceCode.take(40),
                        "readFlag" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$targetUid/notifications/$notifId")
        }
    }

    private fun extractFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
