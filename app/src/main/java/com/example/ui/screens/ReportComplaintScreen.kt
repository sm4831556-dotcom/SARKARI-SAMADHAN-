package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CivicDirectory
import com.example.data.EscalationLevel
import com.example.data.PriorityLevel
import com.example.data.Sector
import com.example.ui.components.DropdownSelectorField
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SaffronPrimary
import com.example.util.MediaHelper
import kotlinx.coroutines.launch

@Composable
fun ReportComplaintScreen(
    defaultPhone: String,
    isSubmitting: Boolean,
    onSubmit: (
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
    ) -> Unit,
    onSubmittedNavigate: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sector by remember { mutableStateOf(Sector.GOVERNMENT) }
    var selectedState by remember { mutableStateOf(CivicDirectory.indianStatesAndUTs.first()) }
    var selectedDepartment by remember { mutableStateOf(CivicDirectory.govtDepartments.first()) }
    var companyName by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(PriorityLevel.HIGH) }
    var escalationTarget by remember { mutableStateOf(EscalationLevel.DEPARTMENT) }
    var photoBase64 by remember { mutableStateOf("") }
    var videoLabel by remember { mutableStateOf("") }
    var phone by remember(defaultPhone) { mutableStateOf(defaultPhone) }
    var smsOptIn by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker for images (Google Play compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = MediaHelper.encodeImageThumbnail(context, uri)
                if (encoded != null) photoBase64 = encoded
            }
        }
    }

    // Zero-permission Android Photo Picker for video evidence
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            videoLabel = MediaHelper.resolveDisplayName(context, uri, "evidence_video.mp4")
        }
    }

    val decodedPreview = remember(photoBase64) {
        MediaHelper.decodeBase64Bitmap(photoBase64)
    }

    val departments = if (sector == Sector.GOVERNMENT) {
        CivicDirectory.govtDepartments
    } else {
        CivicDirectory.privateCategories
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = strings.reportTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.reportSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Sector Selection
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.sectorLabel, style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = sector == Sector.GOVERNMENT,
                            onClick = {
                                sector = Sector.GOVERNMENT
                                selectedDepartment = CivicDirectory.govtDepartments.first()
                            },
                            label = { Text(strings.government) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sector_govt_chip"),
                        )
                        FilterChip(
                            selected = sector == Sector.PRIVATE,
                            onClick = {
                                sector = Sector.PRIVATE
                                selectedDepartment = CivicDirectory.privateCategories.first()
                            },
                            label = { Text(strings.privateCompany) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sector_private_chip"),
                        )
                    }
                }
            }

            // State + Department
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DropdownSelectorField(
                        label = strings.stateLabel,
                        selectedValue = selectedState,
                        options = CivicDirectory.indianStatesAndUTs,
                        onSelected = { selectedState = it },
                    )
                    DropdownSelectorField(
                        label = strings.departmentLabel,
                        selectedValue = selectedDepartment,
                        options = departments,
                        onSelected = { selectedDepartment = it },
                    )
                    if (sector == Sector.PRIVATE) {
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it.take(120) },
                            label = { Text(strings.companyNameLabel) },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("company_name_input"),
                        )
                    }
                }
            }

            // Title, Description, Location
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(140) },
                        label = { Text(strings.complaintTitleLabel) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complaint_title_input"),
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it.take(2000) },
                        label = { Text(strings.complaintDescLabel) },
                        minLines = 3,
                        maxLines = 6,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complaint_desc_input"),
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it.take(200) },
                        label = { Text(strings.locationLabel) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complaint_location_input"),
                    )
                }
            }

            // Priority Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.priorityLabel, style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PriorityLevel.entries) { level ->
                            FilterChip(
                                selected = priority == level,
                                onClick = { priority = level },
                                label = {
                                    Text(if (strings.lang == AppLanguage.HI) level.labelHi else level.labelEn)
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("priority_chip_${level.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Escalation Target Level
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.escalationTargetLabel, style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EscalationLevel.entries) { level ->
                            FilterChip(
                                selected = escalationTarget == level,
                                onClick = { escalationTarget = level },
                                label = {
                                    Text(if (strings.lang == AppLanguage.HI) level.labelHi else level.labelEn)
                                },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                    }
                }
            }

            // Photo & Video Evidence (Zero-Permission Android Photo Picker)
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(strings.evidenceLabel, style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("attach_photo_button"),
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.attachPhoto)
                            }
                            OutlinedButton(
                                onClick = {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("attach_video_button"),
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.attachVideo)
                            }
                        }

                        if (decodedPreview != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Image(
                                    bitmap = decodedPreview.asImageBitmap(),
                                    contentDescription = strings.photoAttached,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                )
                                Spacer(Modifier.width(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.photoAttached, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { photoBase64 = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = strings.removeMedia)
                                }
                            }
                        }

                        if (videoLabel.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = null, tint = SaffronPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${strings.videoAttached}: $videoLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(onClick = { videoLabel = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = strings.removeMedia)
                                }
                            }
                        }
                    }
                }
            }

            // SMS Alert Opt-In (Private Phone)
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Sms, contentDescription = null, tint = EmeraldVerified)
                                Spacer(Modifier.width(8.dp))
                                Text(strings.smsOptInLabel, style = MaterialTheme.typography.bodyMedium)
                            }
                            Switch(
                                checked = smsOptIn,
                                onCheckedChange = { smsOptIn = it },
                                modifier = Modifier.testTag("sms_opt_in_switch"),
                            )
                        }
                        if (smsOptIn) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it.take(15) },
                                label = { Text(strings.smsPhoneLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sms_phone_input"),
                            )
                        }
                        Text(
                            text = strings.smsNoticeNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Validation error
            if (validationError != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = validationError ?: "",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            // Submit Button
            item {
                Button(
                    onClick = {
                        when {
                            title.trim().length < 3 -> validationError = "Please enter a clear complaint headline (min 3 characters)."
                            description.trim().length < 5 -> validationError = "Please describe the issue in detail (min 5 characters)."
                            location.trim().length < 2 -> validationError = "Please provide the exact location / address."
                            else -> {
                                validationError = null
                                onSubmit(
                                    sector,
                                    selectedState,
                                    selectedDepartment,
                                    companyName,
                                    title,
                                    description,
                                    location,
                                    priority,
                                    escalationTarget,
                                    photoBase64,
                                    videoLabel,
                                    phone,
                                    smsOptIn,
                                ) {
                                    title = ""
                                    description = ""
                                    location = ""
                                    companyName = ""
                                    photoBase64 = ""
                                    videoLabel = ""
                                    onSubmittedNavigate()
                                }
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_complaint_button"),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onSecondary,
                            strokeWidth = 2.5.dp,
                        )
                    } else {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.submitComplaintBtn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
