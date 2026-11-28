package com.kibidi.kibidify

import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.kibidi.kibidify.data.model.LyricsLine
import com.kibidi.kibidify.data.model.Song
import com.kibidi.kibidify.data.model.ThemeConfig
import com.kibidi.kibidify.data.remote.LrcLibService
import com.kibidi.kibidify.data.remote.PipedMusicService
import com.kibidi.kibidify.playback.KibidifyPlaybackService
import com.kibidi.kibidify.ui.screens.PlayerScreen
import com.kibidi.kibidify.ui.screens.SearchScreen
import com.kibidi.kibidify.ui.screens.SettingsScreen
import com.kibidi.kibidify.ui.theme.KibidifyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@androidx.annotation.OptIn(UnstableApi::class)
class MainActivity : ComponentActivity() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var currentTab by remember { mutableStateOf(0) } // 0: Player, 1: Search, 2: Settings
            var themeConfig by remember { mutableStateOf(ThemeConfig()) }
            var dynamicColor by remember { mutableStateOf<Color?>(null) }

            var currentSong by remember { mutableStateOf<Song?>(null) }
            var isPlaying by remember { mutableStateOf(false) }
            var currentPositionMs by remember { mutableLongStateOf(0L) }
            var totalDurationMs by remember { mutableLongStateOf(0L) }
            var lyrics by remember { mutableStateOf<List<LyricsLine>>(emptyList()) }

            var searchResults by remember { mutableStateOf<List<Song>>(emptyList()) }
            var isSearching by remember { mutableStateOf(false) }

            val scope = rememberCoroutineScope()

            // Connect to Media3 PlaybackService
            DisposableEffect(Unit) {
                val sessionToken = SessionToken(
                    this@MainActivity,
                    ComponentName(this@MainActivity, KibidifyPlaybackService::class.java)
                )
                controllerFuture = MediaController.Builder(this@MainActivity, sessionToken).buildAsync()
                controllerFuture?.addListener({
                    mediaController = controllerFuture?.get()
                    mediaController?.addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(playing: Boolean) {
                            isPlaying = playing
                        }
                    })
                }, MoreExecutors.directExecutor())

                onDispose {
                    controllerFuture?.let { MediaController.releaseFuture(it) }
                }
            }

            // Real-time position tracking ticker
            LaunchedEffect(isPlaying) {
                while (isActive && isPlaying) {
                    mediaController?.let {
                        currentPositionMs = it.currentPosition
                        totalDurationMs = it.duration.coerceAtLeast(0L)
                    }
                    delay(300)
                }
            }

            // Extract dynamic palette color from album art
            LaunchedEffect(currentSong?.thumbnailUrl) {
                val thumb = currentSong?.thumbnailUrl ?: return@LaunchedEffect
                withContext(Dispatchers.IO) {
                    try {
                        val loader = ImageLoader(this@MainActivity)
                        val req = ImageRequest.Builder(this@MainActivity)
                            .data(thumb)
                            .allowHardware(false)
                            .build()
                        val result = (loader.execute(req) as? SuccessResult)?.drawable
                        val bitmap = (result as? BitmapDrawable)?.bitmap
                        if (bitmap != null) {
                            val palette = Palette.from(bitmap).generate()
                            val dominant = palette.dominantSwatch?.rgb ?: palette.vibrantSwatch?.rgb
                            if (dominant != null) {
                                dynamicColor = Color(dominant)
                            }
                        }
                    } catch (e: Exception) {
                        // Keep fallback color
                    }
                }
            }

            // Fetch synchronized lyrics when song changes
            LaunchedEffect(currentSong?.id) {
                val song = currentSong ?: return@LaunchedEffect
                lyrics = emptyList()
                withContext(Dispatchers.IO) {
                    val res = LrcLibService.getLyrics(song.title, song.artist, song.durationSeconds)
                    if (res != null) {
                        lyrics = res.parseSyncedLines()
                    }
                }
            }

            fun playSelectedSong(song: Song) {
                currentSong = song
                currentPositionMs = 0L
                totalDurationMs = song.durationSeconds * 1000L
                currentTab = 0 // Switch to player tab

                scope.launch {
                    val (streamUrl, _) = PipedMusicService.getStreamAndRelated(song.id)
                    if (streamUrl.isNotEmpty()) {
                        mediaController?.let { controller ->
                            val meta = androidx.media3.common.MediaMetadata.Builder()
                                .setTitle(song.title)
                                .setArtist(song.artist)
                                .setArtworkUri(android.net.Uri.parse(song.thumbnailUrl))
                                .build()
                            val item = androidx.media3.common.MediaItem.Builder()
                                .setUri(streamUrl)
                                .setMediaMetadata(meta)
                                .build()
                            controller.setMediaItem(item)
                            controller.prepare()
                            controller.play()
                        }
                    } else {
                        Toast.makeText(this@MainActivity, "Şarkı akışı yüklenemedi", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            KibidifyTheme(
                themeConfig = themeConfig,
                dynamicPrimaryColor = dynamicColor
            ) {
                Scaffold(
                    bottomBar = {
                        Column {
                            // Persistent Mini-Player Bar (visible on Search and Settings tabs)
                            if (currentTab != 0 && currentSong != null) {
                                MiniPlayerBar(
                                    song = currentSong!!,
                                    isPlaying = isPlaying,
                                    onPlayPause = {
                                        mediaController?.let {
                                            if (it.isPlaying) it.pause() else it.play()
                                        }
                                    },
                                    onClick = { currentTab = 0 }
                                )
                            }

                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp
                            ) {
                                NavigationBarItem(
                                    selected = currentTab == 0,
                                    onClick = { currentTab = 0 },
                                    icon = { Icon(Icons.Default.GraphicEq, contentDescription = "Çalıcı") },
                                    label = { Text("Çalıcı") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentTab == 1,
                                    onClick = { currentTab = 1 },
                                    icon = { Icon(Icons.Default.Search, contentDescription = "Arama") },
                                    label = { Text("Arama") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentTab == 2,
                                    onClick = { currentTab = 2 },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Ayarlar") },
                                    label = { Text("Özelleştir") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                        when (currentTab) {
                            0 -> PlayerScreen(
                                song = currentSong,
                                isPlaying = isPlaying,
                                currentPositionMs = currentPositionMs,
                                totalDurationMs = totalDurationMs,
                                lyrics = lyrics,
                                themeConfig = themeConfig,
                                onPlayPauseToggle = {
                                    mediaController?.let {
                                        if (it.isPlaying) it.pause() else it.play()
                                    }
                                },
                                onSeekTo = { pos -> mediaController?.seekTo(pos) },
                                onSkipNext = { mediaController?.seekToNext() },
                                onSkipPrev = { mediaController?.seekToPrevious() },
                                onSwitchLayout = { newLayout ->
                                    themeConfig = themeConfig.copy(layoutMode = newLayout)
                                }
                            )
                            1 -> SearchScreen(
                                isLoading = isSearching,
                                searchResults = searchResults,
                                onSearch = { q ->
                                    isSearching = true
                                    scope.launch {
                                        searchResults = PipedMusicService.searchSongs(q)
                                        isSearching = false
                                    }
                                },
                                onSongSelected = { song -> playSelectedSong(song) }
                            )
                            2 -> SettingsScreen(
                                themeConfig = themeConfig,
                                onUpdateTheme = { themeConfig = it },
                                onClearCache = {
                                    cacheDir.deleteRecursively()
                                    Toast.makeText(this@MainActivity, "Önbellek temizlendi!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    song: Song,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = song.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(6.dp))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                color = Color.LightGray,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onPlayPause) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
