package com.example.domain

import com.example.data.local.CharacterEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.ShotWithLines
import com.example.data.model.LineKind
import com.example.data.model.PipelineMode

data class ValidationIssue(
    val shotId: String,
    val shotOrder: Int,
    val message: String
)

data class ValidationResult(
    val isValid: Boolean,
    val issues: List<ValidationIssue>
)

object ScriptValidator {
    const val MAX_LINE_CHARS = 400
    const val MIN_SHOT_DURATION_SEC = 3.0

    fun validateEpisode(
        project: ProjectEntity,
        characters: List<CharacterEntity>,
        shots: List<ShotWithLines>,
        pipelineMode: PipelineMode
    ): ValidationResult {
        val issues = mutableListOf<ValidationIssue>()
        val validCharacterNames = characters.map { it.name.trim().lowercase() }.toSet() +
            setOf("narrator", "narator", "sfx", "system")
        val validLocations = project.worldLocationsCsv
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()

        if (shots.isEmpty()) {
            issues += ValidationIssue("episode", 0, "Episode has zero panels/shots.")
        }

        for (item in shots) {
            val shot = item.shot
            val loc = shot.sceneTag.trim().lowercase()
            if (loc.isEmpty() || (validLocations.isNotEmpty() && loc !in validLocations)) {
                issues += ValidationIssue(
                    shot.id,
                    shot.orderIndex,
                    "#${shot.orderIndex}: Unknown location '${shot.sceneTag}'. Add it to World Locations before rendering."
                )
            }

            if (pipelineMode == PipelineMode.V2_VIDEO && shot.durationSec < MIN_SHOT_DURATION_SEC) {
                issues += ValidationIssue(
                    shot.id,
                    shot.orderIndex,
                    "#${shot.orderIndex}: Shot duration ${shot.durationSec}s is below minimum ${MIN_SHOT_DURATION_SEC}s."
                )
            }

            for (line in item.lines) {
                if (line.text.length > MAX_LINE_CHARS) {
                    issues += ValidationIssue(
                        shot.id,
                        shot.orderIndex,
                        "#${shot.orderIndex}: ${line.kind.label} line exceeds $MAX_LINE_CHARS chars (${line.text.length})."
                    )
                }
                if (line.text.isBlank()) {
                    issues += ValidationIssue(
                        shot.id,
                        shot.orderIndex,
                        "#${shot.orderIndex}: Empty ${line.kind.label} line is not allowed."
                    )
                }
                val speaker = line.speakerName.trim().lowercase()
                if (line.kind == LineKind.DIALOGUE && speaker !in validCharacterNames) {
                    issues += ValidationIssue(
                        shot.id,
                        shot.orderIndex,
                        "#${shot.orderIndex}: Unknown speaker '${line.speakerName}' not in Cast Bible. Failing before render."
                    )
                }
            }
        }
        return ValidationResult(isValid = issues.isEmpty(), issues = issues)
    }

    fun estimateAudioDurationSec(lines: List<com.example.data.local.ScriptLineEntity>): Double {
        val totalChars = lines.sumOf { it.text.trim().length }
        // ~14 chars/sec Indonesian narration pacing, clamped to >= 3.0s minimum shot duration
        return maxOf(MIN_SHOT_DURATION_SEC, (totalChars / 14.0) + 1.2)
    }
}
