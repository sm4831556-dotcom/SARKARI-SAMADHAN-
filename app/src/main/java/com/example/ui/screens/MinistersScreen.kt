package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CivicDirectory
import com.example.data.MinisterContact
import com.example.data.PriorityLevel
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.SaffronPrimary
import com.example.util.IntentHelper

@Composable
fun MinistersScreen(
    isSubmitting: Boolean,
    onSendMessage: (MinisterContact, String, String, PriorityLevel, () -> Unit) -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(CivicDirectory.ministers.first().id) }
    var messagingMinister by remember { mutableStateOf<MinisterContact?>(null) }

    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) CivicDirectory.ministers
        else CivicDirectory.ministers.filter { m ->
            m.name.lowercase().contains(q) ||
                m.department.lowercase().contains(q) ||
                m.portfolioEn.lowercase().contains(q) ||
                m.portfolioHi.contains(q) ||
                m.email.lowercase().contains(q)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.ministersTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        strings.ministersSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(strings.searchHint) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            items(filtered, key = { it.id }) { minister ->
                val expanded = expandedId == minister.id
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedId = if (expanded) null else minister.id },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = minister.name,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = if (strings.lang == AppLanguage.HI) minister.portfolioHi else minister.portfolioEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${minister.email} • ${minister.helplinePhone}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            IconButton(onClick = { expandedId = if (expanded) null else minister.id }) {
                                Icon(
                                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Button(
                                onClick = { messagingMinister = minister },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("message_minister_${minister.id}"),
                            ) {
                                Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.messageMinister, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { IntentHelper.sendEmail(context, minister.email, "Sarkari Kaam Feedback: ${minister.department}") },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Default.Email, contentDescription = strings.sendEmail, modifier = Modifier.size(18.dp))
                            }
                            OutlinedButton(
                                onClick = { IntentHelper.dialNumber(context, minister.helplinePhone) },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Default.Call, contentDescription = strings.callNow, modifier = Modifier.size(18.dp))
                            }
                            OutlinedButton(
                                onClick = { IntentHelper.openWebLink(context, minister.videoRoomUrl) },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = strings.videoConnect, modifier = Modifier.size(18.dp))
                            }
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HorizontalDivider()
                                Text(
                                    text = strings.officersListTitle,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                minister.officers.forEach { officer ->
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(10.dp),
                                        ) {
                                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(officer.name, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    text = if (strings.lang == AppLanguage.HI) officer.designationHi else officer.designation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = "${officer.email} • ${officer.phone}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                            IconButton(onClick = { IntentHelper.sendEmail(context, officer.email, "Sarkari Kaam Inquiry") }) {
                                                Icon(Icons.Default.Email, contentDescription = strings.sendEmail)
                                            }
                                            IconButton(onClick = { IntentHelper.dialNumber(context, officer.phone) }) {
                                                Icon(Icons.Default.Call, contentDescription = strings.callNow)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    messagingMinister?.let { minister ->
        SendMinisterMessageSheet(
            minister = minister,
            isSubmitting = isSubmitting,
            onDismiss = { messagingMinister = null },
            onSend = { subject, body, priority ->
                onSendMessage(minister, subject, body, priority) {
                    messagingMinister = null
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SendMinisterMessageSheet(
    minister: MinisterContact,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSend: (String, String, PriorityLevel) -> Unit,
) {
    val strings = LocalAppStrings.current
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(PriorityLevel.HIGH) }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(minister.name, style = MaterialTheme.typography.titleLarge)
            Text(minister.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it.take(140) },
                label = { Text(strings.msgSubjectLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("minister_msg_subject_input"),
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it.take(2000) },
                label = { Text(strings.msgBodyLabel) },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("minister_msg_body_input"),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PriorityLevel.entries) { p ->
                    FilterChip(
                        selected = priority == p,
                        onClick = { priority = p },
                        label = { Text(if (strings.lang == AppLanguage.HI) p.labelHi else p.labelEn) },
                        modifier = Modifier.height(48.dp),
                    )
                }
            }
            if (error != null) {
                Text(error ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = {
                    when {
                        subject.trim().length < 3 -> error = "Subject must be at least 3 characters."
                        body.trim().length < 5 -> error = "Message must be at least 5 characters."
                        else -> {
                            error = null
                            onSend(subject, body, priority)
                        }
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("send_minister_msg_confirm_btn"),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onSecondary)
                } else {
                    Text(strings.submit)
                }
            }
        }
    }
}
