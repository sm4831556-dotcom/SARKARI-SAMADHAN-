package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Complaint
import com.example.data.ComplaintStatus
import com.example.data.EscalationLevel
import com.example.data.MinisterMessage
import com.example.data.Sector
import com.example.ui.UiState
import com.example.ui.components.ComplaintCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.UrgentCrimson

@Composable
fun DashboardsScreen(
    currentUserId: String,
    isAdmin: Boolean,
    publicComplaintsState: UiState<List<Complaint>>,
    myComplaintsState: UiState<List<Complaint>>,
    messagesState: UiState<List<MinisterMessage>>,
    onComplaintClick: (Complaint) -> Unit,
    onQuickStatus: (Complaint, ComplaintStatus, String) -> Unit,
    onQuickEscalate: (Complaint) -> Unit,
    onReplyMessage: (String, String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }

    val allComplaints = (publicComplaintsState as? UiState.Success)?.data.orEmpty()
    val myComplaints = (myComplaintsState as? UiState.Success)?.data.orEmpty()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()

    val tabs = listOf(strings.tabMyCases, strings.tabOfficer, strings.tabMinister)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(top = 12.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = strings.dashboardsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Surface(
                        color = if (isAdmin) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Icon(
                                imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                contentDescription = null,
                                tint = if (isAdmin) EmeraldVerified else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isAdmin) strings.adminAccessBadge else strings.citizenOwnerBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isAdmin) EmeraldVerified else MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { index, label ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dashboard_tab_$index"),
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            when (selectedTab) {
                0 -> MyCasesTab(myComplaints, onComplaintClick)
                1 -> OfficerDashboardTab(
                    allComplaints = allComplaints,
                    currentUserId = currentUserId,
                    isAdmin = isAdmin,
                    onComplaintClick = onComplaintClick,
                    onQuickStatus = onQuickStatus,
                    onQuickEscalate = onQuickEscalate,
                )
                2 -> MinisterDashboardTab(
                    allComplaints = allComplaints,
                    messages = messages,
                    isAdmin = isAdmin,
                    onComplaintClick = onComplaintClick,
                    onReplyMessage = onReplyMessage,
                )
            }
        }
    }
}

@Composable
private fun MyCasesTab(
    complaints: List<Complaint>,
    onComplaintClick: (Complaint) -> Unit,
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (complaints.isEmpty()) {
            item {
                EmptyDashboardCard(
                    title = strings.noComplaintsYet,
                    subtitle = strings.noComplaintsHint,
                )
            }
        } else {
            items(complaints, key = { it.id }) { complaint ->
                ComplaintCard(complaint = complaint, onClick = { onComplaintClick(complaint) })
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun OfficerDashboardTab(
    allComplaints: List<Complaint>,
    currentUserId: String,
    isAdmin: Boolean,
    onComplaintClick: (Complaint) -> Unit,
    onQuickStatus: (Complaint, ComplaintStatus, String) -> Unit,
    onQuickEscalate: (Complaint) -> Unit,
) {
    val strings = LocalAppStrings.current
    val nowMs = System.currentTimeMillis()
    val pendingQueue = remember(allComplaints) {
        allComplaints.sortedWith(
            compareByDescending<Complaint> { it.isSlaOverdue(nowMs) }
                .thenByDescending { it.priorityEnum.ordinal }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = strings.officerRoleNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        if (pendingQueue.isEmpty()) {
            item {
                EmptyDashboardCard(strings.noComplaintsYet, strings.noComplaintsHint)
            }
        } else {
            items(pendingQueue, key = { it.id }) { complaint ->
                val canAct = (isAdmin || complaint.userId == currentUserId) &&
                    complaint.statusEnum != ComplaintStatus.VERIFIED
                ComplaintCard(
                    complaint = complaint,
                    onClick = { onComplaintClick(complaint) },
                    trailingAction = if (canAct) {
                        {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onQuickStatus(
                                            complaint,
                                            ComplaintStatus.INQUIRY_29H,
                                            "Officer started mandatory 29-hour field inquiry.",
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("29h", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onQuickEscalate(complaint) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.escalateNext, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        onQuickStatus(
                                            complaint,
                                            ComplaintStatus.RESOLVED,
                                            "Work completed by officer and submitted for inspection.",
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.resolved, maxLines = 1)
                                }
                            }
                        }
                    } else null,
                )
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun MinisterDashboardTab(
    allComplaints: List<Complaint>,
    messages: List<MinisterMessage>,
    isAdmin: Boolean,
    onComplaintClick: (Complaint) -> Unit,
    onReplyMessage: (String, String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val nowMs = System.currentTimeMillis()
    val total = allComplaints.size
    val onTimeCount = allComplaints.count { !it.isSlaOverdue(nowMs) }
    val slaPercent = if (total == 0) 100 else ((onTimeCount * 100) / total)
    val cmPmCases = allComplaints.filter {
        it.escalationEnum == EscalationLevel.CM_OFFICE ||
            it.escalationEnum == EscalationLevel.PMO ||
            it.escalationEnum == EscalationLevel.STATE_MINISTER
    }
    val govtCount = allComplaints.count { it.sectorEnum == Sector.GOVERNMENT }
    val privateCount = allComplaints.count { it.sectorEnum == Sector.PRIVATE }

    val statusCounts = listOf(
        Triple(strings.statusSubmitted, allComplaints.count { it.statusEnum == ComplaintStatus.SUBMITTED }, CivicNavy),
        Triple(strings.inInquiry, allComplaints.count { it.statusEnum == ComplaintStatus.INQUIRY_29H || it.statusEnum == ComplaintStatus.IN_PROGRESS }, AmberWarning),
        Triple(strings.statusEscalated, allComplaints.count { it.statusEnum == ComplaintStatus.ESCALATED }, UrgentCrimson),
        Triple(strings.resolved, allComplaints.count { it.statusEnum == ComplaintStatus.RESOLVED || it.statusEnum == ComplaintStatus.VERIFIED }, EmeraldVerified),
    )

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Oversight Analytics Card with Compose Canvas Chart
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(strings.ministerAnalyticsTitle, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MiniKpi(strings.slaComplianceLabel, "$slaPercent%", EmeraldVerified, Modifier.weight(1f))
                        MiniKpi(strings.escalatedToCmPm, cmPmCases.size.toString(), UrgentCrimson, Modifier.weight(1f))
                        MiniKpi(strings.government, govtCount.toString(), CivicNavy, Modifier.weight(1f))
                        MiniKpi(strings.privateCompany, privateCount.toString(), SaffronPrimary, Modifier.weight(1f))
                    }

                    val maxVal = statusCounts.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .padding(top = 8.dp),
                    ) {
                        val barWidth = size.width / (statusCounts.size * 2f)
                        statusCounts.forEachIndexed { idx, (_, count, color) ->
                            val heightFraction = count.toFloat() / maxVal.toFloat()
                            val barHeight = (size.height - 8f) * heightFraction.coerceAtLeast(0.06f)
                            val x = idx * (size.width / statusCounts.size) + barWidth / 2f
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(x, size.height - barHeight),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        statusCounts.forEach { (label, count, _) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(count.toString(), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // CM / PM Escalation Watchlist
        if (cmPmCases.isNotEmpty()) {
            item {
                Text(strings.escalatedToCmPm, style = MaterialTheme.typography.titleMedium)
            }
            items(cmPmCases.take(5), key = { "esc_${it.id}" }) { c ->
                ComplaintCard(complaint = c, onClick = { onComplaintClick(c) })
            }
        }

        // Direct Messages & Feedback Inbox
        item {
            Text(strings.citizenMessagesInbox, style = MaterialTheme.typography.titleMedium)
        }
        if (messages.isEmpty()) {
            item {
                EmptyDashboardCard(strings.noMessagesYet, strings.ministersSubtitle)
            }
        } else {
            items(messages, key = { it.id }) { msg ->
                MinisterMessageCard(
                    message = msg,
                    canReply = isAdmin,
                    onSendReply = { reply -> onReplyMessage(msg.id, reply) },
                )
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun MiniKpi(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.09f),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun MinisterMessageCard(
    message: MinisterMessage,
    canReply: Boolean,
    onSendReply: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var replyDraft by remember { mutableStateOf("") }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = message.ministerName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (message.status == "REPLIED") MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = message.status,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            Text(message.subject, style = MaterialTheme.typography.titleSmall)
            Text(message.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (message.replyText.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp),
                    ) {
                        Icon(Icons.Default.MarkEmailRead, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(message.replyText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }
            } else if (canReply) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it.take(1000) },
                        placeholder = { Text(strings.replyPlaceholder) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            if (replyDraft.isNotBlank()) {
                                onSendReply(replyDraft)
                                replyDraft = ""
                            }
                        },
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(Icons.Default.Send, contentDescription = strings.sendReply, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyDashboardCard(title: String, subtitle: String) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
