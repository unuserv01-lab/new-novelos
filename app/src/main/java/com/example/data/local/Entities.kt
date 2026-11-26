package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.data.model.CameraMotion
import com.example.data.model.EpisodeStatus
import com.example.data.model.LightingMode
import com.example.data.model.LineKind
import com.example.data.model.PipelineMode
import com.example.data.model.ProjectType
import com.example.data.model.QcVerdict
import com.example.data.model.TransitionType

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val code: String,
    val title: String,
    val creator: String = "Rivalism",
    val type: ProjectType,
    val statusLabel: String,
    val platform: String,
    val progressCurrent: Int,
    val progressTotal: Int,
    val premise: String,
    val worldLocationsCsv: String,
    val styleBibleSummary: String
)

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val name: String,
    val role: String,
    val voiceId: String,
    val consistencyPromptBlock: String,
    val paletteHex: String,
    val referencePlaceholderLabel: String,
    val consistencyStatus: String = "UNPROVEN"
)

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val title: String,
    val pipelineMode: PipelineMode,
    val currentStepIndex: Int,
    val status: EpisodeStatus,
    val aspectRatio: String, // "9:16" or "16:9"
    val sceneCount: Int,
    val budgetSpentUsd: Double,
    val approvalNote: String = "",
    val approvedTimestamp: Long? = null,
    val knownFlawNote: String = "",
    val lastArtifactSha256: String = "",
    val lastExportFormatNote: String = ""
)

@Entity(tableName = "shots_panels")
data class ShotPanelEntity(
    @PrimaryKey val id: String,
    val episodeId: String,
    val orderIndex: Int,
    val sceneNumber: Int,
    val sceneTag: String, // Must match project worldLocationsCsv
    val actionDescription: String,
    val lightingMode: LightingMode,
    val accentHex: String,
    val characterMode: String,
    val paletteOverrideHex: String,
    val cameraMotion: CameraMotion,
    val requestedMotion: CameraMotion,
    val transition: TransitionType,
    val durationSec: Double,
    val qcVerdict: QcVerdict,
    val renderAttempts: Int,
    val generatedPrompt: String,
    val activeAssetId: String = ""
)

@Entity(tableName = "script_lines")
data class ScriptLineEntity(
    @PrimaryKey val id: String,
    val shotId: String,
    val orderIndex: Int,
    val kind: LineKind,
    val speakerName: String,
    val emotionTone: String,
    val text: String,
    val bubbleX: Float, // 0.05..0.95 normalized coordinate
    val bubbleY: Float  // 0.05..0.95 normalized coordinate
)

@Entity(tableName = "asset_versions")
data class AssetVersionEntity(
    @PrimaryKey val id: String,
    val shotId: String,
    val versionNumber: Int,
    val providerUsed: String,
    val isMock: Boolean,
    val promptSnapshot: String,
    val paletteHex: String,
    val estimatedCostUsd: Double,
    val audioDurationSec: Double,
    val qcNotes: String,
    val createdAtMillis: Long
)

@Entity(tableName = "budget_ledger")
data class BudgetLedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val episodeId: String,
    val shotId: String,
    val stepName: String,
    val provider: String,
    val amountUsd: Double,
    val status: String, // RESERVED, COMMITTED, RELEASED, BLOCKED_BUDGET
    val createdAtMillis: Long
)

data class ShotWithLines(
    @Embedded val shot: ShotPanelEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "shotId"
    )
    val lines: List<ScriptLineEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "shotId"
    )
    val versions: List<AssetVersionEntity>
)

data class ProjectWithCast(
    @Embedded val project: ProjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "projectId"
    )
    val characters: List<CharacterEntity>
)
