package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.ScriptLineEntity
import com.example.data.local.ShotPanelEntity
import com.example.data.model.LightingMode
import com.example.data.model.LineKind
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOchre
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.ObsidianBg
import kotlin.math.roundToInt

/**
 * Renders a procedural MOCK illustration base plate, and composites dialogue bubbles,
 * SFX bursts, and narration boxes strictly as an overlay layer ON TOP (never burned in).
 */
@Composable
fun PanelArtworkView(
    shot: ShotPanelEntity,
    lines: List<ScriptLineEntity>,
    aspectRatioFloat: Float = 9f / 16f,
    isMock: Boolean = true,
    showOverlayBubbles: Boolean = true,
    subtitleBottomBoxMode: Boolean = false,
    kenBurnsScale: Float = 1f,
    kenBurnsTranslationX: Float = 0f,
    modifier: Modifier = Modifier
) {
    val accent = parseComposeHex(shot.accentHex, AntiqueGold)
    val paletteColors = shot.paletteOverrideHex.split("/").mapNotNull { part ->
        val trimmed = part.trim()
        if (trimmed.startsWith("#")) parseComposeHexOrNull(trimmed) else null
    }
    val topBg = paletteColors.getOrNull(0)
        ?: if (shot.lightingMode == LightingMode.DARK) Color(0xFF0E0F14) else Color(0xFF28221A)
    val bottomBg = paletteColors.getOrNull(1)?.copy(alpha = 0.28f)
        ?: if (shot.lightingMode == LightingMode.DARK) Color(0xFF1A161D) else Color(0xFF12100E)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatioFloat)
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianBg)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .clipToBounds()
    ) {
        val boxWidthPx = constraints.maxWidth.toFloat()
        val boxHeightPx = constraints.maxHeight.toFloat()

        // Base plate layer (scalable for Ken Burns motion, completely free of baked text)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = kenBurnsScale
                    scaleY = kenBurnsScale
                    translationX = kenBurnsTranslationX
                }
        ) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topBg, bottomBg, ObsidianBg)
                )
            )
            // Architectural / atmospheric geometry keyed to panel order
            val center = Offset(size.width * 0.5f, size.height * 0.42f)
            drawCircle(
                color = accent.copy(alpha = if (shot.lightingMode == LightingMode.LIGHT) 0.28f else 0.14f),
                radius = size.minDimension * 0.36f,
                center = center
            )
            drawCircle(
                color = accent.copy(alpha = 0.45f),
                radius = size.minDimension * 0.26f,
                center = center,
                style = Stroke(width = 2f)
            )
            // Silhouette ridge / gate motif
            val horizonY = size.height * 0.72f
            val path = Path().apply {
                moveTo(0f, size.height)
                lineTo(0f, horizonY)
                lineTo(size.width * 0.25f, horizonY - size.height * (0.08f + (shot.orderIndex % 3) * 0.04f))
                lineTo(size.width * 0.52f, horizonY - size.height * 0.14f)
                lineTo(size.width * 0.78f, horizonY - size.height * 0.06f)
                lineTo(size.width, horizonY)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path = path, color = Color(0xFF0A0A0D).copy(alpha = 0.85f))

            // Subtle frame rule lines
            drawLine(
                color = accent.copy(alpha = 0.25f),
                start = Offset(size.width * 0.08f, size.height * 0.06f),
                end = Offset(size.width * 0.92f, size.height * 0.06f),
                strokeWidth = 1.5f
            )
        }

        // Top metadata & explicit MOCK watermark badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusTag(
                text = if (isMock) "MOCK • #${shot.orderIndex}" else "#${shot.orderIndex}",
                fgColor = if (isMock) AmberOchre else BoneWhite,
                bgColor = if (isMock) AmberContainer.copy(alpha = 0.92f) else ObsidianBg.copy(alpha = 0.8f)
            )
            StatusTag(
                text = "${shot.sceneTag} • ${shot.lightingMode.label}",
                fgColor = BoneWhite,
                bgColor = ObsidianBg.copy(alpha = 0.82f),
                borderColor = accent.copy(alpha = 0.4f)
            )
        }

        // Overlay Layer: Dialogue Bubbles / SFX / Narration (NEVER burned into base image)
        if (showOverlayBubbles) {
            if (subtitleBottomBoxMode) {
                val combinedCaption = lines.joinToString(" ") { line ->
                    when (line.kind) {
                        LineKind.DIALOGUE -> "${line.speakerName}: ${line.text}"
                        else -> line.text
                    }
                }.ifBlank { shot.actionDescription }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = ObsidianBg.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = combinedCaption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BoneWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            } else {
                lines.forEach { line ->
                    val yOffsetPx = (line.bubbleY.coerceIn(0.18f, 0.80f) * boxHeightPx).roundToInt() - 42
                    val xBias = ((line.bubbleX.coerceIn(0.2f, 0.8f) - 0.5f) * boxWidthPx * 0.45f).roundToInt()
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset { IntOffset(xBias, yOffsetPx.coerceAtLeast(36)) }
                            .widthIn(max = 260.dp)
                            .padding(horizontal = 12.dp)
                    ) {
                        when (line.kind) {
                            LineKind.DIALOGUE -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFF3EFE7),
                                    border = BorderStroke(1.5.dp, ObsidianBg)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Text(
                                            text = line.speakerName.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF6B4F24),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = line.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF141418),
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            LineKind.NARRATION -> {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = ObsidianBg.copy(alpha = 0.9f),
                                    border = BorderStroke(1.dp, accent)
                                ) {
                                    Text(
                                        text = line.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = BoneWhite,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            LineKind.SFX -> {
                                Text(
                                    text = line.text,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .background(ObsidianBg.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun parseComposeHex(hex: String, fallback: Color): Color {
    return parseComposeHexOrNull(hex) ?: fallback
}

fun parseComposeHexOrNull(hex: String): Color? {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex.trim()))
    }.getOrNull()
}
