package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CharacterEntity
import com.example.data.local.EpisodeEntity
import com.example.data.local.NovelOsSettings
import com.example.data.local.ProjectEntity
import com.example.data.local.ShotPanelEntity
import com.example.data.local.ShotWithLines
import com.example.data.model.CameraMotion
import com.example.data.model.LightingMode
import com.example.data.model.LineKind
import com.example.data.model.TransitionType
import com.example.domain.B2PromptOutput
import com.example.domain.GeneratedExportBundle
import com.example.ui.StudioTab
import com.example.ui.components.EpisodeStatusChip
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BronzeBorder
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceDark

@Composable
fun EpisodeStudioScreen(
    allEpisodes: List<EpisodeEntity>,
    selectedEpisode: EpisodeEntity?,
    selectedProject: ProjectEntity?,
    cast: List<CharacterEntity>,
    shots: List<ShotWithLines>,
    settings: NovelOsSettings,
    activeTab: StudioTab,
    validationErrors: List<String>,
    b2PromptOutput: B2PromptOutput?,
    lastExportBundle: GeneratedExportBundle?,
    isBusy: Boolean,
    onSelectEpisode: (String) -> Unit,
    onSelectTab: (StudioTab) -> Unit,
    onRunNextStep: () -> Unit,
    onResetPipeline: () -> Unit,
    onRegenerateShot: (String) -> Unit,
    onUpdatePalette: (ShotPanelEntity, String, String) -> Unit,
    onBuildB2Preview: (String, String, LightingMode, String, String, String) -> Unit,
    onUpdateLine: (com.example.data.local.ScriptLineEntity) -> Unit,
    onAddLine: (String, LineKind, String, String, String) -> Unit,
    onValidateScript: () -> Unit,
    onUpdateStoryboard: (ShotPanelEntity, CameraMotion, TransitionType, Double) -> Unit,
    onUpdateAspectRatio: (String) -> Unit,
    onApproveEpisode: (String) -> Unit,
    onRequestChanges: (String) -> Unit,
    onExportApproved: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Episode Switcher + Status Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                allEpisodes.forEach { ep ->
                    FilterChip(
                        selected = ep.id == selectedEpisode?.id,
                        onClick = { onSelectEpisode(ep.id) },
                        label = {
                            Text(
                                text = ep.title,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        border = BorderStroke(
                            1.dp,
                            if (ep.id == selectedEpisode?.id) AntiqueGold else HairlineBorder
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepBronze,
                            selectedLabelColor = AntiqueGold,
                            labelColor = MutedParchment
                        ),
                        modifier = Modifier.testTag("switch_ep_${ep.id}")
                    )
                }
            }

            if (selectedEpisode != null) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedProject?.code ?: ""} • ${selectedEpisode.pipelineMode.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedParchment
                    )
                    EpisodeStatusChip(selectedEpisode.status)
                }
            }
        }

        // Studio Workflow Tabs (Pipeline | Script | Storyboard | Approval Gate | Export)
        ScrollableTabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = SurfaceDark,
            contentColor = AntiqueGold,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab.ordinal]),
                    color = AntiqueGold
                )
            }
        ) {
            StudioTab.entries.forEach { tab ->
                Tab(
                    selected = tab == activeTab,
                    onClick = { onSelectTab(tab) },
                    text = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (tab == activeTab) AntiqueGold else MutedParchment
                        )
                    },
                    modifier = Modifier.testTag("studio_tab_${tab.name.lowercase()}")
                )
            }
        }

        if (selectedEpisode == null || selectedProject == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Select an episode from Dashboard.", color = MutedParchment)
            }
        } else {
            when (activeTab) {
                StudioTab.PIPELINE -> PipelineTab(
                    episode = selectedEpisode,
                    project = selectedProject,
                    cast = cast,
                    shots = shots,
                    settings = settings,
                    validationErrors = validationErrors,
                    b2PromptOutput = b2PromptOutput,
                    isBusy = isBusy,
                    onRunNextStep = onRunNextStep,
                    onResetPipeline = onResetPipeline,
                    onRegenerateShot = onRegenerateShot,
                    onUpdatePalette = onUpdatePalette,
                    onBuildB2Preview = onBuildB2Preview,
                    onJumpToTab = onSelectTab
                )
                StudioTab.SCRIPT -> ScriptEditorTab(
                    episode = selectedEpisode,
                    project = selectedProject,
                    cast = cast,
                    shots = shots,
                    validationErrors = validationErrors,
                    onUpdateLine = onUpdateLine,
                    onAddLine = onAddLine,
                    onValidate = onValidateScript
                )
                StudioTab.STORYBOARD -> StoryboardTab(
                    episode = selectedEpisode,
                    shots = shots,
                    onUpdateStoryboard = onUpdateStoryboard,
                    onUpdateAspectRatio = onUpdateAspectRatio
                )
                StudioTab.APPROVAL -> ApprovalGateTab(
                    episode = selectedEpisode,
                    shots = shots,
                    settings = settings,
                    onApprove = onApproveEpisode,
                    onRequestChanges = onRequestChanges,
                    onJumpToExport = { onSelectTab(StudioTab.EXPORT) }
                )
                StudioTab.EXPORT -> ExportTab(
                    episode = selectedEpisode,
                    shots = shots,
                    bundle = lastExportBundle,
                    isBusy = isBusy,
                    onExport = onExportApproved,
                    onJumpToApproval = { onSelectTab(StudioTab.APPROVAL) }
                )
            }
        }
    }
}
