package com.example.data.repository

import android.content.Context
import com.example.data.local.AssetVersionEntity
import com.example.data.local.BudgetLedgerEntity
import com.example.data.local.CharacterEntity
import com.example.data.local.EpisodeEntity
import com.example.data.local.NovelOsDao
import com.example.data.local.NovelOsSettings
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectWithCast
import com.example.data.local.ScriptLineEntity
import com.example.data.local.SeedData
import com.example.data.local.ShotPanelEntity
import com.example.data.local.ShotWithLines
import com.example.data.model.CameraMotion
import com.example.data.model.EpisodeStatus
import com.example.data.model.LightingMode
import com.example.data.model.LineKind
import com.example.data.model.PipelineMode
import com.example.data.model.ProjectType
import com.example.data.model.QcVerdict
import com.example.data.model.TransitionType
import com.example.domain.B2PromptBuilder
import com.example.domain.B2PromptInput
import com.example.domain.BudgetGuard
import com.example.domain.BudgetReservation
import com.example.domain.ExportGenerator
import com.example.domain.GeneratedExportBundle
import com.example.domain.PipelineDefinitions
import com.example.domain.ScriptValidator
import com.example.domain.SecretRedactor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

sealed class PipelineStepResult {
    data class Success(val message: String) : PipelineStepResult()
    data class ValidationFailed(val errors: List<String>) : PipelineStepResult()
    data class BudgetPaused(val reason: String) : PipelineStepResult()
    data class Error(val message: String) : PipelineStepResult()
}

class NovelOsRepository(
    private val dao: NovelOsDao,
    private val context: Context
) {
    val projectsWithCast: Flow<List<ProjectWithCast>> = dao.observeProjectsWithCast()
    val allEpisodes: Flow<List<EpisodeEntity>> = dao.observeAllEpisodes()
    val allCharacters: Flow<List<CharacterEntity>> = dao.observeAllCharacters()
    val budgetLedger: Flow<List<BudgetLedgerEntity>> = dao.observeBudgetLedger()

    fun observeEpisode(episodeId: String): Flow<EpisodeEntity?> = dao.observeEpisode(episodeId)
    fun observeShotsForEpisode(episodeId: String): Flow<List<ShotWithLines>> =
        dao.observeShotsForEpisode(episodeId)

    suspend fun ensureSeeded() {
        if (dao.countProjects() == 0) {
            dao.insertProjects(SeedData.projects())
            dao.insertCharacters(SeedData.characters())
            dao.insertEpisodes(SeedData.episodes())
            val regShots = SeedData.regresiPanels()
            val zenoShots = SeedData.zenoShots()
            dao.insertShots(regShots + zenoShots)
            dao.insertScriptLines(SeedData.regresiLines() + SeedData.zenoLines())
            dao.insertAssetVersions(SeedData.initialAssetVersions(regShots, zenoShots))
        }
    }

    suspend fun runNextStep(
        episodeId: String,
        settings: NovelOsSettings
    ): PipelineStepResult {
        val episode = dao.getEpisodeOnce(episodeId)
            ?: return PipelineStepResult.Error("Episode not found.")
        val project = dao.getProjectOnce(episode.projectId)
            ?: return PipelineStepResult.Error("Project not found.")
        val cast = dao.getCharactersForProjectOnce(project.id)
        val shots = dao.getShotsForEpisodeOnce(episodeId)
        val steps = PipelineDefinitions.stepsFor(episode.pipelineMode)

        if (episode.currentStepIndex >= steps.size - 1 && episode.status == EpisodeStatus.EXPORTED) {
            return PipelineStepResult.Success("Episode already completed and exported.")
        }

        val currentStep = steps.getOrNull(episode.currentStepIndex)
            ?: return PipelineStepResult.Error("Invalid pipeline step.")

        if (currentStep.isHumanGate && episode.status != EpisodeStatus.APPROVED) {
            return PipelineStepResult.Error("Human Approval Gate required: press Approve on the Approval tab before Export.")
        }

        // Validate script & cast/location rules BEFORE any render/TTS step!
        val needsValidation = episode.currentStepIndex >= 1
        if (needsValidation) {
            val validation = ScriptValidator.validateEpisode(project, cast, shots, episode.pipelineMode)
            if (!validation.isValid) {
                return PipelineStepResult.ValidationFailed(validation.issues.map { it.message })
            }
        }

        // Determine if current step incurs a provider cost (only unrendered shots are charged!)
        val unpassedShots = shots.filter {
            it.shot.qcVerdict != QcVerdict.PASSED && it.shot.qcVerdict != QcVerdict.MOCK_PASSED
        }
        val targetShotsForRender = unpassedShots.ifEmpty {
            if (episode.status == EpisodeStatus.PAUSED_BUDGET) emptyList() else shots
        }

        val isRenderStep = currentStep.title.contains("Render", ignoreCase = true)
        val isTtsStep = currentStep.title.contains("TTS", ignoreCase = true)
        val isScriptOrQaStep = currentStep.title.contains("Script", ignoreCase = true) ||
            currentStep.title.contains("QA", ignoreCase = true)

        var stepCost = 0.0
        var providerLabel = "LOCAL"
        if (isRenderStep) {
            val unitCost = BudgetGuard.estimateImageUnitCost(settings.imageProvider)
            stepCost = targetShotsForRender.size * unitCost
            providerLabel = settings.imageProvider.name
            if (!settings.imageProvider.isMock && settings.geminiApiKey.isBlank() && settings.openRouterApiKey.isBlank()) {
                return PipelineStepResult.Error(
                    SecretRedactor.redact(
                        "Missing API key in Settings for ${settings.imageProvider.label}. Switch to MOCK or enter a key in Settings.",
                        settings.geminiApiKey,
                        settings.openRouterApiKey
                    )
                )
            }
        } else if (isTtsStep) {
            stepCost = shots.size * BudgetGuard.estimateTtsUnitCost(settings.ttsProvider)
            providerLabel = settings.ttsProvider.name
        } else if (isScriptOrQaStep) {
            stepCost = BudgetGuard.estimateTextUnitCost(settings.textProvider)
            providerLabel = settings.textProvider.name
            if (!settings.textProvider.isMock && settings.geminiApiKey.isBlank() && settings.openRouterApiKey.isBlank()) {
                return PipelineStepResult.Error(
                    SecretRedactor.redact(
                        "Missing API key in Settings for ${settings.textProvider.label}. Switch to MOCK or enter a key in Settings.",
                        settings.geminiApiKey,
                        settings.openRouterApiKey
                    )
                )
            }
        }

        // BudgetGuard reserve BEFORE calling any provider
        when (val guard = BudgetGuard.checkAndReserve(episode.budgetSpentUsd, stepCost, settings)) {
            is BudgetReservation.Exceeded -> {
                dao.updateEpisode(episode.copy(status = EpisodeStatus.PAUSED_BUDGET))
                dao.insertBudgetLedgerEntry(
                    BudgetLedgerEntity(
                        episodeId = episode.id,
                        shotId = "BATCH",
                        stepName = currentStep.title,
                        provider = providerLabel,
                        amountUsd = guard.estimatedUsd,
                        status = "BLOCKED_BUDGET",
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
                return PipelineStepResult.BudgetPaused(guard.reason)
            }
            is BudgetReservation.Approved -> {
                if (guard.reservedUsd > 0.0) {
                    dao.insertBudgetLedgerEntry(
                        BudgetLedgerEntity(
                            episodeId = episode.id,
                            shotId = "BATCH",
                            stepName = currentStep.title,
                            provider = providerLabel,
                            amountUsd = guard.reservedUsd,
                            status = "COMMITTED",
                            createdAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
        }

        // Execute step work
        if (isRenderStep) {
            val now = System.currentTimeMillis()
            val isMock = settings.imageProvider.isMock
            for (item in targetShotsForRender) {
                val promptOut = B2PromptBuilder.build(
                    B2PromptInput(
                        sceneTag = item.shot.sceneTag,
                        action = item.shot.actionDescription,
                        lightingMode = item.shot.lightingMode,
                        accentHex = item.shot.accentHex,
                        characterMode = item.shot.characterMode,
                        paletteOverride = item.shot.paletteOverrideHex,
                        styleBibleSummary = project.styleBibleSummary,
                        pipelineMode = episode.pipelineMode,
                        matchingCharacters = cast
                    ),
                    settings.imageProvider
                )
                val nextVerNum = (item.versions.maxOfOrNull { it.versionNumber } ?: 0) + 1
                val verId = "ver_${item.shot.id}_$nextVerNum"
                val unitCost = BudgetGuard.estimateImageUnitCost(settings.imageProvider)
                dao.insertAssetVersion(
                    AssetVersionEntity(
                        id = verId,
                        shotId = item.shot.id,
                        versionNumber = nextVerNum,
                        providerUsed = if (isMock) "MOCK" else settings.imageProvider.label,
                        isMock = isMock,
                        promptSnapshot = promptOut.fullPrompt,
                        paletteHex = item.shot.paletteOverrideHex,
                        estimatedCostUsd = unitCost,
                        audioDurationSec = item.shot.durationSec,
                        qcNotes = if (isMock) "MOCK render passed structural QC." else "Opt-in provider staged (not live-verified).",
                        createdAtMillis = now
                    )
                )
                dao.updateShot(
                    item.shot.copy(
                        qcVerdict = if (isMock) QcVerdict.MOCK_PASSED else QcVerdict.PASSED,
                        renderAttempts = item.shot.renderAttempts + 1,
                        generatedPrompt = promptOut.fullPrompt,
                        activeAssetId = verId
                    )
                )
            }
        } else if (isTtsStep) {
            for (item in shots) {
                val estimatedDur = ScriptValidator.estimateAudioDurationSec(item.lines)
                dao.updateShot(item.shot.copy(durationSec = estimatedDur))
            }
        }

        val nextIdx = (episode.currentStepIndex + 1).coerceAtMost(steps.lastIndex)
        val nextStep = steps[nextIdx]
        val nextStatus = when {
            nextStep.isHumanGate -> EpisodeStatus.AWAITING_APPROVAL
            nextStep.isExportGate && episode.status == EpisodeStatus.APPROVED -> EpisodeStatus.APPROVED
            nextIdx == 1 -> EpisodeStatus.SCRIPT
            nextIdx == 2 -> EpisodeStatus.STORYBOARD
            else -> EpisodeStatus.RENDER
        }

        dao.updateEpisode(
            episode.copy(
                currentStepIndex = nextIdx,
                status = nextStatus,
                budgetSpentUsd = episode.budgetSpentUsd + stepCost
            )
        )

        return PipelineStepResult.Success("Completed ${currentStep.title} -> ${nextStep.title}.")
    }

    suspend fun regenerateShot(
        episodeId: String,
        shotId: String,
        settings: NovelOsSettings
    ): PipelineStepResult {
        val episode = dao.getEpisodeOnce(episodeId) ?: return PipelineStepResult.Error("Episode not found.")
        val project = dao.getProjectOnce(episode.projectId) ?: return PipelineStepResult.Error("Project not found.")
        val cast = dao.getCharactersForProjectOnce(project.id)
        val shots = dao.getShotsForEpisodeOnce(episodeId)
        val item = shots.find { it.shot.id == shotId } ?: return PipelineStepResult.Error("Shot/Panel not found.")

        if (item.shot.renderAttempts >= settings.maxRegenAttempts) {
            return PipelineStepResult.Error("Max regen limit reached (${item.shot.renderAttempts}/${settings.maxRegenAttempts}). Old versions remain preserved.")
        }

        val validation = ScriptValidator.validateEpisode(project, cast, listOf(item), episode.pipelineMode)
        if (!validation.isValid) {
            return PipelineStepResult.ValidationFailed(validation.issues.map { it.message })
        }

        val cost = BudgetGuard.estimateImageUnitCost(settings.imageProvider)
        when (val guard = BudgetGuard.checkAndReserve(episode.budgetSpentUsd, cost, settings)) {
            is BudgetReservation.Exceeded -> {
                dao.updateEpisode(episode.copy(status = EpisodeStatus.PAUSED_BUDGET))
                dao.insertBudgetLedgerEntry(
                    BudgetLedgerEntity(
                        episodeId = episode.id,
                        shotId = shotId,
                        stepName = "Regenerate #${item.shot.orderIndex}",
                        provider = settings.imageProvider.name,
                        amountUsd = cost,
                        status = "BLOCKED_BUDGET",
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
                return PipelineStepResult.BudgetPaused(guard.reason)
            }
            is BudgetReservation.Approved -> {
                if (cost > 0.0) {
                    dao.insertBudgetLedgerEntry(
                        BudgetLedgerEntity(
                            episodeId = episode.id,
                            shotId = shotId,
                            stepName = "Regenerate #${item.shot.orderIndex}",
                            provider = settings.imageProvider.name,
                            amountUsd = cost,
                            status = "COMMITTED",
                            createdAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
        }

        val promptOut = B2PromptBuilder.build(
            B2PromptInput(
                sceneTag = item.shot.sceneTag,
                action = item.shot.actionDescription,
                lightingMode = item.shot.lightingMode,
                accentHex = item.shot.accentHex,
                characterMode = item.shot.characterMode,
                paletteOverride = item.shot.paletteOverrideHex,
                styleBibleSummary = project.styleBibleSummary,
                pipelineMode = episode.pipelineMode,
                matchingCharacters = cast
            ),
            settings.imageProvider
        )
        val nextVer = (item.versions.maxOfOrNull { it.versionNumber } ?: 0) + 1
        val verId = "ver_${item.shot.id}_$nextVer"
        val isMock = settings.imageProvider.isMock

        dao.insertAssetVersion(
            AssetVersionEntity(
                id = verId,
                shotId = item.shot.id,
                versionNumber = nextVer,
                providerUsed = if (isMock) "MOCK" else settings.imageProvider.label,
                isMock = isMock,
                promptSnapshot = promptOut.fullPrompt,
                paletteHex = item.shot.paletteOverrideHex,
                estimatedCostUsd = cost,
                audioDurationSec = item.shot.durationSec,
                qcNotes = "Version v$nextVer appended (prior versions preserved).",
                createdAtMillis = System.currentTimeMillis()
            )
        )
        dao.updateShot(
            item.shot.copy(
                renderAttempts = item.shot.renderAttempts + 1,
                qcVerdict = if (isMock) QcVerdict.MOCK_PASSED else QcVerdict.PASSED,
                generatedPrompt = promptOut.fullPrompt,
                activeAssetId = verId
            )
        )

        // Revoke approval if re-rendered after approval
        val updatedStatus = if (episode.status == EpisodeStatus.APPROVED || episode.status == EpisodeStatus.EXPORTED) {
            EpisodeStatus.AWAITING_APPROVAL
        } else {
            episode.status
        }
        dao.updateEpisode(
            episode.copy(
                budgetSpentUsd = episode.budgetSpentUsd + cost,
                status = updatedStatus,
                approvedTimestamp = if (updatedStatus == EpisodeStatus.AWAITING_APPROVAL) null else episode.approvedTimestamp
            )
        )
        return PipelineStepResult.Success("Generated v$nextVer for #${item.shot.orderIndex} (previous versions preserved).")
    }

    suspend fun updateLineAndRevokeApprovalIfNeeded(
        episodeId: String,
        line: ScriptLineEntity
    ): Boolean {
        dao.updateScriptLine(line)
        val ep = dao.getEpisodeOnce(episodeId) ?: return false
        if (ep.status == EpisodeStatus.APPROVED || ep.status == EpisodeStatus.EXPORTED) {
            val steps = PipelineDefinitions.stepsFor(ep.pipelineMode)
            val assemblyIdx = (steps.size - 2).coerceAtLeast(1)
            dao.updateEpisode(
                ep.copy(
                    status = EpisodeStatus.AWAITING_APPROVAL,
                    currentStepIndex = assemblyIdx,
                    approvedTimestamp = null,
                    approvalNote = "Approval automatically cancelled: script line edited (${line.kind.label}). Re-assembly & re-approval required."
                )
            )
            return true
        }
        return false
    }

    suspend fun addScriptLine(
        episodeId: String,
        shotId: String,
        kind: LineKind,
        speaker: String,
        emotionTone: String,
        text: String
    ): Boolean {
        val shots = dao.getShotsForEpisodeOnce(episodeId)
        val target = shots.find { it.shot.id == shotId }
        val nextOrder = (target?.lines?.maxOfOrNull { it.orderIndex } ?: 0) + 1
        dao.insertScriptLine(
            ScriptLineEntity(
                id = "ln_${UUID.randomUUID().toString().take(8)}",
                shotId = shotId,
                orderIndex = nextOrder,
                kind = kind,
                speakerName = speaker,
                emotionTone = emotionTone,
                text = text,
                bubbleX = 0.5f,
                bubbleY = if (kind == LineKind.NARRATION) 0.84f else 0.25f
            )
        )
        val ep = dao.getEpisodeOnce(episodeId) ?: return false
        if (ep.status == EpisodeStatus.APPROVED || ep.status == EpisodeStatus.EXPORTED) {
            dao.updateEpisode(
                ep.copy(
                    status = EpisodeStatus.AWAITING_APPROVAL,
                    approvedTimestamp = null,
                    approvalNote = "Approval cancelled: new script line added."
                )
            )
            return true
        }
        return false
    }

    suspend fun updateShotPaletteOverride(shot: ShotPanelEntity, paletteHex: String, accentHex: String) {
        dao.updateShot(shot.copy(paletteOverrideHex = paletteHex, accentHex = accentHex))
    }

    suspend fun updateShotStoryboard(
        episodeId: String,
        shot: ShotPanelEntity,
        requestedMotion: CameraMotion,
        transition: TransitionType,
        durationSec: Double
    ) {
        val effectiveMotion = if (requestedMotion.isAiPlaceholder) CameraMotion.ZOOM_IN else requestedMotion
        dao.updateShot(
            shot.copy(
                requestedMotion = requestedMotion,
                cameraMotion = effectiveMotion,
                transition = transition,
                durationSec = durationSec.coerceAtLeast(ScriptValidator.MIN_SHOT_DURATION_SEC)
            )
        )
        val ep = dao.getEpisodeOnce(episodeId)
        if (ep != null && (ep.status == EpisodeStatus.APPROVED || ep.status == EpisodeStatus.EXPORTED)) {
            dao.updateEpisode(
                ep.copy(
                    status = EpisodeStatus.AWAITING_APPROVAL,
                    approvedTimestamp = null,
                    approvalNote = "Approval cancelled: storyboard timing/motion updated."
                )
            )
        }
    }

    suspend fun updateEpisodeAspectRatio(episodeId: String, aspectRatio: String) {
        val ep = dao.getEpisodeOnce(episodeId) ?: return
        dao.updateEpisode(ep.copy(aspectRatio = aspectRatio))
    }

    suspend fun approveEpisode(episodeId: String, note: String) {
        val ep = dao.getEpisodeOnce(episodeId) ?: return
        val steps = PipelineDefinitions.stepsFor(ep.pipelineMode)
        dao.updateEpisode(
            ep.copy(
                status = EpisodeStatus.APPROVED,
                currentStepIndex = steps.lastIndex,
                approvalNote = note.ifBlank { "Approved by Rivalism at Human Gate." },
                approvedTimestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun requestChanges(episodeId: String, note: String) {
        val ep = dao.getEpisodeOnce(episodeId) ?: return
        dao.updateEpisode(
            ep.copy(
                status = EpisodeStatus.SCRIPT,
                currentStepIndex = 1,
                approvedTimestamp = null,
                approvalNote = note.ifBlank { "Changes requested by Rivalism." }
            )
        )
    }

    suspend fun resetPipelineToScript(episodeId: String) {
        val ep = dao.getEpisodeOnce(episodeId) ?: return
        dao.updateEpisode(
            ep.copy(
                status = EpisodeStatus.SCRIPT,
                currentStepIndex = 1,
                approvedTimestamp = null,
                approvalNote = "Pipeline rewound to Script stage for step-by-step verification."
            )
        )
    }

    suspend fun exportApprovedEpisode(episodeId: String): Result<GeneratedExportBundle> = withContext(Dispatchers.IO) {
        val ep = dao.getEpisodeOnce(episodeId)
            ?: return@withContext Result.failure(IllegalStateException("Episode not found."))
        if (ep.status != EpisodeStatus.APPROVED && ep.status != EpisodeStatus.EXPORTED) {
            return@withContext Result.failure(IllegalStateException("Export refused: Human Approval Gate is mandatory before exporting."))
        }
        val project = dao.getProjectOnce(ep.projectId)
            ?: return@withContext Result.failure(IllegalStateException("Project not found."))
        val shots = dao.getShotsForEpisodeOnce(episodeId)
        val bundle = if (ep.pipelineMode == PipelineMode.V1_MANHWA) {
            ExportGenerator.generateV1ManhwaBundle(context, project, ep, shots)
        } else {
            ExportGenerator.generateV2VideoBundle(context, project, ep, shots)
        }
        dao.updateEpisode(
            ep.copy(
                status = EpisodeStatus.EXPORTED,
                lastArtifactSha256 = bundle.sha256,
                lastExportFormatNote = bundle.summaryNote
            )
        )
        Result.success(bundle)
    }

    suspend fun createNewEpisode(
        projectId: String,
        title: String,
        mode: PipelineMode,
        premiseLine: String
    ): String {
        val project = dao.getProjectOnce(projectId)
        val firstLoc = project?.worldLocationsCsv?.split(",")?.firstOrNull()?.trim().orEmpty()
            .ifEmpty { "Gerbang Besi" }
        val cast = dao.getCharactersForProjectOnce(projectId)
        val speaker = cast.firstOrNull()?.name ?: "Narrator"
        val epId = "ep_${UUID.randomUUID().toString().take(6)}"

        dao.insertEpisode(
            EpisodeEntity(
                id = epId,
                projectId = projectId,
                title = title,
                pipelineMode = mode,
                currentStepIndex = 0,
                status = EpisodeStatus.PREMISE,
                aspectRatio = if (mode == PipelineMode.V1_MANHWA) "9:16" else "9:16",
                sceneCount = 3,
                budgetSpentUsd = 0.0,
                knownFlawNote = "New episode: character consistency UNPROVEN; mock-first defaults active."
            )
        )

        val newShots = (1..3).map { idx ->
            val sId = "${epId}_u_$idx"
            ShotPanelEntity(
                id = sId,
                episodeId = epId,
                orderIndex = idx,
                sceneNumber = idx,
                sceneTag = firstLoc,
                actionDescription = if (idx == 1) premiseLine else "Adegan lanjutan #$idx di $firstLoc.",
                lightingMode = if (idx % 2 == 1) LightingMode.DARK else LightingMode.LIGHT,
                accentHex = "#C7A46A",
                characterMode = "SOLO_${speaker.uppercase()}",
                paletteOverrideHex = "#141418 / #C7A46A",
                cameraMotion = if (idx == 1) CameraMotion.ZOOM_OUT else CameraMotion.ZOOM_IN,
                requestedMotion = if (idx == 1) CameraMotion.ZOOM_OUT else CameraMotion.ZOOM_IN,
                transition = TransitionType.CROSSFADE,
                durationSec = 4.0,
                qcVerdict = QcVerdict.PENDING,
                renderAttempts = 0,
                generatedPrompt = ""
            )
        }
        dao.insertShots(newShots)
        val newLines = newShots.mapIndexed { i, shot ->
            ScriptLineEntity(
                id = "${shot.id}_l1",
                shotId = shot.id,
                orderIndex = 1,
                kind = if (i == 1) LineKind.DIALOGUE else LineKind.NARRATION,
                speakerName = if (i == 1) speaker else "Narrator",
                emotionTone = "dramatic",
                text = if (i == 0) premiseLine.take(400) else "Ketegangan meningkat di $firstLoc.",
                bubbleX = 0.5f,
                bubbleY = if (i == 1) 0.28f else 0.84f
            )
        }
        dao.insertScriptLines(newLines)
        return epId
    }

    suspend fun addCharacterToProject(
        projectId: String,
        name: String,
        role: String,
        voiceId: String,
        consistencyBlock: String
    ) {
        dao.insertCharacter(
            CharacterEntity(
                id = "char_${UUID.randomUUID().toString().take(6)}",
                projectId = projectId,
                name = name.trim(),
                role = role.trim(),
                voiceId = voiceId.trim().ifEmpty { "id-ID-ArdiNeural" },
                consistencyPromptBlock = consistencyBlock.trim(),
                paletteHex = "#C7A46A",
                referencePlaceholderLabel = "${name.trim().uppercase()}_REF (Placeholder)",
                consistencyStatus = "UNPROVEN"
            )
        )
    }

    suspend fun addWorldLocation(projectId: String, locationName: String) {
        val proj = dao.getProjectOnce(projectId) ?: return
        val existing = proj.worldLocationsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val clean = locationName.trim()
        if (clean.isNotEmpty() && existing.none { it.equals(clean, ignoreCase = true) }) {
            dao.updateProject(proj.copy(worldLocationsCsv = (existing + clean).joinToString(",")))
        }
    }
}
