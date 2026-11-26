package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.EpisodeEntity
import com.example.data.local.NovelOsSettings
import com.example.data.local.ProjectWithCast
import com.example.data.model.NovelAgentRole
import com.example.data.model.PipelineMode
import com.example.data.model.ProjectType
import com.example.domain.PipelineDefinitions
import com.example.ui.StudioTab
import com.example.ui.components.EditorialCard
import com.example.ui.components.EpisodeStatusChip
import com.example.ui.components.HonestLimitsPanel
import com.example.ui.components.SectionOverline
import com.example.ui.components.StatusTag
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOchre
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BronzeBorder
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageEmerald
import com.example.ui.theme.SurfaceElevated
import java.util.Locale

@Composable
fun DashboardScreen(
    projectsWithCast: List<ProjectWithCast>,
    episodes: List<EpisodeEntity>,
    settings: NovelOsSettings,
    onOpenEpisode: (String, StudioTab) -> Unit,
    onCreateEpisode: (projectId: String, title: String, mode: PipelineMode, premise: String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectedNovel by remember { mutableStateOf<ProjectWithCast?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf<ProjectType?>(null) }

    val totalSpent = episodes.sumOf { it.budgetSpentUsd }

    val filteredProjects = remember(projectsWithCast, selectedFilter) {
        if (selectedFilter == null) projectsWithCast
        else projectsWithCast.filter { it.project.type == selectedFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Editorial Top Bar with 'NovelOS' title
        Surface(
            color = com.example.ui.theme.SurfaceDark,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_top_bar")
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "NovelOS",
                            style = MaterialTheme.typography.headlineLarge,
                            color = BoneWhite,
                            modifier = Modifier.testTag("dashboard_top_bar_title")
                        )
                        Text(
                            text = "Rivalism • Local Studio Prototype",
                            style = MaterialTheme.typography.labelSmall,
                            color = AntiqueGold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DeepBronze,
                        border = BorderStroke(1.dp, BronzeBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onOpenSettings)
                            .testTag("dashboard_budget_pill")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "BUDGET GUARD",
                                style = MaterialTheme.typography.labelSmall,
                                color = AntiqueGold
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "$%.2f / $%.2f",
                                    totalSpent,
                                    settings.budgetLimitUsd
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = BoneWhite
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(HairlineBorder)
                )
            }
        }

        // Editorial 'Production Status' Header
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "STUDIO OVERVIEW // MOCK-FIRST",
                style = MaterialTheme.typography.labelMedium,
                color = AntiqueGold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Production Status",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BoneWhite,
                    modifier = Modifier.testTag("production_status_header")
                )
                OutlinedButton(
                    onClick = { showCreateDialog = true },
                    border = BorderStroke(1.dp, AntiqueGold),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("new_episode_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Episode", color = AntiqueGold, style = MaterialTheme.typography.labelLarge)
                }
            }
            Text(
                text = "One premise in -> one human-approved episode out. Default budget $0.00.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedParchment
            )
        }

        // Scrollable LazyColumn of Project Cards
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("dashboard_project_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                HonestLimitsPanel(
                    initiallyExpanded = false,
                    modifier = Modifier.widthIn(max = 760.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionOverline(
                        text = "Projects (${filteredProjects.size})",
                        trailing = "${episodes.size} Active Episodes"
                    )

                    // Medium filter chips: All | Novels | Manhwa | Video
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text("All (${projectsWithCast.size})", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepBronze,
                                selectedLabelColor = AntiqueGold,
                                labelColor = MutedParchment
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == null,
                                borderColor = HairlineBorder,
                                selectedBorderColor = AntiqueGold
                            ),
                            modifier = Modifier.testTag("filter_all")
                        )
                        listOf(
                            ProjectType.NOVEL_V0 to "Novels",
                            ProjectType.MANHWA_V1 to "Manhwa",
                            ProjectType.VIDEO_V2 to "Video"
                        ).forEach { (type, label) ->
                            val count = projectsWithCast.count { it.project.type == type }
                            FilterChip(
                                selected = selectedFilter == type,
                                onClick = { selectedFilter = if (selectedFilter == type) null else type },
                                label = { Text("$label ($count)", style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepBronze,
                                    selectedLabelColor = AntiqueGold,
                                    labelColor = MutedParchment
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedFilter == type,
                                    borderColor = HairlineBorder,
                                    selectedBorderColor = AntiqueGold
                                ),
                                modifier = Modifier.testTag("filter_${type.name.lowercase()}")
                            )
                        }
                    }
                }
            }

        // Unified vertical scrollable list of Projects (Novels, Manhwa, Video)
        items(filteredProjects, key = { it.project.id }) { item ->
            val project = item.project
            val projectEpisodes = episodes.filter { it.projectId == project.id }
            val primaryEpisode = projectEpisodes.firstOrNull()

            if (project.type == ProjectType.NOVEL_V0 && primaryEpisode == null) {
                val formattedStatus = formatEditorialStatus(project.statusLabel)
                EditorialCard(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .clickable { inspectedNovel = item }
                        .testTag("project_card_${project.code}"),
                    borderColor = HairlineBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.AutoStories, contentDescription = "Novel project", tint = AntiqueGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("${project.code} • NOVEL (v0)", style = MaterialTheme.typography.labelLarge, color = AntiqueGold)
                        }
                        StatusTag(
                            text = formattedStatus,
                            fgColor = if (project.statusLabel.equals("PUBLISHING", ignoreCase = true)) SageEmerald else AntiqueGold,
                            bgColor = if (project.statusLabel.equals("PUBLISHING", ignoreCase = true)) SageContainer else DeepBronze
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(project.title, style = MaterialTheme.typography.headlineMedium, color = BoneWhite)
                    Spacer(Modifier.height(4.dp))
                    Text(project.premise, style = MaterialTheme.typography.bodySmall, color = MutedParchment)
                    Spacer(Modifier.height(10.dp))

                    // Writing Room 5-agent track summary
                    PipelineProgressStrip(
                        totalSteps = 5,
                        currentStepIndex = if (project.statusLabel.equals("PUBLISHING", ignoreCase = true)) 4 else 1
                    )

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusTag(
                            text = "${project.progressCurrent}/${project.progressTotal} CHAPTERS",
                            fgColor = BoneWhite,
                            bgColor = SurfaceElevated
                        )
                        StatusTag(
                            text = project.platform,
                            fgColor = MutedParchment,
                            bgColor = ObsidianBg
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "5 Writing Room Agents",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedParchment
                        )
                        TextButton(
                            onClick = { inspectedNovel = item },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Inspect Agents", color = AntiqueGold, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            } else {
                // Manhwa (v1) or Video (v2) project with its episode(s)
                projectEpisodes.forEach { ep ->
                    val steps = PipelineDefinitions.stepsFor(ep.pipelineMode)
                    val currentStepName = steps.getOrNull(ep.currentStepIndex)?.title ?: "Unknown"
                    val mediumLabel = if (project.type == ProjectType.MANHWA_V1) "MANHWA (v1)" else "VIDEO (v2)"
                    EditorialCard(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .clickable { onOpenEpisode(ep.id, StudioTab.PIPELINE) }
                            .testTag("episode_card_${ep.id}"),
                        borderColor = if (ep.pipelineMode == PipelineMode.V2_VIDEO) BronzeBorder else HairlineBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (ep.pipelineMode == PipelineMode.V1_MANHWA) Icons.Default.ViewCarousel else Icons.Default.Movie,
                                    contentDescription = mediumLabel,
                                    tint = AntiqueGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${project.code} • $mediumLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AntiqueGold
                                )
                            }
                            EpisodeStatusChip(ep.status)
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${project.title} — ${ep.title}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BoneWhite
                        )
                        Spacer(Modifier.height(6.dp))

                        PipelineProgressStrip(
                            totalSteps = steps.size,
                            currentStepIndex = ep.currentStepIndex,
                            isCompleted = ep.status == com.example.data.model.EpisodeStatus.EXPORTED
                        )
                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = steps.joinToString(" -> ") { step ->
                                if (step.index == ep.currentStepIndex) "[${step.title}]" else step.title.substringAfter(". ")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedParchment
                        )

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusTag(
                                text = if (ep.pipelineMode == PipelineMode.V1_MANHWA) "12 PANELS • 9:16" else "${ep.sceneCount} SCENES • ${ep.aspectRatio}",
                                fgColor = BoneWhite,
                                bgColor = SurfaceElevated
                            )
                            StatusTag(
                                text = String.format(Locale.US, "$%.2f", ep.budgetSpentUsd),
                                fgColor = SageEmerald,
                                bgColor = SageContainer
                            )
                            StatusTag(
                                text = "MOCK",
                                fgColor = AmberOchre,
                                bgColor = AmberContainer
                            )
                        }

                        if (ep.knownFlawNote.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = ep.knownFlawNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberOchre
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Gate: $currentStepName",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedParchment
                            )
                            Button(
                                onClick = { onOpenEpisode(ep.id, StudioTab.PIPELINE) },
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("open_studio_${ep.id}")
                            ) {
                                Text("Open Studio", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
        }
    }

    inspectedNovel?.let { novel ->
        AlertDialog(
            onDismissRequest = { inspectedNovel = null },
            containerColor = SurfaceElevated,
            title = {
                Column {
                    Text("${novel.project.code} — v0 Writing Room", style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                    Text(novel.project.title, style = MaterialTheme.typography.headlineMedium, color = BoneWhite)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Five specialist agents pass work sequentially; Rivalism holds final editorial authority.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedParchment
                    )
                    NovelAgentRole.entries.forEach { role ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(ObsidianBg)
                                .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            StatusTag("${role.order}", AntiqueGold, DeepBronze)
                            Column {
                                Text(role.title, style = MaterialTheme.typography.titleSmall, color = BoneWhite)
                                Text(role.responsibility, style = MaterialTheme.typography.bodySmall, color = MutedParchment)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectedNovel = null }) {
                    Text("Close", color = AntiqueGold)
                }
            }
        )
    }

    if (showCreateDialog) {
        NewEpisodeDialog(
            projects = projectsWithCast,
            onDismiss = { showCreateDialog = false },
            onCreate = { projId, title, mode, premise ->
                showCreateDialog = false
                onCreateEpisode(projId, title, mode, premise)
            }
        )
    }
}

@Composable
private fun NewEpisodeDialog(
    projects: List<ProjectWithCast>,
    onDismiss: () -> Unit,
    onCreate: (String, String, PipelineMode, String) -> Unit
) {
    val defaultProj = projects.firstOrNull()?.project?.id ?: ""
    var selectedProjectId by remember { mutableStateOf(defaultProj) }
    var title by remember { mutableStateOf("Episode Baru — Uji Pipeline") }
    var premise by remember { mutableStateOf("Kael menembus kabut Gerbang Besi untuk mencari kebenaran regresi.") }
    var mode by remember { mutableStateOf(PipelineMode.V1_MANHWA) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = {
            Text("Create New Episode", style = MaterialTheme.typography.headlineMedium, color = BoneWhite)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select Project", style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    projects.forEach { item ->
                        FilterChip(
                            selected = selectedProjectId == item.project.id,
                            onClick = { selectedProjectId = item.project.id },
                            label = { Text(item.project.code, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepBronze,
                                selectedLabelColor = AntiqueGold
                            )
                        )
                    }
                }

                Text("Pipeline Mode", style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PipelineMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepBronze,
                                selectedLabelColor = AntiqueGold
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Episode Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = premise,
                    onValueChange = { premise = it },
                    label = { Text("Opening Premise (Indonesian / English)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && selectedProjectId.isNotBlank()) {
                        onCreate(selectedProjectId, title.trim(), mode, premise.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg)
            ) {
                Text("Create at Step 1")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedParchment)
            }
        }
    )
}

@Composable
private fun PipelineProgressStrip(
    totalSteps: Int,
    currentStepIndex: Int,
    isCompleted: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (i in 0 until totalSteps.coerceAtLeast(1)) {
            val done = isCompleted || i < currentStepIndex
            val active = !isCompleted && i == currentStepIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        when {
                            done -> SageEmerald
                            active -> AntiqueGold
                            else -> HairlineBorder
                        }
                    )
            )
        }
    }
}

private fun formatEditorialStatus(raw: String): String {
    return raw.lowercase()
        .split("_", " ")
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            word.replaceFirstChar { it.uppercase() }
        }
}
