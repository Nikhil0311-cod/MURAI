package com.example.murai

import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.example.murai.data.model.DynamicPalette
import com.example.murai.data.model.Experiment
import com.example.murai.data.model.MuraiTab
import com.example.murai.data.model.ResourceItem
import com.example.murai.data.repository.AssetRepository
import com.example.murai.data.repository.ExperimentRepository
import com.example.murai.data.repository.ResourceRepository
import com.example.murai.data.repository.SettingsRepository
import com.example.murai.ui.components.MuraiTopBar
import com.example.murai.ui.components.SeamlessBackground
import com.example.murai.ui.player.MuraiVideoPlayer
import com.example.murai.ui.screens.experiments.ExperimentDetailScreen
import com.example.murai.ui.screens.experiments.ExperimentsScreen
import com.example.murai.ui.screens.resources.ResourceDetailScreen
import com.example.murai.ui.screens.resources.ResourcesScreen
import com.example.murai.ui.screens.settings.SettingsScreen
import com.example.murai.ui.screens.simulation.SimulationScreen
import com.example.murai.ui.theme.MuraiTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MuraiApp()
        }
    }
}

@Composable
fun MuraiApp() {
    val context = LocalContext.current
    val view = LocalView.current

    // Initialize Repositories
    val experimentRepo = remember { ExperimentRepository(context) }
    val resourceRepo = remember { ResourceRepository(context) }
    val settingsRepo = remember { SettingsRepository(context) }
    val assetRepo = remember { AssetRepository(context) }

    // State Holders (saveable across configuration changes / process recreation)
    var settings by remember { mutableStateOf(settingsRepo.getSettings()) }
    var experiments by remember { mutableStateOf<List<Experiment>>(emptyList()) }
    var resources by remember { mutableStateOf<List<ResourceItem>>(emptyList()) }

    var currentTab by rememberSaveable { mutableStateOf(MuraiTab.EXPERIMENTS) }
    var selectedExperimentId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedResourceId by rememberSaveable { mutableStateOf<String?>(null) }

    var isExperimentDetailView by rememberSaveable { mutableStateOf(false) }
    var isResourceDetailView by rememberSaveable { mutableStateOf(false) }

    var isVideoPlayerActive by rememberSaveable { mutableStateOf(false) }
    var activeVideoExperimentId by rememberSaveable { mutableStateOf<String?>(null) }

    var isSimulationActive by rememberSaveable { mutableStateOf(false) }
    var activeSimulationExperimentId by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedExperiment = experiments.find { it.id == selectedExperimentId } ?: experiments.firstOrNull()
    val selectedResource = resources.find { it.id == selectedResourceId } ?: resources.firstOrNull()
    val activeVideoExperiment = experiments.find { it.id == activeVideoExperimentId }
    val activeSimulationExperiment = experiments.find { it.id == activeSimulationExperimentId }

    // Active Asset Key determines the subtle ambient hero background
    var activeAssetKey by rememberSaveable { mutableStateOf("home_hero") }
    val currentPalette = if (settings.isDarkMode) DynamicPalette.FallbackDark else DynamicPalette.FallbackLight

    // Handle system Back button for detail screens and non-default tabs
    BackHandler(
        enabled = !isVideoPlayerActive && !isSimulationActive &&
            (isExperimentDetailView || isResourceDetailView || currentTab != MuraiTab.EXPERIMENTS)
    ) {
        when {
            isExperimentDetailView -> isExperimentDetailView = false
            isResourceDetailView -> isResourceDetailView = false
            currentTab != MuraiTab.EXPERIMENTS -> {
                currentTab = MuraiTab.EXPERIMENTS
                activeAssetKey = selectedExperiment?.imagePlaceholderKey ?: "voltmeter_calibration_hero"
            }
        }
    }

    // Load experiments and resources on launch
    LaunchedEffect(Unit) {
        experiments = experimentRepo.getExperiments()
        resources = resourceRepo.getResources()
        if (selectedExperimentId == null && experiments.isNotEmpty()) {
            selectedExperimentId = experiments.first().id
            activeAssetKey = experiments.first().imagePlaceholderKey
        }
        if (selectedResourceId == null && resources.isNotEmpty()) {
            selectedResourceId = resources.first().id
        }
    }

    // Pre-decode downsampled card/hero bitmaps concurrently (thumbnails first for instant list readiness)
    LaunchedEffect(experiments, resources) {
        if (experiments.isEmpty() && resources.isEmpty()) return@LaunchedEffect
        coroutineScope {
            val thumbJobs = experiments.map { exp ->
                async { assetRepo.preloadImageBitmap(exp.imagePlaceholderKey, 512, 340) }
            } + resources.map { res ->
                async { assetRepo.preloadImageBitmap(res.imagePlaceholderKey, 512, 340) }
            }
            thumbJobs.awaitAll()

            val heroJobs = experiments.map { exp ->
                async { assetRepo.preloadImageBitmap(exp.imagePlaceholderKey, 1280, 720) }
            } + resources.map { res ->
                async { assetRepo.preloadImageBitmap(res.imagePlaceholderKey, 1280, 720) }
            }
            heroJobs.awaitAll()
        }
    }

    MuraiTheme(
        palette = currentPalette,
        isDarkMode = settings.isDarkMode
    ) {
        SeamlessBackground(
            activeAssetKey = activeAssetKey,
            assetRepository = assetRepo
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .onPreviewKeyEvent { keyEvent ->
                        if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        val hasMod = keyEvent.isCtrlPressed || keyEvent.isMetaPressed
                        when {
                            keyEvent.key == Key.Escape -> {
                                when {
                                    isVideoPlayerActive -> { isVideoPlayerActive = false; true }
                                    isSimulationActive -> { isSimulationActive = false; true }
                                    isExperimentDetailView -> { isExperimentDetailView = false; true }
                                    isResourceDetailView -> { isResourceDetailView = false; true }
                                    else -> false
                                }
                            }
                            hasMod && keyEvent.key == Key.One -> {
                                currentTab = MuraiTab.EXPERIMENTS; isExperimentDetailView = false; isResourceDetailView = false; true
                            }
                            hasMod && keyEvent.key == Key.Two -> {
                                currentTab = MuraiTab.RESOURCES; isExperimentDetailView = false; isResourceDetailView = false; true
                            }
                            hasMod && keyEvent.key == Key.Three -> {
                                currentTab = MuraiTab.SETTINGS; isExperimentDetailView = false; isResourceDetailView = false; true
                            }
                            !isVideoPlayerActive && !isSimulationActive && !isExperimentDetailView && !isResourceDetailView &&
                                (keyEvent.key == Key.DirectionDown || keyEvent.key == Key.DirectionUp) -> {
                                val delta = if (keyEvent.key == Key.DirectionDown) 1 else -1
                                if (currentTab == MuraiTab.EXPERIMENTS && experiments.isNotEmpty()) {
                                    val idx = experiments.indexOfFirst { it.id == selectedExperiment?.id }.coerceAtLeast(0)
                                    val next = experiments[(idx + delta).coerceIn(0, experiments.lastIndex)]
                                    selectedExperimentId = next.id
                                    activeAssetKey = next.imagePlaceholderKey
                                    true
                                } else if (currentTab == MuraiTab.RESOURCES && resources.isNotEmpty()) {
                                    val idx = resources.indexOfFirst { it.id == selectedResource?.id }.coerceAtLeast(0)
                                    val next = resources[(idx + delta).coerceIn(0, resources.lastIndex)]
                                    selectedResourceId = next.id
                                    activeAssetKey = next.imagePlaceholderKey
                                    true
                                } else false
                            }
                            else -> false
                        }
                    }
            ) {
                if (isVideoPlayerActive && activeVideoExperiment != null) {
                    // Fullscreen Custom Video Player
                    MuraiVideoPlayer(
                        videoFileName = activeVideoExperiment!!.videoResourceKey,
                        experimentTitle = activeVideoExperiment!!.title,
                        onBackClick = { isVideoPlayerActive = false }
                    )
                } else if (isSimulationActive && activeSimulationExperiment != null) {
                    // Local Hardware-Accelerated HTML5 Physics Simulation Engine
                    SimulationScreen(
                        experiment = activeSimulationExperiment!!,
                        enableHardwareAcceleration = settings.enableHardwareAcceleration,
                        onBackClick = { isSimulationActive = false }
                    )
                } else {
                    // Main Application Layout
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 12.dp)
                    ) {
                        // Top Navigation Bar
                        MuraiTopBar(
                            selectedTab = currentTab,
                            onTabSelected = { newTab ->
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                currentTab = newTab
                                isExperimentDetailView = false
                                isResourceDetailView = false

                                when (newTab) {
                                    MuraiTab.EXPERIMENTS -> {
                                        activeAssetKey = selectedExperiment?.imagePlaceholderKey ?: "voltmeter_calibration_hero"
                                    }
                                    MuraiTab.RESOURCES -> {
                                        activeAssetKey = selectedResource?.imagePlaceholderKey ?: "formulas_card"
                                    }
                                    MuraiTab.SETTINGS -> Unit
                                }
                            }
                        )

                        // Main Content Container with smooth Apple-style Crossfade
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 8.dp)
                        ) {
                            AnimatedContent(
                                targetState = Triple(currentTab, isExperimentDetailView, isResourceDetailView),
                                transitionSpec = {
                                    fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                                },
                                label = "MainNavTransition"
                            ) { (tab, expDetail, resDetail) ->
                                when (tab) {
                                    MuraiTab.EXPERIMENTS -> {
                                        if (expDetail && selectedExperiment != null) {
                                            ExperimentDetailScreen(
                                                experiment = selectedExperiment,
                                                onBackClick = { isExperimentDetailView = false },
                                                onPlayVideoClick = {
                                                    activeVideoExperimentId = selectedExperiment.id
                                                    isVideoPlayerActive = true
                                                },
                                                onLaunchSimulationClick = {
                                                    activeSimulationExperimentId = selectedExperiment.id
                                                    isSimulationActive = true
                                                }
                                            )
                                        } else {
                                            ExperimentsScreen(
                                                experiments = experiments,
                                                selectedExperiment = selectedExperiment,
                                                onExperimentSelected = { exp ->
                                                    if (selectedExperiment?.id == exp.id) {
                                                        isExperimentDetailView = true
                                                    } else {
                                                        selectedExperimentId = exp.id
                                                        activeAssetKey = exp.imagePlaceholderKey
                                                    }
                                                },
                                                onExperimentSettled = { exp ->
                                                    selectedExperimentId = exp.id
                                                    activeAssetKey = exp.imagePlaceholderKey
                                                },
                                                onPlayVideoClick = { exp ->
                                                    activeVideoExperimentId = exp.id
                                                    isVideoPlayerActive = true
                                                },
                                                onLaunchSimulationClick = { exp ->
                                                    activeSimulationExperimentId = exp.id
                                                    isSimulationActive = true
                                                },
                                                onOpenDetailClick = { exp ->
                                                    selectedExperimentId = exp.id
                                                    isExperimentDetailView = true
                                                },
                                                assetRepository = assetRepo
                                            )
                                        }
                                    }

                                    MuraiTab.RESOURCES -> {
                                        if (resDetail && selectedResource != null) {
                                            ResourceDetailScreen(
                                                resource = selectedResource,
                                                onBackClick = { isResourceDetailView = false }
                                            )
                                        } else {
                                            ResourcesScreen(
                                                resources = resources,
                                                selectedResource = selectedResource,
                                                onResourceSelected = { res ->
                                                    if (selectedResource?.id == res.id) {
                                                        isResourceDetailView = true
                                                    } else {
                                                        selectedResourceId = res.id
                                                        activeAssetKey = res.imagePlaceholderKey
                                                    }
                                                },
                                                onResourceSettled = { res ->
                                                    selectedResourceId = res.id
                                                    activeAssetKey = res.imagePlaceholderKey
                                                },
                                                onOpenDetailClick = { res ->
                                                    selectedResourceId = res.id
                                                    isResourceDetailView = true
                                                },
                                                assetRepository = assetRepo
                                            )
                                        }
                                    }

                                    MuraiTab.SETTINGS -> {
                                        SettingsScreen(
                                            settings = settings,
                                            onSettingsChanged = { newSettings ->
                                                settings = newSettings
                                                settingsRepo.saveSettings(newSettings)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
