package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.local.ProjectEntity
import com.example.data.local.ScriptLineEntity
import com.example.data.local.ShotWithLines
import com.example.data.model.EpisodeStatus
import com.example.data.model.LineKind
import com.example.domain.ScriptValidator
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionOverline
import com.example.ui.components.StatusTag
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOchre
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRust
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageEmerald
import com.example.ui.theme.SurfaceElevated

@Composable
fun ScriptEditorTab(
    episode: EpisodeEntity,
    project: ProjectEntity,
    cast: List<CharacterEntity>,
    shots: List<ShotWithLines>,
    validationErrors: List<String>,
    onUpdateLine: (ScriptLineEntity) -> Unit,
    onAddLine: (String, LineKind, String, String, String) -> Unit,
    onValidate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingLine by remember { mutableStateOf<ScriptLineEntity?>(null) }
    var addingToShotId by remember { mutableStateOf<String?>(null) }

    val castNames = remember(cast) { cast.map { it.name } + listOf("Narrator", "SFX") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialCard(
                borderColor = if (episode.status == EpisodeStatus.APPROVED || episode.status == EpisodeStatus.EXPORTED) AmberOchre else HairlineBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SCRIPT VALIDATION RULES", style = MaterialTheme.typography.labelLarge, color = AntiqueGold)
                        Text(
                            "• Max 400 chars per line  • Unknown speaker/location blocks render\n" +
                                "• Registered cast: ${cast.joinToString(", ") { it.name }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedParchment
                        )
                    }
                    OutlinedButton(
                        onClick = onValidate,
                        border = BorderStroke(1.dp, AntiqueGold),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("validate_script_button")
                    ) {
                        Icon(Icons.Default.Rule, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Validate", color = AntiqueGold, style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (episode.status == EpisodeStatus.APPROVED || episode.status == EpisodeStatus.EXPORTED) {
                    Spacer(Modifier.height(8.dp))
                    StatusTag(
                        text = "WARNING: EDITING REVOKES HUMAN APPROVAL",
                        fgColor = AmberOchre,
                        bgColor = AmberContainer
                    )
                }
            }
        }

        if (validationErrors.isNotEmpty()) {
            item {
                EditorialCard(borderColor = CrimsonRust, containerColor = CrimsonContainer) {
                    Text("VALIDATION FAILURES (${validationErrors.size})", style = MaterialTheme.typography.labelLarge, color = BoneWhite)
                    Spacer(Modifier.height(6.dp))
                    validationErrors.forEach { msg ->
                        Text("• $msg", style = MaterialTheme.typography.bodySmall, color = BoneWhite)
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(SageContainer)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = SageEmerald, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Known locations: ${project.worldLocationsCsv}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BoneWhite
                    )
                }
            }
        }

        item {
            SectionOverline("Script Units (${shots.size})", "Tap any line to edit")
        }

        items(shots, key = { it.shot.id }) { item ->
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Unit #${item.shot.orderIndex} — ${item.shot.sceneTag}",
                        style = MaterialTheme.typography.titleMedium,
                        color = AntiqueGold
                    )
                    OutlinedButton(
                        onClick = { addingToShotId = item.shot.id },
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = BoneWhite, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Line", color = BoneWhite, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(Modifier.height(8.dp))
                item.lines.sortedBy { it.orderIndex }.forEach { line ->
                    val charCount = line.text.length
                    val overLimit = charCount > ScriptValidator.MAX_LINE_CHARS
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianBg)
                            .border(1.dp, if (overLimit) CrimsonRust else HairlineBorder, RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusTag(line.kind.label, AntiqueGold, DeepBronze)
                                Text(line.speakerName, style = MaterialTheme.typography.labelLarge, color = BoneWhite)
                                Text("(${line.emotionTone})", style = MaterialTheme.typography.labelSmall, color = MutedParchment)
                            }
                            TextButton(onClick = { editingLine = line }) {
                                Text("Edit", color = AntiqueGold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Text(line.text, style = MaterialTheme.typography.bodyMedium, color = BoneWhite)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "$charCount / ${ScriptValidator.MAX_LINE_CHARS} chars",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (overLimit) CrimsonRust else MutedParchment
                        )
                    }
                }
            }
        }
    }

    editingLine?.let { line ->
        LineEditDialog(
            initialKind = line.kind,
            initialSpeaker = line.speakerName,
            initialTone = line.emotionTone,
            initialText = line.text,
            castOptions = castNames,
            title = "Edit Line (${line.kind.label})",
            onDismiss = { editingLine = null },
            onSave = { kind, speaker, tone, text ->
                onUpdateLine(line.copy(kind = kind, speakerName = speaker, emotionTone = tone, text = text))
                editingLine = null
            }
        )
    }

    addingToShotId?.let { shotId ->
        LineEditDialog(
            initialKind = LineKind.DIALOGUE,
            initialSpeaker = cast.firstOrNull()?.name ?: "Narrator",
            initialTone = "dramatic",
            initialText = "",
            castOptions = castNames,
            title = "Add New Script Line",
            onDismiss = { addingToShotId = null },
            onSave = { kind, speaker, tone, text ->
                onAddLine(shotId, kind, speaker, tone, text)
                addingToShotId = null
            }
        )
    }
}

@Composable
private fun LineEditDialog(
    initialKind: LineKind,
    initialSpeaker: String,
    initialTone: String,
    initialText: String,
    castOptions: List<String>,
    title: String,
    onDismiss: () -> Unit,
    onSave: (LineKind, String, String, String) -> Unit
) {
    var kind by remember { mutableStateOf(initialKind) }
    var speaker by remember { mutableStateOf(initialSpeaker) }
    var tone by remember { mutableStateOf(initialTone) }
    var text by remember { mutableStateOf(initialText) }
    val overLimit = text.length > ScriptValidator.MAX_LINE_CHARS

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text(title, style = MaterialTheme.typography.headlineMedium, color = BoneWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LineKind.entries.forEach { k ->
                        FilterChip(
                            selected = kind == k,
                            onClick = { kind = k },
                            label = { Text(k.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepBronze, selectedLabelColor = AntiqueGold)
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    castOptions.forEach { option ->
                        FilterChip(
                            selected = speaker.equals(option, ignoreCase = true),
                            onClick = { speaker = option },
                            label = { Text(option, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepBronze, selectedLabelColor = AntiqueGold)
                        )
                    }
                }
                OutlinedTextField(
                    value = speaker,
                    onValueChange = { speaker = it },
                    label = { Text("Speaker (unknown speaker triggers validation block)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tone,
                    onValueChange = { tone = it },
                    label = { Text("emotion_tone (for TTS)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Text (${text.length}/${ScriptValidator.MAX_LINE_CHARS})") },
                    isError = overLimit,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                if (overLimit) {
                    Text(
                        "Rejected: exceeds 400 characters.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonRust
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !overLimit && text.isNotBlank(),
                onClick = { onSave(kind, speaker.trim(), tone.trim(), text) },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg)
            ) {
                Text("Save Line", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedParchment) }
        }
    )
}
