package com.aura.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SlidersHorizontal
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.player.audio.PlayerController
import com.aura.player.data.AuraState
import com.aura.player.data.RepeatMode
import com.aura.player.data.Tab
import kotlinx.coroutines.delay

/**
 * Каркас приложения: шапка, навигация (сайдбар / нижняя панель),
 * контент-вкладки, плеер-бар, правая панель, оверлеи.
 */
@Composable
fun Shell(
    state: AuraState,
    controller: PlayerController,
    onPickFiles: () -> Unit,
    onCheckUpdate: () -> Unit
) {
    val p = LocalPalette.current
    var fullscreen by remember { mutableStateOf(false) }
    var showEq by remember { mutableStateOf(false) }
    var showCreatePl by remember { mutableStateOf(false) }

    // тост
    val toast = state.toast
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2200)
            state.toast = null
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(p.bg)) {
        val compact = maxWidth < 840.dp
        val showThemes = maxWidth >= 640.dp
        val expanded = maxWidth >= 1180.dp

        Column(Modifier.fillMaxSize()) {
            Row(Modifier.weight(1f).fillMaxWidth()) {
                if (!compact) {
                    Sidebar(
                        state = state,
                        onNewPlaylist = { showCreatePl = true },
                        onPickFiles = onPickFiles
                    )
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    TopBar(
                        state = state,
                        showThemes = showThemes,
                        onOpenEq = { showEq = true }
                    )
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (state.tab) {
                            Tab.WAVE -> WaveScreen(state, controller, onOpenPlaylist = {
                                state.playlistId = it; state.tab = Tab.PLAYLIST
                            })
                            Tab.SEARCH -> SearchScreen(state, controller)
                            Tab.COLLECTION -> CollectionScreen(state, controller, onOpenPlaylist = {
                                state.playlistId = it; state.tab = Tab.PLAYLIST
                            })
                            Tab.FOCUS -> FocusScreen(state, controller)
                            Tab.STATS -> StatsScreen(state, onCheckUpdate)
                            Tab.PLAYLIST -> PlaylistScreen(state, controller, onBack = {
                                state.tab = Tab.COLLECTION
                            })
                        }
                    }
                }
                if (expanded && state.rightPanelOpen) {
                    RightPanel(state, controller)
                }
            }
            PlayerBar(
                state = state,
                controller = controller,
                compact = compact,
                onFullscreen = { fullscreen = true }
            )
            if (compact) {
                BottomNav(state)
            }
        }

        if (fullscreen) {
            FullscreenOverlay(state, controller, onClose = { fullscreen = false })
        }
        if (showEq) {
            EqModal(state, controller, onClose = { showEq = false })
        }
        if (showCreatePl) {
            CreatePlaylistDialog(
                state = state,
                onClose = { showCreatePl = false }
            )
        }

        // Тост (fade-in снизу, над плеер-баром)
        toast?.let { msg ->
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (compact) 148.dp else 96.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(p.bgElevated)
                        .border(1.dp, p.lineStrong, RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(msg, color = p.text, fontSize = 13.sp)
                }
            }
        }
    }
}

// ---------------- Шапка ----------------

@Composable
private fun TopBar(state: AuraState, showThemes: Boolean, onOpenEq: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // поиск
        Box(
            Modifier
                .weight(1f)
                .widthIn(max = 360.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.045f))
                .border(1.dp, p.line, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Search, null, tint = p.text3, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (state.searchQuery.isEmpty()) {
                        Text(
                            "Поиск треков, артистов, текста...",
                            color = p.text3, fontSize = 13.sp, maxLines = 1
                        )
                    }
                    androidx.compose.foundation.text.BasicTextField(
                        value = state.searchQuery,
                        onValueChange = { v ->
                            state.searchQuery = v
                            if (v.isNotEmpty() && state.tab != Tab.SEARCH) state.tab = Tab.SEARCH
                        },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = p.text, fontSize = 13.sp
                        ),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(p.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (showThemes) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    com.aura.player.data.ThemeId.VELVET to Color(0xFFFF6B4A),
                    com.aura.player.data.ThemeId.MINT to Color(0xFF2DD4BF),
                    com.aura.player.data.ThemeId.AMBER to Color(0xFFF59E0B)
                ).forEach { (id, c) ->
                    Box(
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(c)
                            .then(
                                if (state.theme == id) Modifier.border(2.dp, p.text, CircleShape)
                                else Modifier
                            )
                            .clickable { state.theme = id; state.saveState() }
                    )
                }
            }
        }
        TopIcon(Icons.Filled.SlidersHorizontal, "Эквалайзер и таймер сна", onOpenEq)
        TopIcon(Icons.Filled.PlaylistPlay, "Текст и очередь") { state.rightPanelOpen = !state.rightPanelOpen }
    }
}

@Composable
private fun TopIcon(icon: ImageVector, cd: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, cd, tint = p.text2, modifier = Modifier.size(18.dp))
    }
}

// ---------------- Сайдбар ----------------

@Composable
private fun Sidebar(state: AuraState, onNewPlaylist: () -> Unit, onPickFiles: () -> Unit) {
    val p = LocalPalette.current
    Column(
        Modifier
            .width(224.dp)
            .fillMaxHeight()
            .background(p.bgSidebar)
            .border(1.dp, p.line)
    ) {
        Row(
            Modifier.height(56.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(p.accent))
            Text("АУРА", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.text)
        }
        NavItem(Icons.Filled.AutoAwesome, "Моя волна", state.tab == Tab.WAVE) {
            state.tab = Tab.WAVE
        }
        NavItem(Icons.Filled.Search, "Поиск", state.tab == Tab.SEARCH) {
            state.tab = Tab.SEARCH
        }
        NavItem(
            Icons.Filled.Favorite, "Коллекция", state.tab == Tab.COLLECTION,
            badge = state.likedIds.size.toString()
        ) { state.tab = Tab.COLLECTION }
        NavItem(Icons.Filled.Headphones, "Фоны", state.tab == Tab.FOCUS) {
            state.tab = Tab.FOCUS
        }
        NavItem(Icons.Filled.BarChart, "Вкус", state.tab == Tab.STATS) {
            state.tab = Tab.STATS
        }

        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "ПЛЕЙЛИСТЫ",
                modifier = Modifier.weight(1f),
                color = p.text3, fontSize = 10.5.sp, letterSpacing = 1.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                Icons.Filled.Add, "Новый плейлист", tint = p.text3,
                modifier = Modifier.size(16.dp).clickable(onClick = onNewPlaylist)
            )
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            state.playlists.forEach { pl ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (state.tab == Tab.PLAYLIST && state.playlistId == pl.id) p.bgActive else Color.Transparent)
                        .clickable { state.playlistId = pl.id; state.tab = Tab.PLAYLIST }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CoverArt(pl.cover, 26.dp)
                    Column(Modifier.weight(1f)) {
                        Text(
                            pl.name, color = p.text, fontSize = 12.5.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${pl.trackIds.size} треков", color = p.text3, fontSize = 10.5.sp
                        )
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onPickFiles)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.Add, null, tint = p.accent, modifier = Modifier.size(15.dp))
            Text("Добавить свой MP3", color = p.text2, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    badge: String? = null,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) p.bgActive else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            icon, null,
            tint = if (active) p.accent else p.text2,
            modifier = Modifier.size(16.dp)
        )
        Text(
            label,
            modifier = Modifier.weight(1f),
            color = if (active) p.text else p.text2,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        badge?.let {
            Text(it, color = p.text3, fontSize = 11.sp)
        }
    }
}

// ---------------- Нижняя навигация (моб.) ----------------

@Composable
private fun BottomNav(state: AuraState) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(p.bgSidebar)
            .border(1.dp, p.line)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        listOf(
            Triple(Icons.Filled.AutoAwesome, "Волна", Tab.WAVE),
            Triple(Icons.Filled.Search, "Поиск", Tab.SEARCH),
            Triple(Icons.Filled.Favorite, "Моя", Tab.COLLECTION),
            Triple(Icons.Filled.Headphones, "Фоны", Tab.FOCUS),
            Triple(Icons.Filled.BarChart, "Вкус", Tab.STATS)
        ).forEach { (icon, label, tab) ->
            val active = state.tab == tab || (tab == Tab.COLLECTION && state.tab == Tab.PLAYLIST)
            Column(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { state.tab = tab }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    icon, label,
                    tint = if (active) p.accent else p.text3,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    label,
                    color = if (active) p.text else p.text3,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// ---------------- Плеер-бар ----------------

@Composable
private fun PlayerBar(
    state: AuraState,
    controller: PlayerController,
    compact: Boolean,
    onFullscreen: () -> Unit
) {
    val p = LocalPalette.current
    val track = state.getTrack(state.currentTrackId) ?: return
    val dur = track.duration.toFloat().coerceAtLeast(1f)

    Column(
        Modifier
            .fillMaxWidth()
            .background(p.bgSidebar)
            .border(1.dp, p.line)
    ) {
        // тонкая линия перемотки по всей ширине (тап = перемотка)
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Color.White.copy(alpha = 0.10f))
                .pointerInput(dur) {
                    detectTapGestures { offset ->
                        controller.seekTo((offset.x / size.width.toFloat()) * dur)
                    }
                }
        ) {
            Box(
                Modifier
                    .fillMaxWidth((state.currentTime / dur).coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(p.accent)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CoverArt(track.cover, 40.dp, Modifier.clickable(onClick = onFullscreen))
            Column(Modifier.weight(1f)) {
                Text(
                    track.title, color = p.text, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (state.activeFocusSoundId != null) "Режим фокуса" else track.artist,
                    color = p.text3, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            // лайк
            Icon(
                if (state.isLiked(track.id)) Icons.Filled.Favorite else androidx.compose.material.icons.Icons.Filled.FavoriteBorder,
                "like",
                tint = if (state.isLiked(track.id)) p.accent else p.text3,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable { controller.toggleLike(track.id) }
                    .padding(6.dp)
            )
            BarIcon(Icons.Filled.SkipPrevious, "prev") { controller.prevTrack() }
            PlayButton(state.isPlaying, { controller.togglePlay() }, size = 38.dp)
            BarIcon(Icons.Filled.SkipNext, "next") { controller.nextTrack() }
            if (!compact) {
                BarIcon(
                    Icons.Filled.Shuffle, "shuffle",
                    tint = if (state.shuffle) p.accent else p.text3
                ) { state.shuffle = !state.shuffle; state.saveState() }
                BarIcon(
                    if (state.repeat == RepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                    "repeat",
                    tint = if (state.repeat != RepeatMode.OFF) p.accent else p.text3
                ) {
                    state.repeat = when (state.repeat) {
                        RepeatMode.OFF -> RepeatMode.ALL
                        RepeatMode.ALL -> RepeatMode.ONE
                        RepeatMode.ONE -> RepeatMode.OFF
                    }
                    state.saveState()
                }
            }
            if (compact) {
                Column(Modifier.weight(1f)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(fmtTime(state.currentTime), color = p.text3, fontSize = 10.sp)
                        Spacer(Modifier.weight(1f))
                        Text(fmtTime(dur), color = p.text3, fontSize = 10.sp)
                    }
                    SlimSlider(state.currentTime / dur, { controller.seekTo(it * dur) })
                }
            } else {
                Text(fmtTime(state.currentTime), color = p.text3, fontSize = 11.sp)
                SliderCompact(state.currentTime / dur, { controller.seekTo(it * dur) })
                Text(fmtTime(dur), color = p.text3, fontSize = 11.sp)
                if (state.isPlaying) EqBars(color = p.accent)
                BarIcon(Icons.Filled.KeyboardArrowDown, "fullscreen", onFullscreen)
            }
        }
    }
}

@Composable
private fun SliderCompact(value: Float, onSeek: (Float) -> Unit) {
    Box(Modifier.width(180.dp), contentAlignment = Alignment.Center) {
        SlimSlider(value, onSeek, Modifier.fillMaxWidth())
    }
}

@Composable
private fun BarIcon(icon: ImageVector, cd: String, tint: androidx.compose.ui.graphics.Color? = null, onClick: () -> Unit) {
    val p = LocalPalette.current
    Icon(
        icon, cd,
        tint = tint ?: p.text2,
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(6.dp)
    )
}


