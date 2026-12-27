package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Complaint
import com.example.data.ComplaintStatus
import com.example.data.EscalationLevel
import com.example.data.TimelineEvent
import com.example.ui.UiState
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SlaCountdownText
import com.example.ui.components.StatusPill
import com.example.ui.components.VideoConnectDialog
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.UrgentCrimson
import com.example.util.IntentHelper
import com.example.util.MediaHelper
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintDetailSheet(
    complaint: Complaint,
    timelineState: UiState<List<TimelineEvent>>,
    canManage: Boolean,
    isOwner: Boolean,
    defaultPhone: String,
    onDismiss: () -> Unit,
    onStatusAction: (ComplaintStatus, String) -> Unit,
    onEscalate: (String) -> Unit,
    onLogVideoCall: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var remark by remember { mutableStateOf("") }
    var showVideoDialog by remember { mutableStateOf(false) }

    val decodedBitmap = remember(complaint.photoThumbnailBase64) {
        MediaHelper.decodeBase64Bitmap(complaint.photoThumbnailBase64)
    }
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = complaint.referenceCode,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusPill(complaint.statusEnum)
            }

            Text(
                text = complaint.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PriorityBadge(complaint.priorityEnum)
                SlaCountdownText(complaint)
            }

            Text(
                text = buildString {
                    append("${complaint.department} • ${complaint.state}")
                    if (complaint.companyName.isNotBlank()) append(" • ${complaint.companyName}")
                    append("\n${complaint.location}")
                    append("\nAssigned: ${complaint.assignedOfficerName}")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (decodedBitmap != null) {
                Image(
                    bitmap = decodedBitmap.asImageBitmap(),
                    contentDescription = complaint.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp)),
                )
            }

            if (complaint.videoEvidenceLabel.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp),
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = SaffronPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${strings.videoAttached}: ${complaint.videoEvidenceLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            Text(
                text = complaint.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Reward banner if verified
            if (complaint.rewardEligible) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = EmeraldContainer,
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = EmeraldVerified)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (strings.lang == AppLanguage.HI) {
                                "बधाई! निरीक्षण सत्यापित — ₹1,000 उपहार इनाम स्वीकृत।"
                            } else {
                                "Inspection verified! ₹1,000 civic appreciation reward approved."
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldVerified,
                        )
                    }
                }
            }

            // Quick Connect Actions: Video Call, Helpline Dial, SMS Alert Composer
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = { showVideoDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_video_call_btn"),
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.videoConnect, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        IntentHelper.composeSms(
                            context,
                            defaultPhone,
                            "Sarkari Kaam Update [${complaint.referenceCode}]: Status is ${complaint.statusEnum.labelEn} at ${complaint.escalationEnum.labelEn}.",
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_sms_btn"),
                ) {
                    Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.smsAlert, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { IntentHelper.dialNumber(context, "1800112929") },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("detail_call_helpline_btn"),
                ) {
                    Icon(Icons.Default.Call, contentDescription = strings.helpline, modifier = Modifier.size(18.dp))
                }
            }

            // 5-Step Escalation Ladder
            HorizontalDivider()
            Text(strings.escalationPathTitle, style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                EscalationLevel.entries.forEach { level ->
                    val reached = complaint.escalationEnum.rank >= level.rank
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (reached) SaffronPrimary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                        ) {
                            Text(
                                text = (level.rank + 1).toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (reached) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (strings.lang == AppLanguage.HI) level.labelHi else level.labelEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Action Controls for Owner or Verified Admin/Officer
            if (canManage && complaint.statusEnum != ComplaintStatus.VERIFIED) {
                HorizontalDivider()
                OutlinedTextField(
                    value = remark,
                    onValueChange = { remark = it.take(500) },
                    label = { Text(strings.actionRemarkLabel) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = {
                            onStatusAction(ComplaintStatus.INQUIRY_29H, remark.ifBlank { "29-hour field inquiry initiated." })
                            remark = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("action_start_inquiry_btn"),
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.startInquiry29h, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            onEscalate(remark)
                            remark = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("action_escalate_btn"),
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.escalateNext, maxLines = 1)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = {
                            onStatusAction(ComplaintStatus.RESOLVED, remark.ifBlank { "Field work completed and marked resolved." })
                            remark = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("action_resolve_btn"),
                    ) {
                        Text(strings.markResolved, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            onStatusAction(ComplaintStatus.VERIFIED, remark.ifBlank { "Inspection verified. ₹1,000 reward approved!" })
                            remark = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("action_verify_reward_btn"),
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.verifyAndReward, maxLines = 1)
                    }
                }
            }

            // Immutable Timeline History
            HorizontalDivider()
            Text(strings.timelineTitle, style = MaterialTheme.typography.titleSmall)
            val events = (timelineState as? UiState.Success)?.data.orEmpty()
            if (events.isEmpty()) {
                Text(
                    text = complaint.latestRemark.ifBlank { "Registered with 29h inquiry SLA." },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    events.forEach { evt ->
                        val dateText = evt.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "Just now"
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "${evt.actorLabel} • ${evt.eventType}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = dateText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = evt.remark,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            if (isOwner || canManage) {
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = UrgentCrimson),
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (strings.lang == AppLanguage.HI) "हटाएं" else "Delete")
                    }
                }
            }
        }
    }

    if (showVideoDialog) {
        VideoConnectDialog(
            officerLabel = complaint.assignedOfficerName,
            videoUrl = "https://pgportal.gov.in",
            onLaunchVideo = onLogVideoCall,
            onDismiss = { showVideoDialog = false },
        )
    }
}
