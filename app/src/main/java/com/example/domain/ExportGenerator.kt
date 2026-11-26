package com.example.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.local.EpisodeEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.ShotWithLines
import com.example.data.model.LightingMode
import com.example.data.model.LineKind
import com.example.data.model.PipelineMode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale

data class GeneratedExportBundle(
    val primaryArtifactFile: File,
    val primaryArtifactUri: Uri,
    val primaryMimeType: String,
    val secondaryFile: File?,
    val secondaryUri: Uri?,
    val secondaryMimeType: String?,
    val manifestFile: File,
    val manifestUri: Uri,
    val sha256: String,
    val totalDurationSec: Double,
    val summaryNote: String
)

object ExportGenerator {

    fun generateV1ManhwaBundle(
        context: Context,
        project: ProjectEntity,
        episode: EpisodeEntity,
        shots: List<ShotWithLines>
    ): GeneratedExportBundle {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeBase = episode.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")

        // 1. Multi-page PDF at full logical 800x1600 per panel (memory safe page-by-page)
        val pdfFile = File(exportDir, "${safeBase}_manhwa.pdf")
        val pdfDocument = PdfDocument()
        shots.forEachIndexed { index, item ->
            val pageInfo = PdfDocument.PageInfo.Builder(800, 1600, index + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            drawManhwaPanelToCanvas(page.canvas, 800f, 1600f, item)
            pdfDocument.finishPage(page)
        }
        FileOutputStream(pdfFile).use { pdfDocument.writeTo(it) }
        pdfDocument.close()

        // 2. Stitched Long PNG (scaled proportionally to avoid OOM on constrained heaps while preserving 9:16)
        val panelW = 400
        val panelH = 800
        val totalH = (shots.size.coerceAtLeast(1) * panelH).coerceAtMost(12000)
        val longPngFile = File(exportDir, "${safeBase}_long.png")
        val stitchedBitmap = Bitmap.createBitmap(panelW, totalH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(stitchedBitmap)
        shots.forEachIndexed { index, item ->
            val top = index * panelH
            if (top + panelH <= totalH) {
                canvas.save()
                canvas.translate(0f, top.toFloat())
                drawManhwaPanelToCanvas(canvas, panelW.toFloat(), panelH.toFloat(), item)
                canvas.restore()
            }
        }
        FileOutputStream(longPngFile).use { out ->
            stitchedBitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        stitchedBitmap.recycle()

        val sha = sha256OfFile(pdfFile)
        val totalDuration = shots.sumOf { it.shot.durationSec }
        val manifestFile = writeManifest(
            exportDir = exportDir,
            baseName = safeBase,
            project = project,
            episode = episode,
            shots = shots,
            sha256 = sha,
            totalDurationSec = totalDuration,
            outputs = listOf(longPngFile.name, pdfFile.name)
        )

        val authority = "${context.packageName}.fileprovider"
        return GeneratedExportBundle(
            primaryArtifactFile = longPngFile,
            primaryArtifactUri = FileProvider.getUriForFile(context, authority, longPngFile),
            primaryMimeType = "image/png",
            secondaryFile = pdfFile,
            secondaryUri = FileProvider.getUriForFile(context, authority, pdfFile),
            secondaryMimeType = "application/pdf",
            manifestFile = manifestFile,
            manifestUri = FileProvider.getUriForFile(context, authority, manifestFile),
            sha256 = sha,
            totalDurationSec = totalDuration,
            summaryNote = "Exported ${shots.size}-panel Long PNG (${panelW}x$totalH stitched) + ${shots.size}-page PDF (800x1600/panel) + manifest.json."
        )
    }

    fun generateV2VideoBundle(
        context: Context,
        project: ProjectEntity,
        episode: EpisodeEntity,
        shots: List<ShotWithLines>
    ): GeneratedExportBundle {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeBase = episode.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")

        // 1. Real .srt subtitle export with cumulative timecodes
        val srtFile = File(exportDir, "${safeBase}_subtitles.srt")
        val srtContent = buildSrtContent(shots)
        srtFile.writeText(srtContent, Charsets.UTF_8)

        // 2. Storyboard contact-sheet PNG (since native FFmpeg binary is not bundled in Android APK)
        val frameW = if (episode.aspectRatio == "9:16") 540 else 640
        val frameH = if (episode.aspectRatio == "9:16") 960 else 360
        val sheetFile = File(exportDir, "${safeBase}_kenburns_frames.png")
        val totalH = (shots.size.coerceAtLeast(1) * frameH).coerceAtMost(8000)
        val bitmap = Bitmap.createBitmap(frameW, totalH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        shots.forEachIndexed { idx, item ->
            val top = idx * frameH
            if (top + frameH <= totalH) {
                canvas.save()
                canvas.translate(0f, top.toFloat())
                drawVideoFrameToCanvas(canvas, frameW.toFloat(), frameH.toFloat(), item)
                canvas.restore()
            }
        }
        FileOutputStream(sheetFile).use { bitmap.compress(Bitmap.CompressFormat.PNG, 95, it) }
        bitmap.recycle()

        val totalDuration = shots.sumOf { it.shot.durationSec }
        val sha = sha256OfBytes((srtContent + sheetFile.length().toString()).toByteArray())
        val manifestFile = writeManifest(
            exportDir = exportDir,
            baseName = safeBase,
            project = project,
            episode = episode,
            shots = shots,
            sha256 = sha,
            totalDurationSec = totalDuration,
            outputs = listOf(srtFile.name, sheetFile.name, "mp4_pending_ffmpeg_host")
        )

        val authority = "${context.packageName}.fileprovider"
        return GeneratedExportBundle(
            primaryArtifactFile = srtFile,
            primaryArtifactUri = FileProvider.getUriForFile(context, authority, srtFile),
            primaryMimeType = "application/x-subrip",
            secondaryFile = sheetFile,
            secondaryUri = FileProvider.getUriForFile(context, authority, sheetFile),
            secondaryMimeType = "image/png",
            manifestFile = manifestFile,
            manifestUri = FileProvider.getUriForFile(context, authority, manifestFile),
            sha256 = sha,
            totalDurationSec = totalDuration,
            summaryNote = "Exported real .srt subtitles + Ken Burns frame sheet + manifest.json. Native .mp4 muxing requires host FFmpeg CLI (simulated in-app via Ken Burns player)."
        )
    }

    fun buildSrtContent(shots: List<ShotWithLines>): String {
        var cursorSec = 0.0
        val sb = StringBuilder()
        var index = 1
        for (item in shots) {
            val dur = item.shot.durationSec.coerceAtLeast(3.0)
            val start = formatSrtTime(cursorSec)
            val end = formatSrtTime(cursorSec + dur)
            val caption = item.lines.joinToString(" ") { line ->
                if (line.kind == LineKind.DIALOGUE) "${line.speakerName}: ${line.text}" else line.text
            }.ifBlank { item.shot.actionDescription }
            sb.appendLine(index++)
            sb.appendLine("$start --> $end")
            sb.appendLine(caption)
            sb.appendLine()
            cursorSec += dur
        }
        return sb.toString()
    }

    private fun formatSrtTime(seconds: Double): String {
        val totalMs = (seconds * 1000).toLong().coerceAtLeast(0L)
        val hrs = totalMs / 3600000
        val mins = (totalMs % 3600000) / 60000
        val secs = (totalMs % 60000) / 1000
        val ms = totalMs % 1000
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hrs, mins, secs, ms)
    }

    private fun writeManifest(
        exportDir: File,
        baseName: String,
        project: ProjectEntity,
        episode: EpisodeEntity,
        shots: List<ShotWithLines>,
        sha256: String,
        totalDurationSec: Double,
        outputs: List<String>
    ): File {
        val root = JSONObject().apply {
            put("system", "NovelOS")
            put("creator", project.creator)
            put("ecosystem", "youtube_shorts_gemini")
            put("project_code", project.code)
            put("project_title", project.title)
            put("episode_id", episode.id)
            put("episode_title", episode.title)
            put("pipeline_mode", episode.pipelineMode.name)
            put("aspect_ratio", episode.aspectRatio)
            put("status", episode.status.label)
            put("total_duration_sec", String.format(Locale.US, "%.2f", totalDurationSec).toDouble())
            put("video_sha256", sha256)
            put("budget_spent_usd", episode.budgetSpentUsd)
            put("consistency_status", "UNPROVEN")
            put("known_flaws", episode.knownFlawNote)
            put("is_mock", shots.all { s -> s.versions.all { it.isMock } })
            put("outputs", JSONArray(outputs))
            put("units", JSONArray().apply {
                shots.forEach { item ->
                    put(JSONObject().apply {
                        put("order", item.shot.orderIndex)
                        put("scene_tag", item.shot.sceneTag)
                        put("lighting", item.shot.lightingMode.label)
                        put("palette_override", item.shot.paletteOverrideHex)
                        put("camera_motion", item.shot.cameraMotion.label)
                        put("transition", item.shot.transition.label)
                        put("duration_sec", item.shot.durationSec)
                        put("qc_verdict", item.shot.qcVerdict.label)
                        put("render_attempts", item.shot.renderAttempts)
                    })
                }
            })
        }
        val manifestFile = File(exportDir, "${baseName}_manifest.json")
        manifestFile.writeText(root.toString(2), Charsets.UTF_8)
        return manifestFile
    }

    private fun drawManhwaPanelToCanvas(
        canvas: Canvas,
        width: Float,
        height: Float,
        item: ShotWithLines
    ) {
        val accentColor = parseHexSafe(item.shot.accentHex, 0xFFC7A46A.toInt())
        val isDark = item.shot.lightingMode == LightingMode.DARK
        val topBg = if (isDark) 0xFF0E0E14.toInt() else 0xFF28231D.toInt()
        val bottomBg = if (isDark) 0xFF1D1A22.toInt() else 0xFF131110.toInt()

        val bgPaint = Paint().apply {
            shader = LinearGradient(0f, 0f, width, height, topBg, bottomBg, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        // Architectural horizon & silhouette shapes (MOCK plate)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            alpha = 45
        }
        canvas.drawCircle(width * 0.5f, height * 0.42f, width * 0.34f, glowPaint)

        val borderPaint = Paint().apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = width * 0.008f
            alpha = 180
        }
        canvas.drawRect(width * 0.03f, height * 0.02f, width * 0.97f, height * 0.98f, borderPaint)

        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFEAE6DF.toInt()
            textSize = width * 0.034f
            typeface = Typeface.MONOSPACE
        }
        canvas.drawText(
            "MOCK PANEL #${item.shot.orderIndex} • ${item.shot.sceneTag}",
            width * 0.06f,
            height * 0.055f,
            metaPaint
        )

        // Overlay speech bubbles / narration / SFX ON TOP (never burned into base plate model)
        item.lines.forEach { line ->
            val cx = line.bubbleX.coerceIn(0.18f, 0.82f) * width
            val cy = line.bubbleY.coerceIn(0.14f, 0.86f) * height
            val boxW = width * 0.76f
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when (line.kind) {
                    LineKind.DIALOGUE -> 0xFF121216.toInt()
                    LineKind.NARRATION -> 0xFFEAE6DF.toInt()
                    LineKind.SFX -> accentColor
                }
                textSize = if (line.kind == LineKind.SFX) width * 0.048f else width * 0.036f
                typeface = if (line.kind == LineKind.SFX) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            }
            val labelText = if (line.kind == LineKind.DIALOGUE) "${line.speakerName}: ${line.text}" else line.text
            val staticLayout = StaticLayout.Builder
                .obtain(labelText, 0, labelText.length, textPaint, (boxW - width * 0.08f).toInt())
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
            val boxH = staticLayout.height + width * 0.08f
            val rect = RectF(cx - boxW / 2f, cy - boxH / 2f, cx + boxW / 2f, cy + boxH / 2f)
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when (line.kind) {
                    LineKind.DIALOGUE -> 0xFFF2EDE4.toInt()
                    LineKind.NARRATION -> 0xDD0B0B0D.toInt()
                    LineKind.SFX -> 0xCC181412.toInt()
                }
            }
            canvas.drawRoundRect(rect, width * 0.03f, width * 0.03f, fillPaint)
            canvas.drawRoundRect(rect, width * 0.03f, width * 0.03f, borderPaint)
            canvas.save()
            canvas.translate(rect.left + width * 0.04f, rect.top + width * 0.04f)
            staticLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun drawVideoFrameToCanvas(
        canvas: Canvas,
        width: Float,
        height: Float,
        item: ShotWithLines
    ) {
        val accentColor = parseHexSafe(item.shot.accentHex, 0xFFC7A46A.toInt())
        val bgPaint = Paint().apply {
            shader = LinearGradient(0f, 0f, width, height, 0xFF0E0D11.toInt(), 0xFF211C16.toInt(), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
            alpha = 150
        }
        canvas.drawCircle(width * 0.5f, height * 0.42f, height * 0.24f, ringPaint)

        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = height * 0.055f
            typeface = Typeface.MONOSPACE
        }
        canvas.drawText(
            "MOCK SHOT #${item.shot.orderIndex} [${item.shot.cameraMotion.label}] ${item.shot.durationSec}s",
            width * 0.04f,
            height * 0.11f,
            metaPaint
        )

        // bottom_box subtitle preview
        val caption = item.lines.joinToString(" ") { it.text }.ifBlank { item.shot.actionDescription }
        val boxRect = RectF(width * 0.05f, height * 0.72f, width * 0.95f, height * 0.94f)
        canvas.drawRoundRect(boxRect, 8f, 8f, Paint().apply { color = 0xCC0B0B0D.toInt() })
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFEAE6DF.toInt()
            textSize = height * 0.052f
        }
        val layout = StaticLayout.Builder
            .obtain(caption, 0, caption.length, subPaint, (boxRect.width() - 24f).toInt())
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .build()
        canvas.save()
        canvas.translate(boxRect.left + 12f, boxRect.top + 10f)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun parseHexSafe(hex: String, fallback: Int): Int {
        return runCatching { Color.parseColor(hex.trim()) }.getOrDefault(fallback)
    }

    private fun sha256OfFile(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(8192)
            var read = input.read(buf)
            while (read > 0) {
                digest.update(buf, 0, read)
                read = input.read(buf)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun sha256OfBytes(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
