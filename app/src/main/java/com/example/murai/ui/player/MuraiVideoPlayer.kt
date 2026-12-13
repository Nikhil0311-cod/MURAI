package com.example.murai.ui.player

import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.murai.ui.theme.MuraiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private sealed interface ResolvedVideo {
    data object Resolving : ResolvedVideo
    data class Ready(val uri: Uri) : ResolvedVideo
    data object Unavailable : ResolvedVideo
}

@OptIn(UnstableApi::class)
@Composable
fun MuraiVideoPlayer(
    videoFileName: String,
    experimentTitle: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDark = MuraiTheme.colors.isDarkMode
    val primaryAccent = MuraiTheme.colors.primaryAccent
    val outerShellBg = if (isDark) Color(0xFF131418) else Color(0xFFE5E7EB)
    val innerSurface = if (isDark) Color(0xFF1B1D22) else Color(0xFFFFFFFF)
    val ghostPillBg = if (isDark) Color(0xFF23262E) else Color(0xFFF3F4F6)
    val onSurfaceText = if (isDark) Color(0xFFECEEF2) else Color(0xFF111827)
    val mutedText = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val hairline = if (isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f)

    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var isEnded by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var playerVolume by remember { mutableFloatStateOf(1.0f) }

    BackHandler {
        onBackClick()
    }

    // Resolve and stage asset MP4 into cacheDir so ExoPlayer uses FileDataSource (O(1) random access)
    val resolvedVideo by produceState<ResolvedVideo>(initialValue = ResolvedVideo.Resolving, key1 = videoFileName) {
        value = withContext(Dispatchers.IO) {
            val rawResId = context.resources.getIdentifier(
                videoFileName.substringBefore(".").lowercase(),
                "raw",
                context.packageName
            )
            if (rawResId != 0) {
                return@withContext ResolvedVideo.Ready(
                    Uri.parse("android.resource://${context.packageName}/$rawResId")
                )
            }

            val assetPath = when {
                runCatching { context.assets.list("raw")?.contains(videoFileName) == true }.getOrDefault(false) ->
                    "raw/$videoFileName"
                runCatching { context.assets.list("")?.contains(videoFileName) == true }.getOrDefault(false) ->
                    videoFileName
                else -> null
            } ?: return@withContext ResolvedVideo.Unavailable

            val cacheDir = File(context.cacheDir, "videos").apply { mkdirs() }
            val cachedFile = File(cacheDir, videoFileName)
            val expectedBytes = runCatching {
                context.assets.openFd(assetPath).use { it.length }
            }.getOrDefault(-1L)

            if (!cachedFile.exists() || cachedFile.length() == 0L ||
                (expectedBytes > 0L && cachedFile.length() != expectedBytes)
            ) {
                context.assets.open(assetPath).use { input ->
                    cachedFile.outputStream().buffered(64 * 1024).use { output ->
                        input.copyTo(output, bufferSize = 64 * 1024)
                    }
                }
            }
            ResolvedVideo.Ready(Uri.fromFile(cachedFile))
        }
    }

    val videoUri = (resolvedVideo as? ResolvedVideo.Ready)?.uri

    val exoPlayer: ExoPlayer = remember {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15_000, 50_000, 500, 1_500)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                setAudioAttributes(audioAttributes, true)
                volume = 1.0f
            }
    }

    LaunchedEffect(videoUri) {
        if (videoUri != null) {
            exoPlayer.setMediaItem(MediaItem.fromUri(videoUri))
            exoPlayer.prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
                isEnded = state == Player.STATE_ENDED
                if (state == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(1L)
                }
                if (state == Player.STATE_ENDED) {
                    showControls = true
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        }
    }

    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(3200)
            showControls = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Spacebar && videoUri != null) {
                    if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                    showControls = true
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showControls = !showControls }
    ) {
        when (resolvedVideo) {
            ResolvedVideo.Resolving -> {
                CircularProgressIndicator(
                    color = primaryAccent,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            is ResolvedVideo.Ready -> {
                // Fullscreen hardware-composited SurfaceView without Compose clip overhead
                VideoSurface(
                    exoPlayer = exoPlayer,
                    modifier = Modifier.fillMaxSize()
                )
            }

            ResolvedVideo.Unavailable -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(primaryAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = "Video Unavailable",
                            tint = primaryAccent,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Video File Unavailable",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "No bundled offline video file was found for \"$experimentTitle\" ($videoFileName).",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(0.7f)
                    )
                }
            }
        }

        if (isBuffering && videoUri != null) {
            CircularProgressIndicator(
                color = primaryAccent,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Auto-hiding Floating Concentric Apple-Style Controls Overlay
        androidx.compose.animation.AnimatedVisibility(
            visible = showControls || !isPlaying,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            FullscreenControlsOverlay(
                exoPlayer = exoPlayer,
                experimentTitle = experimentTitle,
                isVideoReady = videoUri != null,
                isPlaying = isPlaying,
                isEnded = isEnded,
                durationMs = durationMs,
                playbackSpeed = playbackSpeed,
                playerVolume = playerVolume,
                primaryAccent = primaryAccent,
                outerShellBg = outerShellBg,
                innerSurface = innerSurface,
                ghostPillBg = ghostPillBg,
                onSurfaceText = onSurfaceText,
                mutedText = mutedText,
                hairline = hairline,
                onBackClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    onBackClick()
                },
                onToggleMute = {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    playerVolume = if (playerVolume > 0f) 0f else 1.0f
                    exoPlayer.volume = playerVolume
                },
                onCycleSpeed = {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    playbackSpeed = when (playbackSpeed) {
                        1.0f -> 1.25f
                        1.25f -> 1.5f
                        1.5f -> 2.0f
                        else -> 1.0f
                    }
                    exoPlayer.setPlaybackSpeed(playbackSpeed)
                }
            )
        }
    }
}

@Composable
private fun FullscreenControlsOverlay(
    exoPlayer: ExoPlayer,
    experimentTitle: String,
    isVideoReady: Boolean,
    isPlaying: Boolean,
    isEnded: Boolean,
    durationMs: Long,
    playbackSpeed: Float,
    playerVolume: Float,
    primaryAccent: Color,
    outerShellBg: Color,
    innerSurface: Color,
    ghostPillBg: Color,
    onSurfaceText: Color,
    mutedText: Color,
    hairline: Color,
    onBackClick: () -> Unit,
    onToggleMute: () -> Unit,
    onCycleSpeed: () -> Unit
) {
    val view = LocalView.current
    var currentPositionMs by remember { mutableLongStateOf(exoPlayer.currentPosition.coerceAtLeast(0L)) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableLongStateOf(0L) }

    // Only tick timeline while overlay is visible and playing -> zero recompositions during fullscreen playback
    LaunchedEffect(isPlaying, isScrubbing) {
        currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
        while (isPlaying && !isScrubbing) {
            delay(500)
            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(20.dp)
    ) {
        // Floating Concentric Top Bar
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(outerShellBg.copy(alpha = 0.92f))
                .border(1.dp, hairline, CircleShape)
                .padding(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(innerSurface.copy(alpha = 0.96f))
                    .border(1.dp, hairline, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(CircleShape)
                        .background(ghostPillBg)
                        .border(1.dp, hairline, CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { onBackClick() }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = primaryAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Back",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryAccent
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = experimentTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurfaceText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 10.dp)
                )
            }
        }

        // Center Floating Transport Pills
        if (isVideoReady) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(innerSurface.copy(alpha = 0.92f))
                        .border(1.dp, hairline, CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                            exoPlayer.seekTo(target)
                            currentPositionMs = target
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay10,
                        contentDescription = "Rewind 10s",
                        tint = onSurfaceText,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(primaryAccent)
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            if (isPlaying) {
                                exoPlayer.pause()
                            } else {
                                if (isEnded) {
                                    exoPlayer.seekTo(0L)
                                    currentPositionMs = 0L
                                }
                                exoPlayer.play()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(innerSurface.copy(alpha = 0.92f))
                        .border(1.dp, hairline, CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(durationMs)
                            exoPlayer.seekTo(target)
                            currentPositionMs = target
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Forward10,
                        contentDescription = "Forward 10s",
                        tint = onSurfaceText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Bottom Floating Concentric Double-Capsule Dock
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(24.dp))
                    .background(outerShellBg.copy(alpha = 0.92f))
                    .border(1.dp, hairline, RoundedCornerShape(24.dp))
                    .padding(5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(19.dp))
                        .background(innerSurface.copy(alpha = 0.96f))
                        .border(1.dp, hairline, RoundedCornerShape(19.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val sliderPos = if (isScrubbing) scrubPositionMs else currentPositionMs
                    Slider(
                        value = sliderPos.toFloat().coerceIn(0f, durationMs.toFloat()),
                        onValueChange = { newValue ->
                            isScrubbing = true
                            scrubPositionMs = newValue.toLong()
                        },
                        onValueChangeFinished = {
                            exoPlayer.seekTo(scrubPositionMs)
                            currentPositionMs = scrubPositionMs
                            isScrubbing = false
                        },
                        valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = primaryAccent,
                            activeTrackColor = primaryAccent,
                            inactiveTrackColor = ghostPillBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ghostPillBg)
                                .border(1.dp, hairline, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${formatTime(sliderPos)} / ${formatTime(durationMs)}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurfaceText,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(CircleShape)
                                    .background(ghostPillBg)
                                    .border(1.dp, hairline, CircleShape)
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .clickable { onToggleMute() }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (playerVolume == 0f) {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    },
                                    contentDescription = "Toggle Mute",
                                    tint = if (playerVolume == 0f) mutedText else primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (playerVolume == 0f) "Muted" else "100%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = onSurfaceText
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(CircleShape)
                                    .background(ghostPillBg)
                                    .border(1.dp, hairline, CircleShape)
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .clickable { onCycleSpeed() }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${playbackSpeed}x",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = onSurfaceText,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun VideoSurface(
    exoPlayer: ExoPlayer,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                keepScreenOn = true
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                setKeepContentOnPlayerReset(true)
            }
        },
        modifier = modifier
    )
}

private fun formatTime(millis: Long): String {
    val totalSeconds = (millis / 1000).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
