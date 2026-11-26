package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.WarningAmber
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
import com.example.data.local.ProjectWithCast
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionOverline
import com.example.ui.components.StatusTag
import com.example.ui.components.parseComposeHex
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOchre
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceElevated

@Composable
fun CastBibleScreen(
    projectsWithCast: List<ProjectWithCast>,
    selectedProjectId: String,
    onSelectProject: (String) -> Unit,
    onAddCharacter: (projectId: String, name: String, role: String, voiceId: String, block: String) -> Unit,
    onAddLocation: (projectId: String, location: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = projectsWithCast.find { it.project.id == selectedProjectId } ?: projectsWithCast.firstOrNull()
    var showAddCastDialog by remember { mutableStateOf(false) }
    var showAddLocDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("CHARACTER & WORLD BIBLE", style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                Text("Cast Registry", style = MaterialTheme.typography.headlineLarge, color = BoneWhite)
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                projectsWithCast.forEach { item ->
                    FilterChip(
                        selected = active?.project?.id == item.project.id,
                        onClick = { onSelectProject(item.project.id) },
                        label = { Text("${item.project.code} (${item.project.title})", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepBronze,
                            selectedLabelColor = AntiqueGold
                        ),
                        modifier = Modifier.testTag("bible_project_${item.project.code}")
                    )
                }
            }
        }

        item {
            EditorialCard(borderColor = AmberOchre.copy(alpha = 0.6f), containerColor = AmberContainer) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = AmberOchre, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("CONSISTENCY: UNPROVEN", style = MaterialTheme.typography.labelLarge, color = AmberOchre)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "NovelOS stores reference placeholders, prompt blocks, and a QC step — but character consistency across frames is NOT solved or proven.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BoneWhite.copy(alpha = 0.9f)
                )
            }
        }

        if (active != null) {
            item {
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Registered World Locations", style = MaterialTheme.typography.titleMedium, color = BoneWhite)
                        }
                        OutlinedButton(
                            onClick = { showAddLocDialog = true },
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Location", color = AntiqueGold, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val locs = active.project.worldLocationsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        locs.forEach { loc ->
                            StatusTag(loc, BoneWhite, SurfaceElevated)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionOverline("Cast (${active.characters.size})", modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { showAddCastDialog = true },
                        border = BorderStroke(1.dp, AntiqueGold),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_character_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Cast", color = AntiqueGold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (active.characters.isEmpty()) {
                item {
                    EditorialCard {
                        Text(
                            "No cast registered for ${active.project.title} yet. Add a character to allow dialogue validation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedParchment
                        )
                    }
                }
            } else {
                items(active.characters, key = { it.id }) { char ->
                    val swatch = parseComposeHex(char.paletteHex, AntiqueGold)
                    EditorialCard(modifier = Modifier.testTag("character_card_${char.name}")) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Placeholder Reference Box
                            Box(
                                modifier = Modifier
                                    .size(width = 76.dp, height = 96.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ObsidianBg)
                                    .border(1.dp, swatch.copy(alpha = 0.6f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(6.dp)) {
                                    Icon(Icons.Default.PersonOutline, contentDescription = "Reference placeholder", tint = swatch, modifier = Modifier.size(28.dp))
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "REF BOX",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedParchment
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(char.name, style = MaterialTheme.typography.headlineMedium, color = BoneWhite)
                                    StatusTag(char.consistencyStatus, AmberOchre, AmberContainer)
                                }
                                Text(char.role, style = MaterialTheme.typography.bodySmall, color = AntiqueGold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = MutedParchment, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("TTS voice_id: ${char.voiceId}", style = MaterialTheme.typography.labelMedium, color = BoneWhite)
                                }
                                Text(
                                    text = "Prompt Block: ${char.consistencyPromptBlock}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedParchment
                                )
                                Text(
                                    text = "Ref: ${char.referencePlaceholderLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedParchment.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCastDialog && active != null) {
        var name by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("Supporting Character") }
        var voiceId by remember { mutableStateOf("id-ID-ArdiNeural") }
        var block by remember { mutableStateOf("Dark cloak, bronze insignia, steady expression.") }

        AlertDialog(
            onDismissRequest = { showAddCastDialog = false },
            containerColor = SurfaceElevated,
            title = { Text("Add Cast Member", color = BoneWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = voiceId, onValueChange = { voiceId = it }, label = { Text("TTS voice_id") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = block, onValueChange = { block = it }, label = { Text("Consistency Prompt Block") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onAddCharacter(active.project.id, name, role, voiceId, block)
                        showAddCastDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg)
                ) { Text("Add Cast", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddCastDialog = false }) { Text("Cancel", color = MutedParchment) }
            }
        )
    }

    if (showAddLocDialog && active != null) {
        var location by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddLocDialog = false },
            containerColor = SurfaceElevated,
            title = { Text("Register World Location", color = BoneWhite) },
            text = {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location Name (e.g., Kastil Utara)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = location.isNotBlank(),
                    onClick = {
                        onAddLocation(active.project.id, location)
                        showAddLocDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg)
                ) { Text("Register", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddLocDialog = false }) { Text("Cancel", color = MutedParchment) }
            }
        )
    }
}
