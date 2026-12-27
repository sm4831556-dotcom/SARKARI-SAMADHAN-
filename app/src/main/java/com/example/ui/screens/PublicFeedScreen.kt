package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CivicDirectory
import com.example.data.Complaint
import com.example.data.ComplaintStatus
import com.example.data.Sector
import com.example.ui.UiState
import com.example.ui.components.ComplaintCard
import com.example.ui.components.DropdownSelectorField
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SaffronPrimary

@Composable
fun PublicFeedScreen(
    complaintsState: UiState<List<Complaint>>,
    onComplaintClick: (Complaint) -> Unit,
    onNavigateToReport: () -> Unit,
    onOpenHelpline: () -> Unit,
    onOpenVideoConnect: () -> Unit,
) {
    val strings = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedSector by remember { mutableStateOf<Sector?>(null) }
    var selectedState by remember { mutableStateOf(strings.allStates) }
    var selectedDepartment by remember { mutableStateOf(strings.allDepartments) }

    val allComplaints = (complaintsState as? UiState.Success)?.data.orEmpty()

    val filteredComplaints by remember(allComplaints, searchQuery, selectedSector, selectedState, selectedDepartment, strings) {
        derivedStateOf {
            allComplaints.filter { c ->
                val matchesSector = selectedSector == null || c.sectorEnum == selectedSector
                val matchesState = selectedState == strings.allStates || c.state == selectedState
                val matchesDept = selectedDepartment == strings.allDepartments || c.department == selectedDepartment
                val q = searchQuery.trim().lowercase()
                val matchesQuery = q.isEmpty() ||
                    c.title.lowercase().contains(q) ||
                    c.referenceCode.lowercase().contains(q) ||
                    c.department.lowercase().contains(q) ||
                    c.state.lowercase().contains(q) ||
                    c.companyName.lowercase().contains(q)
                matchesSector && matchesState && matchesDept && matchesQuery
            }
        }
    }

    val totalCount = allComplaints.size
    val inquiryCount = allComplaints.count {
        it.statusEnum == ComplaintStatus.INQUIRY_29H ||
            it.statusEnum == ComplaintStatus.IN_PROGRESS ||
            it.statusEnum == ComplaintStatus.ESCALATED
    }
    val resolvedCount = allComplaints.count {
        it.statusEnum == ComplaintStatus.RESOLVED || it.statusEnum == ComplaintStatus.VERIFIED
    }
    val verifiedRewardCount = allComplaints.count { it.rewardEligible }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_civic_hero)
    } else null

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
            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp)),
                ) {
                    AsyncImage(
                        model = R.drawable.img_civic_hero,
                        contentDescription = strings.heroTitle,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        CivicNavy.copy(alpha = 0.94f),
                                        CivicNavy.copy(alpha = 0.65f),
                                        Color.Transparent,
                                    )
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.76f)
                            .padding(16.dp),
                    ) {
                        Surface(
                            color = SaffronPrimary,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = strings.sla29hLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.heroTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.heroSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onNavigateToReport,
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_file_now_button"),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.fileNow)
                        }
                    }
                }
            }

            // 4-Stat Live Metrics Row
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StatTile(strings.totalComplaints, totalCount.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    StatTile(strings.inInquiry, inquiryCount.toString(), AmberWarning, Modifier.weight(1f))
                    StatTile(strings.resolved, resolvedCount.toString(), EmeraldVerified, Modifier.weight(1f))
                    StatTile(strings.rewardApproved, verifiedRewardCount.toString(), SaffronPrimary, Modifier.weight(1f))
                }
            }

            // Helpline + Video Connect Quick Bar
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.quickHelplineBanner,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = onOpenHelpline,
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("quick_helpline_call_btn"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = strings.helpline, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.callNow, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                            Surface(
                                onClick = onOpenVideoConnect,
                                shape = RoundedCornerShape(10.dp),
                                color = SaffronPrimary,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("quick_video_connect_btn"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                ) {
                                    Icon(Icons.Default.Videocam, contentDescription = strings.videoConnect, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Section header + search
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.publicDashboardTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchHint) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("public_search_input"),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedSector == null,
                                onClick = { selectedSector = null },
                                label = { Text(strings.allSectors) },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedSector == Sector.GOVERNMENT,
                                onClick = { selectedSector = Sector.GOVERNMENT },
                                label = { Text(strings.government) },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedSector == Sector.PRIVATE,
                                onClick = { selectedSector = Sector.PRIVATE },
                                label = { Text(strings.privateCompany) },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        DropdownSelectorField(
                            label = strings.stateLabel,
                            selectedValue = selectedState,
                            options = listOf(strings.allStates) + CivicDirectory.indianStatesAndUTs,
                            onSelected = { selectedState = it },
                            modifier = Modifier.weight(1f),
                        )
                        DropdownSelectorField(
                            label = strings.departmentLabel,
                            selectedValue = selectedDepartment,
                            options = listOf(strings.allDepartments) + CivicDirectory.allDepartments,
                            onSelected = { selectedDepartment = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // State handling
            when (complaintsState) {
                UiState.Loading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = complaintsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
                is UiState.Success -> {
                    if (filteredComplaints.isEmpty()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(28.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FilterListOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(40.dp),
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = strings.noComplaintsYet,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = strings.noComplaintsHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    if (searchQuery.isNotBlank() || selectedSector != null ||
                                        selectedState != strings.allStates || selectedDepartment != strings.allDepartments
                                    ) {
                                        TextButton(
                                            onClick = {
                                                searchQuery = ""
                                                selectedSector = null
                                                selectedState = strings.allStates
                                                selectedDepartment = strings.allDepartments
                                            },
                                        ) {
                                            Text("Clear Filters")
                                        }
                                    }
                                    Button(onClick = onNavigateToReport) {
                                        Text(strings.fileFirstComplaint)
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredComplaints, key = { it.id }) { complaint ->
                            ComplaintCard(
                                complaint = complaint,
                                onClick = { onComplaintClick(complaint) },
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
