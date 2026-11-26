package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.EpisodeStatus
import com.example.ui.StatusBanner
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
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageEmerald
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    borderColor: Color = HairlineBorder,
    containerColor: Color = SurfaceDark,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatusTag(
    text: String,
    fgColor: Color,
    bgColor: Color,
    borderColor: Color = fgColor.copy(alpha = 0.45f),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fgColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun EpisodeStatusChip(status: EpisodeStatus, modifier: Modifier = Modifier) {
    val (fg, bg) = when (status) {
        EpisodeStatus.APPROVED, EpisodeStatus.EXPORTED -> SageEmerald to SageContainer
        EpisodeStatus.PAUSED_BUDGET -> CrimsonRust to CrimsonContainer
        EpisodeStatus.AWAITING_APPROVAL -> AntiqueGold to DeepBronze
        else -> MutedParchment to SurfaceElevated
    }
    val displayLabel = when (status) {
        EpisodeStatus.PREMISE -> "Premise"
        EpisodeStatus.SCRIPT -> "Script"
        EpisodeStatus.STORYBOARD -> "Storyboard"
        EpisodeStatus.RENDER -> "Rendering"
        EpisodeStatus.PAUSED_BUDGET -> "Paused (Budget)"
        EpisodeStatus.AWAITING_APPROVAL -> "Awaiting Approval"
        EpisodeStatus.APPROVED -> "Approved"
        EpisodeStatus.EXPORTED -> "Exported"
    }
    StatusTag(text = displayLabel, fgColor = fg, bgColor = bg, modifier = modifier)
}

@Composable
fun HonestLimitsPanel(
    initiallyExpanded: Boolean = false,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    EditorialCard(
        modifier = modifier.testTag("honest_limits_panel"),
        borderColor = AmberOchre.copy(alpha = 0.45f),
        containerColor = SurfaceDark
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = "Honest system limits",
                    tint = AmberOchre,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "HONEST LIMITS — NOT PRODUCTION-READY",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberOchre
                    )
                    Text(
                        text = "Disciplined foundation. Consistency unproven; live AI/TTS unverified.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedParchment
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse honest limits" else "Expand honest limits",
                tint = MutedParchment
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HonestLimitRow("Character Consistency", "UNPROVEN — Cast references are placeholder blocks; faces & outfits can drift between frames.")
                HonestLimitRow("Image Providers (Gemini / OpenRouter)", "NOT LIVE-VERIFIED — Mock-first default; opt-in keys are unverified against live billing.")
                HonestLimitRow("TTS Audio (Microsoft Edge TTS)", "NOT LIVE-VERIFIED — Offline prototype uses Mock Silent TTS with duration estimation.")
                HonestLimitRow("Real AI Video (Veo / Kling / Wan)", "NOT IMPLEMENTED — Disabled options. Motion uses Ken Burns zoom/pan fallback only.")
                HonestLimitRow("Ecosystem & Gate", "YouTube Shorts / Gemini tooling only. Human approval gate is mandatory before export.")
            }
        }
    }
}

@Composable
private fun HonestLimitRow(label: String, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(SurfaceElevated)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = AntiqueGold,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(14.dp)
        )
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = BoneWhite)
            Spacer(Modifier.height(2.dp))
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MutedParchment)
        }
    }
}

@Composable
fun StatusFeedbackBanner(
    banner: StatusBanner?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = banner != null, modifier = modifier) {
        if (banner != null) {
            val (fg, bg, icon) = when {
                banner.isError -> Triple(CrimsonRust, CrimsonContainer, Icons.Default.ErrorOutline)
                banner.isWarning -> Triple(AmberOchre, AmberContainer, Icons.Default.WarningAmber)
                else -> Triple(SageEmerald, SageContainer, Icons.Default.CheckCircle)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp),
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(banner.title, style = MaterialTheme.typography.labelLarge, color = BoneWhite)
                        Text(banner.detail, style = MaterialTheme.typography.bodySmall, color = BoneWhite.copy(alpha = 0.85f))
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss notification", tint = MutedParchment)
                    }
                }
            }
        }
    }
}

@Composable
fun SectionOverline(
    text: String,
    trailing: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = AntiqueGold
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall,
                color = MutedParchment
            )
        }
    }
}
