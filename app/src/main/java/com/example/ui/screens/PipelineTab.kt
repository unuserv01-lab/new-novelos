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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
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
import com.example.data.local.CharacterEntity
import com.example.data.local.EpisodeEntity
import com.example.data.local.NovelOsSettings
import com.example.data.local.ProjectEntity
import com.example.data.local.ShotPanelEntity
import com.example.data.local.ShotWithLines
import com.example.data.model.EpisodeStatus
import com.example.data.model.LightingMode
import com.example.domain.B2PromptOutput
import com.example.domain.PipelineDefinitions
import com.example.ui.StudioTab
import com.example.ui.components.EditorialCard
import com.example.ui.components.PanelArtworkView
import com.example.ui.components.SectionOverline
import com.example.ui.components.StatusTag
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOchre
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BronzeBorder
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRust
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageEmerald
import com.example.ui.theme.SurfaceElevated
import java.util.Locale

@Composable
fun PipelineTab(
    episode: EpisodeEntity,
    project: ProjectEntity,
    cast: List<CharacterEntity>,
    shots: List<ShotWithLines>,
    settings: NovelOsSettings,
    validationErrors: List<String>,
    b2PromptOutput: B2PromptOutput?,
    isBusy: Boolean,
    onRunNextStep: () -> Unit,
    onResetPipeline: () -> Unit,
    onRegenerateShot: (String) -> Unit,
    onUpdatePalette: (ShotPanelEntity, String, String) -> Unit,
    onBuildB2Preview: (String, String, LightingMode, String, String, String) -> Unit,
    onJumpToTab: (StudioTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val steps = PipelineDefinitions.stepsFor(episode.pipelineMode)
    val currentStep = steps.getOrNull(episode.currentStepIndex)

    var showB2Workbench by remember { mutableStateOf(false) }
    var historyShot by remember { mutableStateOf<ShotWithLines?>(null) }
    var paletteShot by remember { mutableStateOf<ShotPanelEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sequential Pipeline Step Tracker
        item {
            EditorialCard(borderColor = BronzeBorder) {
                SectionOverline(
                    text = "Sequential Pipeline (${steps.size} Gates)",
                    trailing = String.format(Locale.US, "Spent $%.2f / $%.2f", episode.budgetSpentUsd, settings.budgetLimitUsd)
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    steps.forEach { step ->
                        val completed = step.index < episode.currentStepIndex || episode.status == EpisodeStatus.EXPORTED
                        val active = step.index == episode.currentStepIndex && episode.status != EpisodeStatus.EXPORTED
                        val bg = when {
                            completed -> SageContainer
                            active -> DeepBronze
                            else -> SurfaceElevated
                        }
                        val fg = when {
                            completed -> SageEmerald
                            active -> AntiqueGold
                            else -> MutedParchment
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = bg,
                            border = BorderStroke(1.dp, fg.copy(alpha = if (active) 0.9f else 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (completed) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SageEmerald, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(step.title, style = MaterialTheme.typography.labelLarge, color = fg)
                                }
                                Text(step.subtitle, style = MaterialTheme.typography.labelSmall, color = MutedParchment)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val actionLabel = when {
                        episode.status == EpisodeStatus.PAUSED_BUDGET -> "Resume Step"
                        currentStep?.isHumanGate == true && episode.status != EpisodeStatus.APPROVED -> "Open Approval Gate"
                        currentStep?.isExportGate == true -> "Open Export"
                        else -> "Run Next Step"
                    }
                    Button(
                        enabled = !isBusy,
                        onClick = {
                            when {
                                currentStep?.isHumanGate == true && episode.status != EpisodeStatus.APPROVED -> onJumpToTab(StudioTab.APPROVAL)
                                currentStep?.isExportGate == true -> onJumpToTab(StudioTab.EXPORT)
                                else -> onRunNextStep()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("run_next_step_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(actionLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onResetPipeline,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("rewind_pipeline_button")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Rewind to Script", tint = BoneWhite, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Rewind", color = BoneWhite, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Validation Errors Banner if Script/Cast/Location failed before render
        if (validationErrors.isNotEmpty()) {
            item {
                EditorialCard(borderColor = CrimsonRust, containerColor = CrimsonContainer) {
                    Text(
                        text = "PRE-RENDER VALIDATION FAILED (ZERO SPEND)",
                        style = MaterialTheme.typography.labelLarge,
                        color = BoneWhite
                    )
                    Spacer(Modifier.height(6.dp))
                    validationErrors.forEach { err ->
                        Text("• $err", style = MaterialTheme.typography.bodySmall, color = BoneWhite)
                    }
                }
            }
        }

        // Consistency Warning + B-2 Illustrator Tool Toggle
        item {
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusTag("CONSISTENCY: UNPROVEN", AmberOchre, AmberContainer)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Bubbles & SFX are drawn as an overlay layer — never burned into base art.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedParchment
                        )
                    }
                    OutlinedButton(
                        onClick = { showB2Workbench = !showB2Workbench },
                        border = BorderStroke(1.dp, AntiqueGold),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("toggle_b2_illustrator")
                    ) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("B-2 Tool", color = AntiqueGold, style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (showB2Workbench) {
                    Spacer(Modifier.height(12.dp))
                    B2IllustratorWorkbench(
                        project = project,
                        b2PromptOutput = b2PromptOutput,
                        onGenerate = onBuildB2Preview
                    )
                }
            }
        }

        item {
            SectionOverline(
                text = "Units (${shots.size} ${if (episode.pipelineMode.name.contains("MANHWA")) "Panels" else "Shots"})",
                trailing = "Max Regen: ${settings.maxRegenAttempts} • Versions Immutable"
            )
        }

        items(shots, key = { it.shot.id }) { item ->
            val shot = item.shot
            EditorialCard(modifier = Modifier.testTag("unit_card_${shot.orderIndex}")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.width(104.dp)) {
                        PanelArtworkView(
                            shot = shot,
                            lines = item.lines,
                            aspectRatioFloat = if (episode.aspectRatio == "16:9") 16f / 9f else 9f / 16f,
                            isMock = item.versions.all { it.isMock },
                            subtitleBottomBoxMode = episode.pipelineMode.name.contains("VIDEO")
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${shot.orderIndex} • ${shot.sceneTag}",
                                style = MaterialTheme.typography.titleMedium,
                                color = BoneWhite
                            )
                            StatusTag(
                                text = shot.qcVerdict.label,
                                fgColor = if (shot.qcVerdict.label.contains("PASS")) SageEmerald else AmberOchre,
                                bgColor = if (shot.qcVerdict.label.contains("PASS")) SageContainer else AmberContainer
                            )
                        }
                        Text(shot.actionDescription, style = MaterialTheme.typography.bodySmall, color = MutedParchment)
                        Text(
                            text = "Mode: ${shot.characterMode} | Light: ${shot.lightingMode.label} | Palette: ${shot.paletteOverrideHex}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AntiqueGold
                        )
                        val bubbleInfo = item.lines.joinToString(" | ") {
                            "${it.kind.label}(${"%.2f".format(it.bubbleX)},${"%.2f".format(it.bubbleY)})"
                        }.ifBlank { "No overlay lines" }
                        Text(
                            text = "Overlays: $bubbleInfo",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedParchment
                        )
                        Text(
                            text = "Prompt: ${shot.generatedPrompt.ifBlank { "Pending storyboard/render" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BoneWhite.copy(alpha = 0.78f),
                            maxLines = 3
                        )
                        Text(
                            text = "Attempts: ${shot.renderAttempts}/${settings.maxRegenAttempts} • Versions kept: ${item.versions.size} • Cost: $${"%.2f".format(item.versions.sumOf { it.estimatedCostUsd })}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedParchment
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { paletteShot = shot },
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Palette", color = BoneWhite, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { historyShot = item },
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = BoneWhite, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("v(${item.versions.size})", color = BoneWhite, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        enabled = !isBusy && shot.renderAttempts < settings.maxRegenAttempts,
                        onClick = { onRegenerateShot(shot.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBronze, contentColor = AntiqueGold),
                        border = BorderStroke(1.dp, BronzeBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("regen_shot_${shot.orderIndex}")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Regen", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    historyShot?.let { item ->
        AlertDialog(
            onDismissRequest = { historyShot = null },
            containerColor = SurfaceElevated,
            title = {
                Text("Immutable Asset History — #${item.shot.orderIndex}", style = MaterialTheme.typography.headlineMedium, color = BoneWhite)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Old versions are never deleted.", style = MaterialTheme.typography.bodySmall, color = AntiqueGold)
                    if (item.versions.isEmpty()) {
                        Text("No versions rendered yet.", style = MaterialTheme.typography.bodySmall, color = MutedParchment)
                    } else {
                        item.versions.sortedByDescending { it.versionNumber }.forEach { v ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ObsidianBg)
                                    .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    "v${v.versionNumber} • ${v.providerUsed} • $${"%.2f".format(v.estimatedCostUsd)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BoneWhite
                                )
                                Text("Palette: ${v.paletteHex}", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                                Text(v.qcNotes, style = MaterialTheme.typography.bodySmall, color = MutedParchment)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { historyShot = null }) {
                    Text("Close", color = AntiqueGold)
                }
            }
        )
    }

    paletteShot?.let { shot ->
        PaletteOverrideDialog(
            shot = shot,
            onDismiss = { paletteShot = null },
            onSave = { palette, accent ->
                onUpdatePalette(shot, palette, accent)
                paletteShot = null
            }
        )
    }
}

@Composable
private fun B2IllustratorWorkbench(
    project: ProjectEntity,
    b2PromptOutput: B2PromptOutput?,
    onGenerate: (String, String, LightingMode, String, String, String) -> Unit
) {
    val defaultLoc = project.worldLocationsCsv.split(",").firstOrNull()?.trim().orEmpty().ifEmpty { "Gerbang Besi" }
    var sceneTag by remember { mutableStateOf(defaultLoc) }
    var action by remember { mutableStateOf("Kael berdiri di gerbang batu dengan pedang memantulkan bara emas.") }
    var lighting by remember { mutableStateOf(LightingMode.DARK) }
    var accentHex by remember { mutableStateOf("#C7A46A") }
    var charMode by remember { mutableStateOf("SOLO_KAEL") }
    var paletteOverride by remember { mutableStateOf("#141318 / #C7A46A") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianBg)
            .border(1.dp, BronzeBorder, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("B-2 ILLUSTRATOR WORKBENCH", style = MaterialTheme.typography.labelLarge, color = AntiqueGold)
        Text(
            "Outputs detailed prompts only unless a live image provider is connected in Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedParchment
        )
        OutlinedTextField(value = sceneTag, onValueChange = { sceneTag = it }, label = { Text("Scene Tag") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = action, onValueChange = { action = it }, label = { Text("Action") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LightingMode.entries.forEach { mode ->
                FilterChip(
                    selected = lighting == mode,
                    onClick = { lighting = mode },
                    label = { Text(mode.label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepBronze, selectedLabelColor = AntiqueGold)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = accentHex, onValueChange = { accentHex = it }, label = { Text("Accent") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = charMode, onValueChange = { charMode = it }, label = { Text("Char Mode") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = paletteOverride, onValueChange = { paletteOverride = it }, label = { Text("Per-Scene Palette Override") }, singleLine = true, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = { onGenerate(sceneTag, action, lighting, accentHex, charMode, paletteOverride) },
            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("generate_b2_prompt_button")
        ) {
            Text("Generate B-2 Illustration Prompt", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }

        if (b2PromptOutput != null) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(b2PromptOutput.consistencyWarning, style = MaterialTheme.typography.labelSmall, color = AmberOchre)
                    Text(b2PromptOutput.fullPrompt, style = MaterialTheme.typography.labelSmall, color = BoneWhite)
                }
            }
        }
    }
}

@Composable
private fun PaletteOverrideDialog(
    shot: ShotPanelEntity,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val presets = listOf(
        "#141318 / #C7A46A" to "#C7A46A",
        "#191113 / #9E4743" to "#9E4743",
        "#11171C / #6D8F9E" to "#6D8F9E",
        "#1B1810 / #E3A857" to "#E3A857"
    )
    var palette by remember { mutableStateOf(shot.paletteOverrideHex) }
    var accent by remember { mutableStateOf(shot.accentHex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text("Per-Scene Palette Override (#${shot.orderIndex})", color = BoneWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Overrides global style bible for this scene.", style = MaterialTheme.typography.bodySmall, color = MutedParchment)
                presets.forEach { (p, a) ->
                    FilterChip(
                        selected = palette == p,
                        onClick = { palette = p; accent = a },
                        label = { Text("$p (accent $a)", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepBronze, selectedLabelColor = AntiqueGold)
                    )
                }
                OutlinedTextField(value = palette, onValueChange = { palette = it }, label = { Text("Custom Palette") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = accent, onValueChange = { accent = it }, label = { Text("Accent Hex") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(palette, accent) },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg)
            ) {
                Text("Save Override")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedParchment) }
        }
    )
}
