package com.wally.musesick.ui.components

import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.wally.musesick.R

@OptIn(UnstableApi::class)
@Composable
fun AnimatedAlbumArtwork(
    fallbackImageUrl: String?,
    animatedArtworkUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val animationsEnabled = LocalAnimationsEnabled.current
    var isFirstFrameRendered by remember(animatedArtworkUrl) { mutableStateOf(false) }

    val videoAlpha by animateFloatAsState(
        targetValue = if (animationsEnabled && isFirstFrameRendered && !animatedArtworkUrl.isNullOrBlank()) 1f else 0f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 360 else 0),
        label = "animatedArtworkAlpha"
    )

    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (!fallbackImageUrl.isNullOrEmpty()) {
            AsyncImage(
                model = fallbackImageUrl,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF101012)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Album,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        if (animationsEnabled && !animatedArtworkUrl.isNullOrBlank()) {
            var attachedPlayerView by remember { mutableStateOf<PlayerView?>(null) }
            val exoPlayer = remember(animatedArtworkUrl) {
                ExoPlayer.Builder(context).build().apply {
                    volume = 0f
                    repeatMode = Player.REPEAT_MODE_ONE
                    playWhenReady = true
                    setAudioAttributes(AudioAttributes.DEFAULT, false)
                    trackSelectionParameters = trackSelectionParameters
                        .buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                        .build()
                    val mediaItem = MediaItem.Builder()
                        .setUri(animatedArtworkUrl)
                        .setMimeType(MimeTypes.APPLICATION_M3U8)
                        .build()
                    setMediaItem(mediaItem)
                    prepare()
                }
            }

            DisposableEffect(exoPlayer, lifecycleOwner) {
                val playerListener = object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        isFirstFrameRendered = true
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_READY) {
                            isFirstFrameRendered = true
                        }
                        attachedPlayerView?.let { pv -> pv.post { pv.keepScreenOn = false } }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        attachedPlayerView?.let { pv -> pv.post { pv.keepScreenOn = false } }
                    }

                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                        isFirstFrameRendered = false
                    }
                }
                exoPlayer.addListener(playerListener)

                val lifecycleObserver = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                        Lifecycle.Event.ON_RESUME -> exoPlayer.play()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
                    exoPlayer.removeListener(playerListener)
                    exoPlayer.release()
                }
            }

            AndroidView(
                factory = { ctx ->
                    (LayoutInflater.from(ctx).inflate(
                        R.layout.animated_cover_player_view,
                        null,
                        false
                    ) as PlayerView).apply {
                        keepScreenOn = false
                        player = exoPlayer
                        attachedPlayerView = this
                    }
                },
                update = { view ->
                    attachedPlayerView = view
                    view.keepScreenOn = false
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                onRelease = { view ->
                    if (attachedPlayerView === view) attachedPlayerView = null
                    view.keepScreenOn = false
                    view.player = null
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = videoAlpha }
            )
        }
    }
}
