package com.example.domain

import com.example.data.model.PipelineMode

data class PipelineStepSpec(
    val index: Int,
    val title: String,
    val subtitle: String,
    val isHumanGate: Boolean = false,
    val isExportGate: Boolean = false
)

object PipelineDefinitions {
    val v1ManhwaSteps: List<PipelineStepSpec> = listOf(
        PipelineStepSpec(0, "1. Premise", "Story premise & style bible lock"),
        PipelineStepSpec(1, "2. Script", "Split into per-scene lines & cast validation"),
        PipelineStepSpec(2, "3. Storyboard", "Per-panel B-2 prompt, palette & bubble coords"),
        PipelineStepSpec(3, "4. Render + QC", "Generate clean base panels (no burned text) + QC"),
        PipelineStepSpec(4, "5. Composition", "Draw dialogue bubbles, SFX & narration on top"),
        PipelineStepSpec(5, "6. Human Gate", "Mandatory Rivalism review before export", isHumanGate = true),
        PipelineStepSpec(6, "7. Export", "Long PNG (800x1600/panel) + PDF + manifest.json", isExportGate = true)
    )

    val v2VideoSteps: List<PipelineStepSpec> = listOf(
        PipelineStepSpec(0, "1. Source", "Ingest premise / v1 manhwa episode"),
        PipelineStepSpec(1, "2. Script", "Shot lines (<=400 chars), speaker & emotion_tone"),
        PipelineStepSpec(2, "3. Storyboard", "Camera (zoom_in/out), transition & >=3.0s duration"),
        PipelineStepSpec(3, "4. Narrative QA", "Pacing, Indonesian tone & Bible validation"),
        PipelineStepSpec(4, "5. TTS Audio", "Edge TTS (id-ID-ArdiNeural) or Mock silent timing"),
        PipelineStepSpec(5, "6. Render + QC", "Render shot stills + QC (consistency unproven)"),
        PipelineStepSpec(6, "7. Assembly", "Ken Burns zoom/pan + bottom_box SRT burn-in"),
        PipelineStepSpec(7, "8. Human Gate", "Mandatory Rivalism approval before export", isHumanGate = true),
        PipelineStepSpec(8, "9. Export", ".mp4 status + .srt + manifest (SHA-256 & duration)", isExportGate = true)
    )

    fun stepsFor(mode: PipelineMode): List<PipelineStepSpec> = when (mode) {
        PipelineMode.V1_MANHWA -> v1ManhwaSteps
        PipelineMode.V2_VIDEO -> v2VideoSteps
    }
}
