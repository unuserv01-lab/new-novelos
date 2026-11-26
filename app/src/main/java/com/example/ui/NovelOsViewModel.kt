package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BudgetLedgerEntity
import com.example.data.local.CharacterEntity
import com.example.data.local.EpisodeEntity
import com.example.data.local.NovelOsSettings
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectWithCast
import com.example.data.local.ScriptLineEntity
import com.example.data.local.SeedData
import com.example.data.local.SettingsStore
import com.example.data.local.ShotPanelEntity
import com.example.data.local.ShotWithLines
import com.example.data.model.CameraMotion
import com.example.data.model.ImageProviderOption
import com.example.data.model.LightingMode
import com.example.data.model.LineKind
import com.example.data.model.PipelineMode
import com.example.data.model.TextProviderOption
import com.example.data.model.TransitionType
import com.example.data.model.TtsProviderOption
import com.example.data.repository.NovelOsRepository
import com.example.data.repository.PipelineStepResult
import com.example.domain.B2PromptBuilder
import com.example.domain.B2PromptInput
import com.example.domain.B2PromptOutput
import com.example.domain.GeneratedExportBundle
import com.example.domain.ScriptValidator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StatusBanner(
    val title: String,
    val detail: String,
    val isError: Boolean = false,
    val isWarning: Boolean = false
)

enum class TopHub(val label: String) {
    DASHBOARD("Dashboard"),
    STUDIO("Studio"),
    BIBLE("Cast Bible"),
    SETTINGS("Settings")
}

enum class StudioTab(val label: String) {
    PIPELINE("Pipeline"),
    SCRIPT("Script"),
    STORYBOARD("Storyboard"),
    APPROVAL("Approval Gate"),
    EXPORT("Export")
}

@OptIn(ExperimentalCoroutinesApi::class)
class NovelOsViewModel(
    private val repository: NovelOsRepository,
    private val settingsStore: SettingsStore
) : ViewModel() {

    private val _selectedHub = MutableStateFlow(TopHub.DASHBOARD)
    val selectedHub: StateFlow<TopHub> = _selectedHub

    private val _selectedStudioTab = MutableStateFlow(StudioTab.PIPELINE)
    val selectedStudioTab: StateFlow<StudioTab> = _selectedStudioTab

    private val _selectedEpisodeId = MutableStateFlow(SeedData.EP_REGRESI_1)
    val selectedEpisodeId: StateFlow<String> = _selectedEpisodeId

    private val _selectedBibleProjectId = MutableStateFlow(SeedData.PROJ_REGRESI)
    val selectedBibleProjectId: StateFlow<String> = _selectedBibleProjectId

    private val _statusBanner = MutableStateFlow<StatusBanner?>(null)
    val statusBanner: StateFlow<StatusBanner?> = _statusBanner

    private val _validationErrors = MutableStateFlow<List<String>>(emptyList())
    val validationErrors: StateFlow<List<String>> = _validationErrors

    private val _lastExportBundle = MutableStateFlow<GeneratedExportBundle?>(null)
    val lastExportBundle: StateFlow<GeneratedExportBundle?> = _lastExportBundle

    private val _b2PromptResult = MutableStateFlow<B2PromptOutput?>(null)
    val b2PromptResult: StateFlow<B2PromptOutput?> = _b2PromptResult

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy

    val projectsWithCast: StateFlow<List<ProjectWithCast>> = repository.projectsWithCast
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEpisodes: StateFlow<List<EpisodeEntity>> = repository.allEpisodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCharacters: StateFlow<List<CharacterEntity>> = repository.allCharacters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<NovelOsSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NovelOsSettings())

    val budgetLedger: StateFlow<List<BudgetLedgerEntity>> = repository.budgetLedger
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedEpisode: StateFlow<EpisodeEntity?> = _selectedEpisodeId
        .flatMapLatest { id -> repository.observeEpisode(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedEpisodeShots: StateFlow<List<ShotWithLines>> = _selectedEpisodeId
        .flatMapLatest { id -> repository.observeShotsForEpisode(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedEpisodeProject: StateFlow<ProjectEntity?> = combine(
        selectedEpisode,
        projectsWithCast
    ) { ep, projects ->
        projects.find { it.project.id == ep?.projectId }?.project
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedEpisodeCast: StateFlow<List<CharacterEntity>> = combine(
        selectedEpisode,
        projectsWithCast
    ) { ep, projects ->
        projects.find { it.project.id == ep?.projectId }?.characters.orEmpty()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectHub(hub: TopHub) {
        _selectedHub.value = hub
    }

    fun selectStudioTab(tab: StudioTab) {
        _selectedStudioTab.value = tab
    }

    fun openEpisodeInStudio(episodeId: String, tab: StudioTab = StudioTab.PIPELINE) {
        _selectedEpisodeId.value = episodeId
        _selectedStudioTab.value = tab
        _selectedHub.value = TopHub.STUDIO
        _validationErrors.value = emptyList()
        _lastExportBundle.value = null
    }

    fun selectBibleProject(projectId: String) {
        _selectedBibleProjectId.value = projectId
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun runNextStep() {
        viewModelScope.launch {
            _isBusy.value = true
            _validationErrors.value = emptyList()
            when (val res = repository.runNextStep(_selectedEpisodeId.value, settings.value)) {
                is PipelineStepResult.Success -> {
                    _statusBanner.value = StatusBanner("Step Complete", res.message)
                }
                is PipelineStepResult.ValidationFailed -> {
                    _validationErrors.value = res.errors
                    _statusBanner.value = StatusBanner(
                        "Validation Blocked Render",
                        "Fix ${res.errors.size} script/bible error(s) before generating assets.",
                        isError = true
                    )
                }
                is PipelineStepResult.BudgetPaused -> {
                    _statusBanner.value = StatusBanner(
                        "BudgetGuard Paused (paused_budget)",
                        res.reason,
                        isWarning = true
                    )
                }
                is PipelineStepResult.Error -> {
                    _statusBanner.value = StatusBanner("Gate Blocked", res.message, isError = true)
                }
            }
            _isBusy.value = false
        }
    }

    fun resetPipelineToScript() {
        viewModelScope.launch {
            repository.resetPipelineToScript(_selectedEpisodeId.value)
            _validationErrors.value = emptyList()
            _statusBanner.value = StatusBanner(
                "Pipeline Rewound",
                "Episode rewound to Script stage. Approval reset; prior asset versions preserved.",
                isWarning = true
            )
        }
    }

    fun regenerateShot(shotId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            when (val res = repository.regenerateShot(_selectedEpisodeId.value, shotId, settings.value)) {
                is PipelineStepResult.Success -> {
                    _statusBanner.value = StatusBanner("Version Appended", res.message)
                }
                is PipelineStepResult.ValidationFailed -> {
                    _validationErrors.value = res.errors
                    _statusBanner.value = StatusBanner("Validation Blocked", res.errors.firstOrNull().orEmpty(), isError = true)
                }
                is PipelineStepResult.BudgetPaused -> {
                    _statusBanner.value = StatusBanner("BudgetGuard Paused", res.reason, isWarning = true)
                }
                is PipelineStepResult.Error -> {
                    _statusBanner.value = StatusBanner("Regen Refused", res.message, isError = true)
                }
            }
            _isBusy.value = false
        }
    }

    fun updateScriptLine(line: ScriptLineEntity) {
        if (line.text.length > ScriptValidator.MAX_LINE_CHARS) {
            _statusBanner.value = StatusBanner(
                "Line Rejected",
                "Lines over ${ScriptValidator.MAX_LINE_CHARS} characters are rejected by NovelOS rules.",
                isError = true
            )
            return
        }
        viewModelScope.launch {
            val revoked = repository.updateLineAndRevokeApprovalIfNeeded(_selectedEpisodeId.value, line)
            runValidationSnapshot()
            if (revoked) {
                _statusBanner.value = StatusBanner(
                    "Approval Cancelled",
                    "Editing dialogue/narration cancelled prior approval. Re-approve before export.",
                    isWarning = true
                )
            } else {
                _statusBanner.value = StatusBanner("Line Saved", "Updated ${line.kind.label} line.")
            }
        }
    }

    fun addScriptLine(
        shotId: String,
        kind: LineKind,
        speaker: String,
        emotionTone: String,
        text: String
    ) {
        if (text.length > ScriptValidator.MAX_LINE_CHARS) {
            _statusBanner.value = StatusBanner(
                "Line Rejected",
                "Maximum ${ScriptValidator.MAX_LINE_CHARS} characters per line.",
                isError = true
            )
            return
        }
        if (text.isBlank()) {
            _statusBanner.value = StatusBanner("Line Rejected", "Line text cannot be empty.", isError = true)
            return
        }
        viewModelScope.launch {
            val revoked = repository.addScriptLine(_selectedEpisodeId.value, shotId, kind, speaker, emotionTone, text)
            runValidationSnapshot()
            _statusBanner.value = if (revoked) {
                StatusBanner("Line Added & Approval Cancelled", "Re-approval required before export.", isWarning = true)
            } else {
                StatusBanner("Line Added", "Added ${kind.label} line.")
            }
        }
    }

    fun runValidationSnapshot() {
        val proj = selectedEpisodeProject.value ?: return
        val ep = selectedEpisode.value ?: return
        val cast = selectedEpisodeCast.value
        val shots = selectedEpisodeShots.value
        val res = ScriptValidator.validateEpisode(proj, cast, shots, ep.pipelineMode)
        _validationErrors.value = res.issues.map { it.message }
    }

    fun updateShotPalette(shot: ShotPanelEntity, palette: String, accent: String) {
        viewModelScope.launch {
            repository.updateShotPaletteOverride(shot, palette, accent)
            _statusBanner.value = StatusBanner("Scene Palette Updated", "Panel #${shot.orderIndex} palette override saved.")
        }
    }

    fun updateStoryboard(
        shot: ShotPanelEntity,
        motion: CameraMotion,
        transition: TransitionType,
        durationSec: Double
    ) {
        viewModelScope.launch {
            repository.updateShotStoryboard(_selectedEpisodeId.value, shot, motion, transition, durationSec)
            if (motion.isAiPlaceholder) {
                _statusBanner.value = StatusBanner(
                    "AI Video Fallback Active",
                    "AI video not implemented yet — falling back to zoom_in.",
                    isWarning = true
                )
            }
        }
    }

    fun updateAspectRatio(ratio: String) {
        viewModelScope.launch {
            repository.updateEpisodeAspectRatio(_selectedEpisodeId.value, ratio)
        }
    }

    fun buildB2Preview(
        sceneTag: String,
        action: String,
        lightingMode: LightingMode,
        accentHex: String,
        characterMode: String,
        paletteOverride: String
    ) {
        val ep = selectedEpisode.value
        val proj = selectedEpisodeProject.value
        val out = B2PromptBuilder.build(
            B2PromptInput(
                sceneTag = sceneTag,
                action = action,
                lightingMode = lightingMode,
                accentHex = accentHex,
                characterMode = characterMode,
                paletteOverride = paletteOverride,
                styleBibleSummary = proj?.styleBibleSummary.orEmpty(),
                pipelineMode = ep?.pipelineMode ?: PipelineMode.V1_MANHWA,
                matchingCharacters = selectedEpisodeCast.value
            ),
            settings.value.imageProvider
        )
        _b2PromptResult.value = out
    }

    fun approveEpisode(note: String) {
        viewModelScope.launch {
            val proj = selectedEpisodeProject.value
            val ep = selectedEpisode.value
            if (proj != null && ep != null) {
                val check = ScriptValidator.validateEpisode(proj, selectedEpisodeCast.value, selectedEpisodeShots.value, ep.pipelineMode)
                if (!check.isValid) {
                    _validationErrors.value = check.issues.map { it.message }
                    _statusBanner.value = StatusBanner(
                        "Cannot Approve",
                        "Resolve ${check.issues.size} validation error(s) before approving.",
                        isError = true
                    )
                    return@launch
                }
            }
            repository.approveEpisode(_selectedEpisodeId.value, note)
            _statusBanner.value = StatusBanner(
                "Episode Approved",
                "Human Approval Gate passed. Export is now unlocked."
            )
        }
    }

    fun requestChanges(note: String) {
        viewModelScope.launch {
            repository.requestChanges(_selectedEpisodeId.value, note)
            _statusBanner.value = StatusBanner(
                "Changes Requested",
                "Episode returned to Script stage with your notes.",
                isWarning = true
            )
        }
    }

    fun exportApproved() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.exportApprovedEpisode(_selectedEpisodeId.value)
            result.onSuccess { bundle ->
                _lastExportBundle.value = bundle
                _statusBanner.value = StatusBanner("Export Ready", bundle.summaryNote)
            }.onFailure { err ->
                _statusBanner.value = StatusBanner("Export Refused", err.message ?: "Approval required.", isError = true)
            }
            _isBusy.value = false
        }
    }

    fun createNewEpisode(projectId: String, title: String, mode: PipelineMode, premise: String) {
        viewModelScope.launch {
            val newId = repository.createNewEpisode(projectId, title, mode, premise)
            openEpisodeInStudio(newId, StudioTab.PIPELINE)
            _statusBanner.value = StatusBanner("Episode Created", "Initialized $title at Step 1.")
        }
    }

    fun addCharacter(projectId: String, name: String, role: String, voiceId: String, block: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCharacterToProject(projectId, name, role, voiceId, block)
            _statusBanner.value = StatusBanner("Cast Added", "$name added to Character Bible (consistency: UNPROVEN).")
        }
    }

    fun addWorldLocation(projectId: String, location: String) {
        if (location.isBlank()) return
        viewModelScope.launch {
            repository.addWorldLocation(projectId, location)
            _statusBanner.value = StatusBanner("Location Registered", "$location added to World Bible.")
        }
    }

    fun updateTextProvider(option: TextProviderOption) {
        viewModelScope.launch { settingsStore.updateTextProvider(option) }
    }

    fun updateImageProvider(option: ImageProviderOption) {
        viewModelScope.launch { settingsStore.updateImageProvider(option) }
    }

    fun updateTtsProvider(option: TtsProviderOption) {
        viewModelScope.launch { settingsStore.updateTtsProvider(option) }
    }

    fun updateBudgetLimit(limit: Double) {
        viewModelScope.launch { settingsStore.updateBudgetLimit(limit) }
    }

    fun updateMaxRegen(maxRegen: Int) {
        viewModelScope.launch { settingsStore.updateMaxRegen(maxRegen) }
    }

    fun updateGeminiKey(key: String) {
        viewModelScope.launch {
            settingsStore.updateGeminiApiKey(key)
            _statusBanner.value = StatusBanner("Settings Saved", "Gemini key stored locally in DataStore (masked).")
        }
    }

    fun updateOpenRouterKey(key: String) {
        viewModelScope.launch {
            settingsStore.updateOpenRouterApiKey(key)
            _statusBanner.value = StatusBanner("Settings Saved", "OpenRouter key stored locally in DataStore (masked).")
        }
    }

    class Factory(
        private val repository: NovelOsRepository,
        private val settingsStore: SettingsStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NovelOsViewModel(repository, settingsStore) as T
        }
    }
}
