package com.vani.music.ui.navigation

import android.Manifest
import android.app.Activity
import android.app.RecoverableSecurityException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vani.music.data.preview.PreviewUiStateHolder
import com.vani.music.domain.model.AnalysisStatus
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.Track
import com.vani.music.playback.LiveNotchOverlayBridge
import com.vani.music.ui.VaniMainViewModel
import com.vani.music.ui.components.VaniBottomNavBar
import com.vani.music.ui.components.VaniChangeMoodDialog
import com.vani.music.ui.components.VaniDeleteTrackDialog
import com.vani.music.ui.components.VaniDeviceDeleteConfirmDialog
import com.vani.music.ui.components.VaniEdgeVisualizerShell
import com.vani.music.ui.components.VaniLiveNotchHeader
import com.vani.music.ui.components.VaniMiniPlayer
import com.vani.music.ui.components.VaniSplashOverlay
import com.vani.music.ui.screens.AiDiscoverScreen
import com.vani.music.ui.screens.EqualizerScreen
import com.vani.music.ui.screens.HomeDiscoverScreen
import com.vani.music.ui.screens.LibraryScreen
import com.vani.music.ui.screens.MoodCollectionDetailsScreen
import com.vani.music.ui.screens.MyCollectionDetailsScreen
import com.vani.music.ui.screens.NowPlayingScreen
import com.vani.music.ui.screens.SearchScreen
import com.vani.music.ui.screens.SettingsScreen
import com.vani.music.ui.screens.UpNextQueueScreen
import com.vani.music.ui.theme.VaniTheme

private val primaryTabRoutes = setOf(
    VaniDestination.HomeDiscover.route,
    VaniDestination.Library.route,
    VaniDestination.AiDiscover.route,
    VaniDestination.UpNextQueue.route,
    VaniDestination.Settings.route
)

private val routesWithMiniPlayer = primaryTabRoutes + setOf(
    VaniDestination.MoodCollectionDetails.route,
    VaniDestination.MyCollectionDetails.route,
    VaniDestination.Search.route
)

@Composable
fun VaniAppShell(
    viewModel: VaniMainViewModel = viewModel(),
    uiState: PreviewUiStateHolder = remember { PreviewUiStateHolder() }
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val allTracks by viewModel.allTracks.collectAsState()
    val excludedTracks by viewModel.excludedTracks.collectAsState()
    val recentlyAdded by viewModel.recentlyAdded.collectAsState()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsState()
    val favourites by viewModel.favourites.collectAsState()
    val artists by viewModel.artists.collectAsState()
    val albums by viewModel.albums.collectAsState()
    val userCollections by viewModel.userCollections.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val playbackQueue by viewModel.playbackQueue.collectAsState()
    val scanStatus by viewModel.scanStatus.collectAsState()
    val moodCollections by viewModel.moodCollections.collectAsState()
    val trackAnalyses by viewModel.trackAnalyses.collectAsState()
    val analysisStatus by viewModel.analysisStatus.collectAsState()
    val recommendations by viewModel.recommendations.collectAsState()
    val skipFeedback by viewModel.skipFeedback.collectAsState()
    val eqState by viewModel.equalizerState.collectAsState()
    val visualizerFrame by viewModel.visualizerFrame.collectAsState()
    val audioSessionId by viewModel.audioSessionId.collectAsState()

    var hasRecordAudio by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasRecordAudio = granted
    }

    val reducedMotion = remember {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.releaseVisualizer()
            } else if (event == Lifecycle.Event.ON_RESUME) {
                hasRecordAudio = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                viewModel.updateVisualizer(
                    audioSessionId = audioSessionId,
                    isPlaying = playbackState.isPlaying,
                    enabled = uiState.edgeVisualizerEnabled,
                    hasPermission = hasRecordAudio,
                    reducedMotion = reducedMotion
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.releaseVisualizer()
        }
    }

    LaunchedEffect(audioSessionId, playbackState.isPlaying, uiState.edgeVisualizerEnabled, hasRecordAudio) {
        viewModel.updateVisualizer(
            audioSessionId = audioSessionId,
            isPlaying = playbackState.isPlaying,
            enabled = uiState.edgeVisualizerEnabled,
            hasPermission = hasRecordAudio,
            reducedMotion = reducedMotion
        )
    }

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionsToRequest = remember {
        buildList {
            add(audioPermission)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val audioGranted = result[audioPermission] == true
        viewModel.onAudioPermissionResult(audioGranted)
    }

    LaunchedEffect(Unit) {
        val hasAudio = ContextCompat.checkSelfPermission(
            context,
            audioPermission
        ) == PackageManager.PERMISSION_GRANTED
        if (hasAudio) {
            viewModel.onAudioPermissionResult(true)
        } else {
            permissionLauncher.launch(permissionsToRequest)
        }
    }

    val analysedCount = remember(trackAnalyses) {
        trackAnalyses.values.count { it.status == AnalysisStatus.ANALYSED }
    }
    LaunchedEffect(allTracks.size, analysedCount) {
        if (allTracks.isNotEmpty()) {
            viewModel.refreshRecommendations()
        }
    }

    val requestScanOrPermission: () -> Unit = {
        val hasAudio = ContextCompat.checkSelfPermission(
            context,
            audioPermission
        ) == PackageManager.PERMISSION_GRANTED
        if (hasAudio) {
            viewModel.triggerScanNow()
        } else {
            permissionLauncher.launch(permissionsToRequest)
        }
    }

    var moodTargetTrack by remember { mutableStateOf<Track?>(null) }
    var trashTarget by remember { mutableStateOf<Pair<Track, Pair<String, String>?>?>(null) }
    var deviceDeleteConfirmTrack by remember { mutableStateOf<Track?>(null) }
    var pendingDeviceDeleteTrack by remember { mutableStateOf<Track?>(null) }

    val deleteRequestLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val target = pendingDeviceDeleteTrack
        pendingDeviceDeleteTrack = null
        if (result.resultCode == Activity.RESULT_OK && target != null) {
            viewModel.finalizeDeletedTrack(target.id)
            Toast.makeText(context, "Deleted \"${target.title}\" from device.", Toast.LENGTH_SHORT).show()
        } else if (target != null) {
            Toast.makeText(context, "Deletion cancelled. Audio file was kept.", Toast.LENGTH_SHORT).show()
        }
    }

    val launchDeviceDelete: (Track) -> Unit = { track ->
        val uri = track.contentUri?.toUri()
        if (uri == null) {
            Toast.makeText(context, "Cannot delete: missing file URI.", Toast.LENGTH_SHORT).show()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val pendingIntent = MediaStore.createDeleteRequest(context.contentResolver, listOf(uri))
                pendingDeviceDeleteTrack = track
                deleteRequestLauncher.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
            }.onFailure {
                pendingDeviceDeleteTrack = null
                Toast.makeText(context, "Unable to request file deletion.", Toast.LENGTH_SHORT).show()
            }
        } else {
            try {
                val deletedRows = context.contentResolver.delete(uri, null, null)
                if (deletedRows > 0) {
                    viewModel.finalizeDeletedTrack(track.id)
                    Toast.makeText(context, "Deleted \"${track.title}\" from device.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Audio file could not be deleted.", Toast.LENGTH_SHORT).show()
                }
            } catch (sec: SecurityException) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && sec is RecoverableSecurityException) {
                    pendingDeviceDeleteTrack = track
                    deleteRequestLauncher.launch(
                        IntentSenderRequest.Builder(sec.userAction.actionIntent.intentSender).build()
                    )
                } else {
                    Toast.makeText(context, "Permission denied to delete file.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val showPrimaryChrome = currentRoute in primaryTabRoutes
    val showMiniPlayer = currentRoute in routesWithMiniPlayer

    val navigateTab: (VaniDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openNowPlaying: () -> Unit = {
        navController.navigate(VaniDestination.NowPlaying.route) {
            launchSingleTop = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VaniTheme.colors.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (showPrimaryChrome) {
                VaniLiveNotchHeader(
                    enabled = uiState.liveNotchEnabled,
                    isExpanded = uiState.isLiveNotchExpanded,
                    isPlaying = playbackState.isPlaying,
                    currentTrack = playbackState.currentTrack,
                    trackCount = allTracks.size,
                    onToggleExpand = { uiState.toggleLiveNotch() },
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onSkipPrevious = { viewModel.skipPrevious() },
                    onSkipNext = { viewModel.skipNext() }
                )
            }

            NavHost(
                navController = navController,
                startDestination = VaniDestination.HomeDiscover.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(VaniDestination.HomeDiscover.route) {
                    HomeDiscoverScreen(
                        allTracks = allTracks,
                        recentlyPlayed = recentlyPlayed,
                        recentlyAdded = recentlyAdded,
                        recommendations = recommendations,
                        playbackState = playbackState,
                        scanStatus = scanStatus,
                        onRequestScan = requestScanOrPermission,
                        onOpenSearch = { navController.navigate(VaniDestination.Search.route) },
                        onOpenNowPlaying = openNowPlaying,
                        onOpenQueue = { navigateTab(VaniDestination.UpNextQueue) },
                        onPlayTrack = { viewModel.playTrack(it) },
                        onPlayRecommendation = { viewModel.playRecommendedTrack(it) },
                        onPlayQueue = { tracks, idx -> tracks.getOrNull(idx)?.let { viewModel.playTrack(it) } },
                        onRequestChangeMood = { moodTargetTrack = it },
                        onRequestTrashTrack = { trashTarget = it to null }
                    )
                }

                composable(VaniDestination.NowPlaying.route) {
                    val curTrack = playbackState.currentTrack
                    val isFav = curTrack != null && favourites.any { it.id == curTrack.id }
                    NowPlayingScreen(
                        playbackState = playbackState,
                        trackAnalysis = curTrack?.let { trackAnalyses[it.id] },
                        queueSize = playbackQueue.size,
                        isFavourite = isFav,
                        onBack = { navController.popBackStack() },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onSkipNext = { viewModel.skipNext() },
                        onSkipPrevious = { viewModel.skipPrevious() },
                        onSeekTo = { viewModel.seekTo(it) },
                        onToggleShuffle = { viewModel.toggleShuffle() },
                        onCycleRepeat = { viewModel.cycleRepeatMode() },
                        onToggleFavourite = { viewModel.toggleFavourite(it) },
                        onOpenEqualizer = { navController.navigate(VaniDestination.Equalizer.route) },
                        onOpenAiDiscover = { navigateTab(VaniDestination.AiDiscover) },
                        onOpenQueue = { navigateTab(VaniDestination.UpNextQueue) },
                        onRequestChangeMood = { moodTargetTrack = it },
                        onRequestTrashTrack = { trashTarget = it to null }
                    )
                }

                composable(VaniDestination.Library.route) {
                    LibraryScreen(
                        uiState = uiState,
                        allTracks = allTracks,
                        artists = artists,
                        albums = albums,
                        favourites = favourites,
                        moodCollections = moodCollections,
                        analysisStatus = analysisStatus,
                        userCollections = userCollections,
                        onCreateCollection = { viewModel.createUserCollection(it) },
                        onPlayQueue = { tracks, idx -> tracks.getOrNull(idx)?.let { viewModel.playTrack(it) } },
                        onOpenSearch = { navController.navigate(VaniDestination.Search.route) },
                        onOpenMoodCollection = { category ->
                            navController.navigate(
                                VaniDestination.MoodCollectionDetails.createRoute(category)
                            )
                        },
                        onOpenUserCollection = { id ->
                            navController.navigate(
                                VaniDestination.MyCollectionDetails.createRoute(id)
                            )
                        },
                        onRequestChangeMood = { moodTargetTrack = it },
                        onRequestTrashTrack = { trashTarget = it to null }
                    )
                }

                composable(
                    route = VaniDestination.MoodCollectionDetails.route,
                    arguments = listOf(navArgument("category") { type = NavType.StringType })
                ) { entry ->
                    val name = entry.arguments?.getString("category") ?: MoodCategory.MELANCHOLIC.name
                    val category = runCatching { MoodCategory.valueOf(name) }
                        .getOrDefault(MoodCategory.MELANCHOLIC)
                    val moodCol = moodCollections.firstOrNull { it.category == category }
                    if (moodCol != null) {
                        MoodCollectionDetailsScreen(
                            moodCollection = moodCol,
                            onBack = { navController.popBackStack() },
                            onPlayQueue = { tracks, idx -> viewModel.playQueue(tracks, idx) },
                            onRequestChangeMood = { moodTargetTrack = it },
                            onRequestTrashTrack = { trashTarget = it to null }
                        )
                    }
                }

                composable(
                    route = VaniDestination.MyCollectionDetails.route,
                    arguments = listOf(navArgument("collectionId") { type = NavType.StringType })
                ) { entry ->
                    val id = entry.arguments?.getString("collectionId").orEmpty()
                    val collection by viewModel.observeUserCollection(id).collectAsState(initial = null)
                    MyCollectionDetailsScreen(
                        collection = collection,
                        allTracks = allTracks,
                        onBack = { navController.popBackStack() },
                        onPlayQueue = { tracks, idx -> viewModel.playQueue(tracks, idx) },
                        onRename = { newTitle -> viewModel.renameUserCollection(id, newTitle) },
                        onDelete = { viewModel.deleteUserCollection(id) },
                        onAddTrack = { trackId -> viewModel.addTrackToCollection(id, trackId) },
                        onRemoveTrack = { trackId -> viewModel.removeTrackFromCollection(id, trackId) },
                        onMoveTrack = { from, to -> viewModel.moveTrackInCollection(id, from, to) },
                        onRequestChangeMood = { moodTargetTrack = it },
                        onRequestTrashTrack = { track ->
                            trashTarget = track to (collection?.let { it.id to it.title })
                        }
                    )
                }

                composable(VaniDestination.AiDiscover.route) {
                    AiDiscoverScreen(
                        currentTrack = playbackState.currentTrack,
                        allTracks = allTracks,
                        analyses = trackAnalyses,
                        analysisStatus = analysisStatus,
                        recommendations = recommendations,
                        onPlayRecommendation = { viewModel.playRecommendedTrack(it) },
                        onOpenQueue = { navigateTab(VaniDestination.UpNextQueue) }
                    )
                }

                composable(VaniDestination.UpNextQueue.route) {
                    UpNextQueueScreen(
                        playbackState = playbackState,
                        recommendations = recommendations,
                        skipFeedback = skipFeedback,
                        queue = playbackQueue,
                        onRefreshRecommendations = { viewModel.refreshRecommendations() },
                        onSkipRecommendation = { viewModel.skipRecommendedTrack(it) },
                        onPlayRecommendation = { viewModel.playRecommendedTrack(it) },
                        onJumpToIndex = { viewModel.jumpToQueueIndex(it) },
                        onRemoveIndex = { viewModel.removeFromQueue(it) },
                        onOpenNowPlaying = openNowPlaying,
                        onRequestChangeMood = { moodTargetTrack = it },
                        onRequestTrashTrack = { trashTarget = it to null }
                    )
                }

                composable(VaniDestination.Search.route) {
                    SearchScreen(
                        query = searchQuery,
                        results = searchResults,
                        recentSearches = recentSearches,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        onSubmitSearch = { viewModel.submitSearch(it) },
                        onRemoveRecentSearch = { viewModel.removeRecentSearch(it) },
                        onPlayQueue = { tracks, idx -> tracks.getOrNull(idx)?.let { viewModel.playTrack(it) } },
                        onBack = { navController.popBackStack() },
                        onRequestChangeMood = { moodTargetTrack = it },
                        onRequestTrashTrack = { trashTarget = it to null }
                    )
                }

                composable(VaniDestination.Equalizer.route) {
                    EqualizerScreen(
                        eqState = eqState,
                        currentTrack = playbackState.currentTrack,
                        isPlaying = playbackState.isPlaying,
                        onSetEnabled = { viewModel.setEqEnabled(it) },
                        onSelectPreset = { viewModel.selectEqPreset(it) },
                        onSetBandGain = { idx, g -> viewModel.setEqBandGain(idx, g) },
                        onSetBassBoost = { viewModel.setEqBassBoost(it) },
                        onSetTrebleAir = { viewModel.setEqTrebleAir(it) },
                        onReset = { viewModel.resetEqualizer() },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(VaniDestination.Settings.route) {
                    val hasOverlay by LiveNotchOverlayBridge.hasOverlayPermission.collectAsState()
                    SettingsScreen(
                        uiState = uiState,
                        allTracks = allTracks,
                        excludedTracks = excludedTracks,
                        analyses = trackAnalyses,
                        eqState = eqState,
                        scanStatus = scanStatus,
                        analysisStatus = analysisStatus,
                        hasOverlayPermission = hasOverlay,
                        onScanNow = requestScanOrPermission,
                        onRescanMoods = { viewModel.rescanAllMoods() },
                        onToggleLiveNotch = { enabled ->
                            uiState.liveNotchEnabled = enabled
                            LiveNotchOverlayBridge.isLiveNotchEnabled.value = enabled
                            if (enabled) LiveNotchOverlayBridge.isDismissedByUser.value = false
                        },
                        onOpenOverlaySettings = {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        },
                        onOpenHyperOsSettings = {
                            val miuiIntent = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                                putExtra("extra_pkgname", context.packageName)
                            }
                            val launched = runCatching { context.startActivity(miuiIntent) }.isSuccess
                            if (!launched) {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                )
                            }
                        },
                        onToggleVisualizer = { enabled ->
                            uiState.edgeVisualizerEnabled = enabled
                            if (enabled && !hasRecordAudio) {
                                recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        onRestoreTrack = { viewModel.restoreTrack(it) },
                        onOpenEqualizer = { navController.navigate(VaniDestination.Equalizer.route) }
                    )
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            if (showMiniPlayer) {
                VaniMiniPlayer(
                    track = playbackState.currentTrack,
                    elapsedLabel = playbackState.elapsedLabel,
                    isPlaying = playbackState.isPlaying,
                    onOpenNowPlaying = openNowPlaying,
                    onTogglePlayPause = { viewModel.togglePlayPause() }
                )
            }
            if (showPrimaryChrome) {
                VaniBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = navigateTab
                )
            }
        }

        VaniEdgeVisualizerShell(
            enabled = uiState.edgeVisualizerEnabled,
            frame = visualizerFrame
        )

        moodTargetTrack?.let { target ->
            VaniChangeMoodDialog(
                track = target,
                analysisSummary = trackAnalyses[target.id],
                onConfirmMood = { selected ->
                    viewModel.setManualMood(target.id, selected)
                    moodTargetTrack = null
                },
                onResetToAi = {
                    viewModel.setManualMood(target.id, null)
                    moodTargetTrack = null
                },
                onDismiss = { moodTargetTrack = null }
            )
        }

        trashTarget?.let { (target, playlistInfo) ->
            VaniDeleteTrackDialog(
                track = target,
                playlistTitle = playlistInfo?.second,
                onRemoveFromPlaylist = playlistInfo?.let { (colId, _) ->
                    {
                        viewModel.removeTrackFromCollection(colId, target.id)
                        trashTarget = null
                    }
                },
                onRemoveFromVani = {
                    viewModel.excludeTrack(target.id)
                    trashTarget = null
                },
                onDeleteFromDevice = {
                    trashTarget = null
                    deviceDeleteConfirmTrack = target
                },
                onDismiss = { trashTarget = null }
            )
        }

        deviceDeleteConfirmTrack?.let { target ->
            VaniDeviceDeleteConfirmDialog(
                track = target,
                onConfirmDelete = {
                    deviceDeleteConfirmTrack = null
                    launchDeviceDelete(target)
                },
                onDismiss = { deviceDeleteConfirmTrack = null }
            )
        }

        VaniSplashOverlay(reducedMotion = reducedMotion)
    }
}
