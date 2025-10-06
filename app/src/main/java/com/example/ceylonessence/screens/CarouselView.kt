package com.example.ceylonessence.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.ceylonessence.data.DataSource

@Composable
fun CarouselView() {
    val items = DataSource.carouselItems
    var currentIndex by remember { mutableStateOf(0) }
    val context = LocalContext.current

    // ExoPlayer instance (kept across recompositions)
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = ExoPlayer.REPEAT_MODE_OFF
            playWhenReady = true
            volume = 0f // 🔇 Mute video
        }
    }

    // Update player when currentItem changes
    LaunchedEffect(currentIndex) {
        val currentItem = items[currentIndex]
        exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(currentItem.videoUrl)))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Add listener to move to next video when one ends
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    currentIndex = (currentIndex + 1) % items.size
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AndroidView(
            factory = {
                PlayerView(it).apply {
                    player = exoPlayer
                    useController = false // hide controls
                    resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .clip(
                    RoundedCornerShape(
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    )
                )
        )

        // Overlay description
        val currentItem = items[currentIndex]
        if (!currentItem.description.isNullOrEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x66000000)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentItem.description,
                    color = Color.White
                )
            }
        }
    }
}
