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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.EpisodeEntity
import com.example.data.local.ShotPanelEntity
import com.example.data.local.ShotWithLines
import com.example.data.model.CameraMotion
import com.example.data.model.PipelineMode
import com.example.data.model.TransitionType
import com.example.data.model.VideoProviderOption
import com.example.domain.ScriptValidator
import com.example.ui.components.EditorialCard
import com.example.ui.components.PanelArtworkView
import com.example.ui.components.SectionOverline
import com.example.ui.components.StatusTag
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
fun StoryboardTab(
    episode: EpisodeEntity,
    shots: List<ShotWithLines>,
    onUpdateStoryboard: (ShotPanelEntity, CameraMotion, TransitionType, Double) -> Unit,
    onUpdateAspectRatio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalDuration = shots.sumOf { it.shot.durationSec }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard {
                SectionOverline(
                    text = "Storyboard Framing & Animation Rule",
                    trailing = "Total: ${"%.1f".format(totalDuration)}s"
                )
                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Ken Burns zoom/pan is a still-frame fallback, NOT real AI video. Real animation requires motion inside the picture.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberOchre
                )
                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("9:16" to "9:16 Shorts (720x1280 / 800x1600)", "16:9" to "16:9 Master (1280x720)").forEach { (ratio, label) ->
                        FilterChip(
                            selected = episode.aspectRatio == ratio,
                            onClick = { onUpdateAspectRatio(ratio) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepBronze,
                                selectedLabelColor = AntiqueGold
                            ),
                            modifier = Modifier.testTag("aspect_ratio_$ratio")
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Real AI Video Engines (Separate Render Path Required):", style = MaterialTheme.typography.labelSmall, color = MutedParchment)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VideoProviderOption.entries.filter { !it.enabled }.forEach { disabled ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = MutedParchment, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(disabled.label, style = MaterialTheme.typography.labelSmall, color = MutedParchment.copy(alpha = 0.65f))
                            }
                        }
                    }
                }
            }
        }

        items(shots, key = { it.shot.id }) { item ->
            val shot = item.shot
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Shot #${shot.orderIndex} • Scene ${shot.sceneNumber} (${shot.sceneTag})",
                        style = MaterialTheme.typography.titleMedium,
                        color = BoneWhite
                    )
                    StatusTag("${"%.1f".format(shot.durationSec)}s • bottom_box", AntiqueGold, DeepBronze)
                }

                if (shot.requestedMotion.isAiPlaceholder) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(AmberContainer)
                            .border(1.dp, AmberOchre.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = AmberOchre, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "AI video not implemented yet — falling back to zoom_in",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberOchre
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                PanelArtworkView(
                    shot = shot,
                    lines = item.lines,
                    aspectRatioFloat = if (episode.aspectRatio == "16:9") 16f / 9f else 9f / 16f,
                    isMock = true,
                    subtitleBottomBoxMode = episode.pipelineMode == PipelineMode.V2_VIDEO
                )

                Spacer(Modifier.height(10.dp))
                Text("Camera Motion (requested: ${shot.requestedMotion.label})", style = MaterialTheme.typography.labelSmall, color = MutedParchment)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CameraMotion.entries.forEach { motion ->
                        FilterChip(
                            selected = shot.requestedMotion == motion,
                            onClick = { onUpdateStoryboard(shot, motion, shot.transition, shot.durationSec) },
                            label = { Text(motion.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (motion.isAiPlaceholder) AmberContainer else DeepBronze,
                                selectedLabelColor = if (motion.isAiPlaceholder) AmberOchre else AntiqueGold
                            ),
                            modifier = Modifier.testTag("motion_${shot.orderIndex}_${motion.label}")
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text("Transition", style = MaterialTheme.typography.labelSmall, color = MutedParchment)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TransitionType.entries.forEach { tr ->
                        FilterChip(
                            selected = shot.transition == tr,
                            onClick = { onUpdateStoryboard(shot, shot.requestedMotion, tr, shot.durationSec) },
                            label = { Text(tr.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepBronze,
                                selectedLabelColor = AntiqueGold
                            )
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Duration (min ${ScriptValidator.MIN_SHOT_DURATION_SEC}s):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedParchment
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val next = (shot.durationSec - 0.5).coerceAtLeast(ScriptValidator.MIN_SHOT_DURATION_SEC)
                                onUpdateStoryboard(shot, shot.requestedMotion, shot.transition, next)
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("-0.5s", color = BoneWhite) }
                        OutlinedButton(
                            onClick = {
                                val next = (shot.durationSec + 0.5).coerceAtMost(12.0)
                                onUpdateStoryboard(shot, shot.requestedMotion, shot.transition, next)
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("+0.5s", color = AntiqueGold) }
                    }
                }
            }
        }
    }
}
