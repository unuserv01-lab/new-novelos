package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.EpisodeEntity
import com.example.data.local.ShotWithLines
import com.example.data.model.EpisodeStatus
import com.example.data.model.PipelineMode
import com.example.domain.ExportGenerator
import com.example.domain.GeneratedExportBundle
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionOverline
import com.example.ui.components.StatusTag
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOchre
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BronzeBorder
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRust
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageEmerald
import java.util.Locale

@Composable
fun ExportTab(
    episode: EpisodeEntity,
    shots: List<ShotWithLines>,
    bundle: GeneratedExportBundle?,
    isBusy: Boolean,
    onExport: () -> Unit,
    onJumpToApproval: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isApproved = episode.status == EpisodeStatus.APPROVED || episode.status == EpisodeStatus.EXPORTED
    val totalDuration = shots.sumOf { it.shot.durationSec }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            if (!isApproved) {
                EditorialCard(borderColor = CrimsonRust, containerColor = CrimsonContainer) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = CrimsonRust, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("EXPORT LOCKED — HUMAN APPROVAL REQUIRED", style = MaterialTheme.typography.labelLarge, color = BoneWhite)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "NovelOS refuses export without Rivalism pressing Approve at the Human Gate (status: ${episode.status.label}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = BoneWhite.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onJumpToApproval,
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("go_to_approval_from_export")
                    ) {
                        Text("Go to Human Approval Gate", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                EditorialCard(borderColor = BronzeBorder) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("EXPORT READY", style = MaterialTheme.typography.labelLarge, color = SageEmerald)
                        StatusTag("YOUTUBE SHORTS / GEMINI ECOSYSTEM", AntiqueGold, AmberContainer)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(episode.title, style = MaterialTheme.typography.headlineMedium, color = BoneWhite)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (episode.pipelineMode == PipelineMode.V1_MANHWA) {
                            "Outputs: Stitched Long PNG + Multi-page PDF (800x1600/panel) + manifest.json"
                        } else {
                            "Outputs: .srt subtitles + Ken Burns frame sheet + manifest.json (video_sha256 & total_duration_sec). Native .mp4 muxing requires host FFmpeg CLI."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedParchment
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusTag("DURATION: ${String.format(Locale.US, "%.1fs", totalDuration)}", BoneWhite, ObsidianBg)
                        StatusTag("UNITS: ${shots.size}", BoneWhite, ObsidianBg)
                    }
                    if (episode.lastArtifactSha256.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "SHA-256: ${episode.lastArtifactSha256}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AntiqueGold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        enabled = !isBusy,
                        onClick = onExport,
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("generate_export_bundle_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (bundle == null) "Generate Local Export Bundle" else "Regenerate Export Bundle",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (bundle != null && isApproved) {
            item {
                EditorialCard(borderColor = SageEmerald, containerColor = SageContainer) {
                    SectionOverline("Generated Files", "SHA-256 Verified")
                    Spacer(Modifier.height(6.dp))
                    Text(bundle.summaryNote, style = MaterialTheme.typography.bodySmall, color = BoneWhite)
                    Spacer(Modifier.height(6.dp))
                    Text("artifact_sha256: ${bundle.sha256}", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                    Text("total_duration_sec: ${"%.2f".format(bundle.totalDurationSec)}s", style = MaterialTheme.typography.labelSmall, color = BoneWhite)
                    Spacer(Modifier.height(12.dp))

                    val primaryLabel = if (episode.pipelineMode == PipelineMode.V1_MANHWA) "Share Long PNG" else "Share .SRT Subtitles"
                    val secondaryLabel = if (episode.pipelineMode == PipelineMode.V1_MANHWA) "Share PDF (800x1600)" else "Share Frame Sheet PNG"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = bundle.primaryMimeType
                                    putExtra(Intent.EXTRA_STREAM, bundle.primaryArtifactUri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, primaryLabel))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("share_primary_export")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(primaryLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        if (bundle.secondaryUri != null && bundle.secondaryMimeType != null) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = bundle.secondaryMimeType
                                        putExtra(Intent.EXTRA_STREAM, bundle.secondaryUri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, secondaryLabel))
                                },
                                border = BorderStroke(1.dp, BoneWhite),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("share_secondary_export")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = BoneWhite, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(secondaryLabel, color = BoneWhite, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_STREAM, bundle.manifestUri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share manifest.json"))
                        },
                        border = BorderStroke(1.dp, AntiqueGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("share_manifest_export")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share manifest.json", color = AntiqueGold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (episode.pipelineMode == PipelineMode.V2_VIDEO) {
            item {
                val srtPreview = ExportGenerator.buildSrtContent(shots)
                EditorialCard {
                    SectionOverline("Live .SRT Subtitle Preview", "Indonesian bottom_box")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = srtPreview,
                        style = MaterialTheme.typography.labelSmall,
                        color = BoneWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianBg)
                            .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    )
                }
            }
        }
    }
}
