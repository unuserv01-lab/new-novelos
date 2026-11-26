package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.NovelOsViewModel
import com.example.ui.TopHub
import com.example.ui.components.StatusFeedbackBanner
import com.example.ui.screens.CastBibleScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EpisodeStudioScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.NovelOsTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceDark

class MainActivity : ComponentActivity() {
    private val viewModel: NovelOsViewModel by viewModels {
        val app = application as NovelOsApplication
        NovelOsViewModel.Factory(app.repository, app.settingsStore)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkScrim = ObsidianBg.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkScrim),
            navigationBarStyle = SystemBarStyle.dark(darkScrim)
        )
        setContent {
            NovelOsTheme {
                NovelOsAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun NovelOsAppRoot(viewModel: NovelOsViewModel) {
    val activeHub by viewModel.selectedHub.collectAsStateWithLifecycle()
    val activeStudioTab by viewModel.selectedStudioTab.collectAsStateWithLifecycle()
    val projectsWithCast by viewModel.projectsWithCast.collectAsStateWithLifecycle()
    val allEpisodes by viewModel.allEpisodes.collectAsStateWithLifecycle()
    val selectedEpisode by viewModel.selectedEpisode.collectAsStateWithLifecycle()
    val selectedProject by viewModel.selectedEpisodeProject.collectAsStateWithLifecycle()
    val selectedCast by viewModel.selectedEpisodeCast.collectAsStateWithLifecycle()
    val selectedShots by viewModel.selectedEpisodeShots.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val budgetLedger by viewModel.budgetLedger.collectAsStateWithLifecycle()
    val bibleProjectId by viewModel.selectedBibleProjectId.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val validationErrors by viewModel.validationErrors.collectAsStateWithLifecycle()
    val b2Output by viewModel.b2PromptResult.collectAsStateWithLifecycle()
    val lastExportBundle by viewModel.lastExportBundle.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    if (activeHub != TopHub.DASHBOARD) {
        BackHandler {
            viewModel.selectHub(TopHub.DASHBOARD)
        }
    }

    val navItems = listOf(
        Triple(TopHub.DASHBOARD, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        Triple(TopHub.STUDIO, Icons.Filled.MovieCreation, Icons.Outlined.MovieCreation),
        Triple(TopHub.BIBLE, Icons.Filled.Groups, Icons.Outlined.Groups),
        Triple(TopHub.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SurfaceDark,
                        contentColor = BoneWhite
                    ) {
                        navItems.forEach { (hub, selectedIcon, unselectedIcon) ->
                            val isSelected = activeHub == hub
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.selectHub(hub) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) selectedIcon else unselectedIcon,
                                        contentDescription = hub.label
                                    )
                                },
                                label = {
                                    Text(hub.label, style = MaterialTheme.typography.labelSmall)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AntiqueGold,
                                    selectedTextColor = AntiqueGold,
                                    indicatorColor = DeepBronze,
                                    unselectedIconColor = MutedParchment,
                                    unselectedTextColor = MutedParchment
                                ),
                                modifier = Modifier.testTag("nav_${hub.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SurfaceDark,
                        contentColor = BoneWhite,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { (hub, selectedIcon, unselectedIcon) ->
                            val isSelected = activeHub == hub
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.selectHub(hub) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) selectedIcon else unselectedIcon,
                                        contentDescription = hub.label
                                    )
                                },
                                label = {
                                    Text(hub.label, style = MaterialTheme.typography.labelSmall)
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AntiqueGold,
                                    selectedTextColor = AntiqueGold,
                                    indicatorColor = DeepBronze,
                                    unselectedIconColor = MutedParchment,
                                    unselectedTextColor = MutedParchment
                                ),
                                modifier = Modifier.testTag("nav_${hub.name.lowercase()}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    StatusFeedbackBanner(
                        banner = banner,
                        onDismiss = { viewModel.dismissBanner() }
                    )

                    when (activeHub) {
                        TopHub.DASHBOARD -> DashboardScreen(
                            projectsWithCast = projectsWithCast,
                            episodes = allEpisodes,
                            settings = settings,
                            onOpenEpisode = { epId, tab -> viewModel.openEpisodeInStudio(epId, tab) },
                            onCreateEpisode = { projId, title, mode, premise ->
                                viewModel.createNewEpisode(projId, title, mode, premise)
                            },
                            onOpenSettings = { viewModel.selectHub(TopHub.SETTINGS) }
                        )
                        TopHub.STUDIO -> EpisodeStudioScreen(
                            allEpisodes = allEpisodes,
                            selectedEpisode = selectedEpisode,
                            selectedProject = selectedProject,
                            cast = selectedCast,
                            shots = selectedShots,
                            settings = settings,
                            activeTab = activeStudioTab,
                            validationErrors = validationErrors,
                            b2PromptOutput = b2Output,
                            lastExportBundle = lastExportBundle,
                            isBusy = isBusy,
                            onSelectEpisode = { viewModel.openEpisodeInStudio(it, activeStudioTab) },
                            onSelectTab = { viewModel.selectStudioTab(it) },
                            onRunNextStep = { viewModel.runNextStep() },
                            onResetPipeline = { viewModel.resetPipelineToScript() },
                            onRegenerateShot = { viewModel.regenerateShot(it) },
                            onUpdatePalette = { shot, pal, acc -> viewModel.updateShotPalette(shot, pal, acc) },
                            onBuildB2Preview = { tag, act, light, acc, mode, pal ->
                                viewModel.buildB2Preview(tag, act, light, acc, mode, pal)
                            },
                            onUpdateLine = { viewModel.updateScriptLine(it) },
                            onAddLine = { shotId, kind, spk, tone, txt ->
                                viewModel.addScriptLine(shotId, kind, spk, tone, txt)
                            },
                            onValidateScript = { viewModel.runValidationSnapshot() },
                            onUpdateStoryboard = { shot, mot, tr, dur ->
                                viewModel.updateStoryboard(shot, mot, tr, dur)
                            },
                            onUpdateAspectRatio = { viewModel.updateAspectRatio(it) },
                            onApproveEpisode = { viewModel.approveEpisode(it) },
                            onRequestChanges = { viewModel.requestChanges(it) },
                            onExportApproved = { viewModel.exportApproved() }
                        )
                        TopHub.BIBLE -> CastBibleScreen(
                            projectsWithCast = projectsWithCast,
                            selectedProjectId = bibleProjectId,
                            onSelectProject = { viewModel.selectBibleProject(it) },
                            onAddCharacter = { pId, n, r, v, b -> viewModel.addCharacter(pId, n, r, v, b) },
                            onAddLocation = { pId, loc -> viewModel.addWorldLocation(pId, loc) }
                        )
                        TopHub.SETTINGS -> SettingsScreen(
                            settings = settings,
                            budgetLedger = budgetLedger,
                            onUpdateTextProvider = { viewModel.updateTextProvider(it) },
                            onUpdateImageProvider = { viewModel.updateImageProvider(it) },
                            onUpdateTtsProvider = { viewModel.updateTtsProvider(it) },
                            onUpdateBudgetLimit = { viewModel.updateBudgetLimit(it) },
                            onUpdateMaxRegen = { viewModel.updateMaxRegen(it) },
                            onSaveGeminiKey = { viewModel.updateGeminiKey(it) },
                            onSaveOpenRouterKey = { viewModel.updateOpenRouterKey(it) }
                        )
                    }
                }
            }
        }
    }
}
