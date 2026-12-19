package com.aura.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.player.audio.PlayerController
import com.aura.player.data.AuraState
import com.aura.player.data.ImportDraft
import com.aura.player.data.ImportRepository
import com.aura.player.data.Playlist
import com.aura.player.data.RepeatMode
import com.aura.player.data.SearchRepository
import com.aura.player.data.Track

// ---------------- Правая панель: Текст / Очередь ----------------

@Composable
fun RightPanel(state: AuraState, controller: PlayerController) {
    val p = LocalPalette.current
    val track = state.getTrack(state.currentTrackId)

    Column(
        Modifier
            .width(288.dp)
            .fillMaxHeight()
            .background(p.bgSidebar)
            .border(1.dp, p.line)
    ) {
        Row(
            Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            RpTab("Текст", state.rightPanelTab == "lyrics") { state.rightPanelTab = "lyrics" }
            RpTab("Очередь", state.rightPanelTab == "queue") { state.rightPanelTab = "queue" }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))

        if (state.rightPanelTab == "lyrics") {
            val lyrics = track?.lyrics ?: emptyList()
            if (lyrics.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Инструментальный трек", color = p.text3, fontSize = 13.sp)
                }
            } else {
                val activeTs = lyrics.filter { state.currentTime >= it.first }.maxOfOrNull { it.first }
                    ?: lyrics.first().first
                LazyColumn(
                    Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(lyrics) { (ts, line) ->
                        Text(
                            line,
                            color = if (ts == activeTs) p.text else p.text3,
                            fontSize = 15.sp,
                            fontWeight = if (ts == activeTs) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { controller.seekTo(ts.toFloat()) }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(state.queue) { _, id ->
                    val t = state.getTrack(id) ?: return@itemsIndexed
                    val current = id == state.currentTrackId
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (current) p.accentSoft else Color.Transparent)
                            .clickable { controller.playTrackById(id) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CoverArt(t.cover, 32.dp)
                        Column(Modifier.weight(1f)) {
                            Text(
                                t.title, color = p.text, fontSize = 12.5.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                t.artist, color = p.text3, fontSize = 10.5.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (current && state.isPlaying) EqBars(color = p.accent, modifier = Modifier.size(width = 14.dp, height = 12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RpTab(text: String, active: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        Modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(0.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (active) p.text else p.text3,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (active) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .width(36.dp)
                    .height(2.dp)
                    .background(p.accent)
            )
        }
    }
}

// ---------------- Полноэкранный оверлей ----------------

@Composable
fun FullscreenOverlay(state: AuraState, controller: PlayerController, onClose: () -> Unit) {
    val p = LocalPalette.current
    val track = state.getTrack(state.currentTrackId)

    Column(
        Modifier
            .fillMaxSize()
            .background(p.bg)
            .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.statusBars)
            .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Filled.KeyboardArrowDown, "Закрыть", tint = p.text2,
                modifier = Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onClose)
            )
            Text(
                "СЕЙЧАС ИГРАЕТ",
                modifier = Modifier.weight(1f),
                color = p.text3, fontSize = 11.sp, letterSpacing = 1.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (state.isPlaying && state.activeFocusSoundId == null) EqBars(color = p.accent)
        }

        if (track == null) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("Ничего не играет", color = p.text3, fontSize = 14.sp)
            }
            return@Column
        }

        Column(
            Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(18.dp))
            CoverArt(track.cover, 280.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                track.title, color = p.text, fontSize = 24.sp,
                fontWeight = FontWeight.Bold, maxLines = 2
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (state.activeFocusSoundId != null) "Режим фокуса" else "${track.artist} • ${track.album}",
                color = p.text2, fontSize = 14.sp
            )
            Spacer(Modifier.height(6.dp))
            Icon(
                if (state.isLiked(track.id)) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                "like",
                tint = if (state.isLiked(track.id)) p.accent else p.text3,
                modifier = Modifier.size(34.dp).clip(CircleShape)
                    .clickable { controller.toggleLike(track.id) }.padding(6.dp)
            )

            // текст песни
            val lyrics = track.lyrics
            if (lyrics.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                val activeTs = lyrics.filter { state.currentTime >= it.first }.maxOfOrNull { it.first }
                    ?: lyrics.first().first
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(lyrics) { (ts, line) ->
                        Text(
                            line,
                            color = if (ts == activeTs) p.text else p.text3,
                            fontSize = if (ts == activeTs) 22.sp else 19.sp,
                            fontWeight = if (ts == activeTs) FontWeight.SemiBold else FontWeight.Normal,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { controller.seekTo(ts.toFloat()) }
                        )
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
        }

        // контролы
        val dur = track.duration.toFloat().coerceAtLeast(1f)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(fmtTime(state.currentTime), color = p.text3, fontSize = 11.sp)
            SlimSlider(state.currentTime / dur, { controller.seekTo(it * dur) }, Modifier.weight(1f))
            Text(fmtTime(dur), color = p.text3, fontSize = 11.sp)
        }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            FsIcon(Icons.Filled.Shuffle, if (state.shuffle) p.accent else p.text3) {
                state.shuffle = !state.shuffle; state.saveState()
            }
            Spacer(Modifier.width(20.dp))
            FsIcon(Icons.Filled.SkipPrevious, p.text2) { controller.prevTrack() }
            Spacer(Modifier.width(16.dp))
            PlayButton(state.isPlaying, { controller.togglePlay() }, size = 58.dp)
            Spacer(Modifier.width(16.dp))
            FsIcon(Icons.Filled.SkipNext, p.text2) { controller.nextTrack() }
            Spacer(Modifier.width(20.dp))
            FsIcon(
                if (state.repeat == RepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                if (state.repeat != RepeatMode.OFF) p.accent else p.text3
            ) {
                state.repeat = when (state.repeat) {
                    RepeatMode.OFF -> RepeatMode.ALL
                    RepeatMode.ALL -> RepeatMode.ONE
                    RepeatMode.ONE -> RepeatMode.OFF
                }
                state.saveState()
            }
        }
    }
}

@Composable
private fun FsIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, onClick: () -> Unit) {
    Icon(
        icon, null, tint = tint,
        modifier = Modifier.size(34.dp).clip(CircleShape).clickable(onClick = onClick).padding(6.dp)
    )
}

// ---------------- Эквалайзер + таймер сна ----------------

@Composable
fun EqModal(state: AuraState, controller: PlayerController, onClose: () -> Unit) {
    val p = LocalPalette.current

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .padding(20.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(p.bgElevated)
                .border(1.dp, p.lineStrong, RoundedCornerShape(14.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Эквалайзер и таймер сна",
                    modifier = Modifier.weight(1f),
                    color = p.text, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
                Icon(
                    Icons.Filled.Close, "Закрыть", tint = p.text3,
                    modifier = Modifier.size(22.dp).clickable(onClick = onClose)
                )
            }

            // пресеты (с горизонтальным скроллом — не вылезает за рамки)
            PillRow {
                Pill("Плоский", false) {
                    state.eqBass = 1f; state.eqMid = 1f; state.eqTreble = 1f; controller.applyEq()
                }
                Pill("Бас+", false) {
                    state.eqBass = 1.7f; state.eqMid = 1f; state.eqTreble = 0.7f; controller.applyEq()
                }
                Pill("Вокал", false) {
                    state.eqBass = 0.7f; state.eqMid = 1.5f; state.eqTreble = 1.2f; controller.applyEq()
                }
                Pill("Ночь", false) {
                    state.eqBass = 1.2f; state.eqMid = 0.9f; state.eqTreble = 0.6f
                    state.volume = 0.7f; controller.applyEq()
                }
            }

            EqSlider("Бас", state.eqBass) { state.eqBass = it; controller.applyEq() }
            EqSlider("Середина", state.eqMid) { state.eqMid = it; controller.applyEq() }
            EqSlider("Требл", state.eqTreble) { state.eqTreble = it; controller.applyEq() }
            EqSlider("Громкость", state.volume) { state.volume = it; controller.applyEq() }

            Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
            Text("ТАЙМЕР СНА", color = p.text3, fontSize = 10.5.sp, letterSpacing = 1.sp)
            val left = state.sleepTimerEnds?.let { ((it - System.currentTimeMillis()) / 1000).coerceAtLeast(0) }
            PillRow {
                Pill("Выкл", left == null) { controller.setSleepTimer(null) }
                listOf(15, 30, 45, 60).forEach { m ->
                    Pill("$m мин", (left ?: -1) in (m * 60 - 59)..(m * 60)) {
                        controller.setSleepTimer(m * 60)
                    }
                }
            }
            left?.let {
                Text(
                    "Осталось ${fmtTime(it.toFloat())}",
                    color = p.accent, fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
private fun EqSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(label, color = p.text2, fontSize = 12.5.sp, modifier = Modifier.width(84.dp))
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0f..2f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = p.text,
                activeTrackColor = p.accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.14f)
            )
        )
        Text(
            "${(value * 100).toInt()}%",
            color = p.text3, fontSize = 11.sp,
            modifier = Modifier.width(44.dp)
        )
    }
}

// ---------------- Новый плейлист ----------------

@Composable
fun CreatePlaylistDialog(state: AuraState, onClose: () -> Unit) {
    val p = LocalPalette.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(p.bgElevated)
                .border(1.dp, p.lineStrong, RoundedCornerShape(14.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Новый плейлист", color = p.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Название", color = p.text3) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = tfColors()
            )
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Описание (необязательно)", color = p.text3) },
                modifier = Modifier.fillMaxWidth(),
                colors = tfColors()
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                Pill("Отмена", false, onClick = onClose)
                Pill("Создать", true) {
                    if (name.isBlank()) return@Pill
                    val id = "pl" + System.currentTimeMillis()
                    val covers = listOf("tokyo", "lofi", "moon", "sunset", "waves", "retro")
                    state.playlists = state.playlists + Playlist(
                        id, name.trim(), desc.trim(), covers.random(), emptyList()
                    )
                    state.playlistId = id
                    state.tab = com.aura.player.data.Tab.PLAYLIST
                    state.showToast("Плейлист «${name.trim()}» создан")
                    state.saveState()
                    onClose()
                }
            }
        }
    }
}

// ---------------- Импорт плейлиста (Spotify / Deezer по ссылке) ----------------

@Composable
fun ImportDialog(state: AuraState, onClose: () -> Unit) {
    val p = LocalPalette.current
    var url by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf<ImportDraft?>(null) }
    var phase by remember { mutableStateOf("idle") } // idle | fetching | preview | working | error
    var err by remember { mutableStateOf<String?>(null) }
    var done by remember { mutableStateOf(0) }
    var total by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(p.bgElevated)
                .border(1.dp, p.lineStrong, RoundedCornerShape(14.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Импорт плейлиста", color = p.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(
                "Скопируй ссылку на плейлист в Spotify или Deezer, вставь её здесь — " +
                        "треки подберутся в нашем каталоге и появятся в «Коллекции».",
                color = p.text3, fontSize = 13.sp, lineHeight = 18.sp
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Ссылка на плейлист", color = p.text3) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = tfColors()
            )
            err?.let { Text(it, color = Color(0xFFFF7A6B), fontSize = 12.5.sp) }
            if (phase == "fetching") {
                Text("Загружаем список треков…", color = p.text3, fontSize = 13.sp)
            }
            draft?.let { d ->
                Text(
                    d.name, color = p.text, fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text("${d.source} • ${d.tracks.size} треков", color = p.text3, fontSize = 12.sp)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    d.tracks.forEach { t ->
                        Text(
                            if (t.artist.isEmpty()) t.title else "${t.artist} — ${t.title}",
                            color = p.text2, fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (phase == "working") {
                Text(
                    "Сопоставляем с каталогом: $done / $total",
                    color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.Medium
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                Pill("Отмена", false, onClick = onClose)
                when (phase) {
                    "idle", "error" -> Pill("Загрузить", true) {
                        if (url.isBlank()) { err = "Вставь ссылку на плейлист"; return@Pill }
                        err = null
                        draft = null
                        phase = "fetching"
                        scope.launch {
                            runCatching { ImportRepository.fetch(url) }.fold(
                                onSuccess = { draft = it; phase = "preview" },
                                onFailure = {
                                    phase = "error"
                                    val m = it.message ?: ""
                                    err = if (m.startsWith("Поддерживаются") || m.startsWith("Не удалось") ||
                                        m.startsWith("Плейлист") || m.startsWith("Не ")
                                    ) m else "Не удалось загрузить — проверь ссылку и интернет"
                                }
                            )
                        }
                    }

                    "preview" -> Pill("Импортировать (${draft?.tracks?.size ?: 0})", true) {
                        val d = draft ?: return@Pill
                        if (d.tracks.isEmpty()) return@Pill
                        phase = "working"
                        total = d.tracks.size
                        done = 0
                        scope.launch {
                            val matched = ArrayList<Track>()
                            var miss = 0
                            for ((i, t) in d.tracks.withIndex()) {
                                val m = runCatching {
                                    SearchRepository.matchTrack(t.title, t.artist)
                                }.getOrNull()
                                if (m != null) matched += m else miss++
                                done = i + 1
                            }
                            val n = state.addImportedPlaylist(d.name, matched)
                            state.showToast(
                                if (miss == 0) "Импорт готов: $n треков в «${d.name}»"
                                else "Импорт: $n треков, не найдено $miss"
                            )
                            onClose()
                        }
                    }

                    else -> Text("Подожди…", color = p.text3, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun tfColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LocalPalette.current.accent,
    unfocusedBorderColor = LocalPalette.current.line,
    focusedTextColor = LocalPalette.current.text,
    unfocusedTextColor = LocalPalette.current.text,
    cursorColor = LocalPalette.current.accent,
    focusedLabelColor = LocalPalette.current.accent,
    unfocusedLabelColor = LocalPalette.current.text3
)
