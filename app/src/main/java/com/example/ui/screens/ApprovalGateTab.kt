package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.ShotWithLines
import com.example.data.model.CameraMotion
import com.example.data.model.EpisodeStatus
import com.example.data.model.PipelineMode
import com.example.ui.components.EditorialCard
import com.example.ui.components.EpisodeStatusChip
import com.example.ui.components.PanelArtworkView
import com.example.ui.components.SectionOverline
import com.example.ui.components.StatusTag
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOchre
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BronzeBorder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageEmerald
import com.example.ui.theme.SurfaceElevated
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun ApprovalGateTab(
    episode: EpisodeEntity,
    shots: List<ShotWithLines>,
    settings: NovelOsSettings,
    onApprove: (String) -> Unit,
    onRequestChanges: (String) -> Unit,
    onJumpToExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var reviewerNote by remember(episode.id) { mutableStateOf(episode.approvalNote) }
    var activeShotIdx by remember(episode.id) { mutableIntStateOf(0) }
    var isPlaying by remember(episode.id) { mutableStateOf(false) }

    LaunchedEffect(isPlaying, activeShotIdx, shots.size) {
        if (isPlaying && shots.isNotEmpty()) {
            val currentShot = shots.getOrNull(activeShotIdx)
            val waitMs = ((currentShot?.shot?.durationSec ?: 3.5) * 1000).toLong().coerceAtLeast(3000L)
            delay(waitMs)
            if (activeShotIdx < shots.lastIndex) {
                activeShotIdx++
            } else {
                isPlaying = false
                activeShotIdx = 0
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard(borderColor = BronzeBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("HUMAN FINAL APPROVAL GATE", style = MaterialTheme.typography.labelLarge, color = AntiqueGold)
                        Text(
                            "NovelOS never publishes or exports autonomously. Rivalism must review and approve.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedParchment
                        )
                    }
                    EpisodeStatusChip(episode.status)
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusTag(
                        text = String.format(Locale.US, "SPENT: $%.2f / $%.2f", episode.budgetSpentUsd, settings.budgetLimitUsd),
                        fgColor = SageEmerald,
                        bgColor = SageContainer
                    )
                    StatusTag("CONSISTENCY: UNPROVEN", AmberOchre, AmberContainer)
                }

                if (episode.knownFlawNote.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Disclosed Flaw: ${episode.knownFlawNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberOchre
                    )
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = reviewerNote,
                    onValueChange = { reviewerNote = it },
                    label = { Text("Rivalism Review Note / Revision Feedback") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onRequestChanges(reviewerNote) },
                        border = BorderStroke(1.dp, AmberOchre),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("request_changes_button")
                    ) {
                        Icon(Icons.Default.EditNote, contentDescription = null, tint = AmberOchre, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Changes", color = AmberOchre, style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = { onApprove(reviewerNote) },
                        colors = ButtonDefaults.buttonColors(containerColor = SageEmerald, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("approve_episode_button")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Approve", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }

                if (episode.status == EpisodeStatus.APPROVED || episode.status == EpisodeStatus.EXPORTED) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onJumpToExport,
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("proceed_to_export_button")
                    ) {
                        Text("Approved — Open Export Screen", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (episode.pipelineMode == PipelineMode.V2_VIDEO && shots.isNotEmpty()) {
            item {
                val activeItem = shots.getOrElse(activeShotIdx) { shots.first() }
                val targetScale = when (activeItem.shot.cameraMotion) {
                    CameraMotion.ZOOM_IN, CameraMotion.AI_VIDEO -> if (isPlaying) 1.12f else 1.0f
                    CameraMotion.ZOOM_OUT -> if (isPlaying) 1.0f else 1.10f
                    else -> 1.06f
                }
                val animScale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = tween(durationMillis = 2800, easing = LinearEasing),
                    label = "ken_burns_scale"
                )
                val targetPan = when (activeItem.shot.cameraMotion) {
                    CameraMotion.PAN_LEFT -> if (isPlaying) -24f else 12f
                    CameraMotion.PAN_RIGHT -> if (isPlaying) 24f else -12f
                    else -> 0f
                }
                val animPan by animateFloatAsState(
                    targetValue = targetPan,
                    animationSpec = tween(durationMillis = 2800, easing = LinearEasing),
                    label = "ken_burns_pan"
                )

                EditorialCard {
                    SectionOverline(
                        text = "v2 Ken Burns Preview Player (${episode.aspectRatio})",
                        trailing = "Shot ${activeShotIdx + 1}/${shots.size} • ${activeItem.shot.cameraMotion.label}"
                    )
                    Spacer(Modifier.height(8.dp))
                    if (activeItem.shot.requestedMotion.isAiPlaceholder) {
                        Text(
                            "AI video not implemented yet — falling back to zoom_in",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberOchre
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    PanelArtworkView(
                        shot = activeItem.shot,
                        lines = activeItem.lines,
                        aspectRatioFloat = if (episode.aspectRatio == "16:9") 16f / 9f else 9f / 16f,
                        isMock = true,
                        subtitleBottomBoxMode = true,
                        kenBurnsScale = animScale,
                        kenBurnsTranslationX = animPan
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (activeShotIdx + 1).toFloat() / shots.size.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth(),
                        color = AntiqueGold,
                        trackColor = SurfaceElevated
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TTS: ${settings.ttsProvider.label} (${settings.defaultIndonesianVoiceId})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedParchment,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { isPlaying = !isPlaying },
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ken_burns_play_pause")
                            ) {
                                Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (isPlaying) "Pause" else "Play")
                            }
                            OutlinedButton(
                                onClick = {
                                    activeShotIdx = (activeShotIdx + 1) % shots.size
                                },
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Next shot", tint = BoneWhite)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                SectionOverline("Full Vertical Manhwa Preview (${shots.size} Panels)", "9:16 • Overlay Bubbles")
            }
            items(shots, key = { it.shot.id }) { item ->
                PanelArtworkView(
                    shot = item.shot,
                    lines = item.lines,
                    aspectRatioFloat = 9f / 16f,
                    isMock = item.versions.all { it.isMock },
                    subtitleBottomBoxMode = false
                )
            }
        }
    }
}
