package com.example.domain

import com.example.data.local.CharacterEntity
import com.example.data.model.ImageProviderOption
import com.example.data.model.LightingMode
import com.example.data.model.PipelineMode

data class B2PromptInput(
    val sceneTag: String,
    val action: String,
    val lightingMode: LightingMode,
    val accentHex: String,
    val characterMode: String,
    val paletteOverride: String = "",
    val styleBibleSummary: String = "",
    val pipelineMode: PipelineMode = PipelineMode.V1_MANHWA,
    val matchingCharacters: List<CharacterEntity> = emptyList()
)

data class B2PromptOutput(
    val fullPrompt: String,
    val isPromptOnlyMode: Boolean,
    val consistencyWarning: String
)

object B2PromptBuilder {
    fun build(
        input: B2PromptInput,
        imageProvider: ImageProviderOption
    ): B2PromptOutput {
        val ratio = if (input.pipelineMode == PipelineMode.V1_MANHWA) "9:16 (800x1600)" else "16:9 / 9:16 Shot"
        val paletteBlock = input.paletteOverride.ifBlank { "Global Style Bible (${input.accentHex})" }
        val castBlocks = if (input.matchingCharacters.isEmpty()) {
            "Cast block: none specified"
        } else {
            input.matchingCharacters.joinToString(" ; ") {
                "${it.name} [${it.consistencyStatus}]: ${it.consistencyPromptBlock}"
            }
        }
        val prompt = buildString {
            appendLine("[B-2 ILLUSTRATOR // ${if (imageProvider.isMock) "PROMPT-ONLY / MOCK" else imageProvider.label}]")
            appendLine("Format: $ratio | Clean base plate ONLY (NO speech bubbles, NO SFX text)")
            appendLine("Scene Tag: ${input.sceneTag}")
            appendLine("Character Mode: ${input.characterMode}")
            appendLine("Lighting: ${input.lightingMode.label} | Accent: ${input.accentHex}")
            appendLine("Scene Palette Override: $paletteBlock")
            if (input.styleBibleSummary.isNotBlank()) {
                appendLine("Style Bible: ${input.styleBibleSummary}")
            }
            appendLine("Action: ${input.action}")
            appendLine("Character Reference Blocks (Consistency UNPROVEN): $castBlocks")
        }.trim()

        return B2PromptOutput(
            fullPrompt = prompt,
            isPromptOnlyMode = imageProvider.isMock,
            consistencyWarning = "Consistency: UNPROVEN — reference blocks do not guarantee identical character faces/outfits across frames."
        )
    }
}
