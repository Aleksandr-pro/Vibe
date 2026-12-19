package com.aura.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.player.audio.PlayerController
import com.aura.player.data.AuraState
import com.aura.player.data.DemoData
import com.aura.player.data.OnlineScope
import com.aura.player.data.OnlineSort
import com.aura.player.data.SearchRepository
import com.aura.player.data.Tab
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Строка пилюль с горизонтальным скроллом — не вылезает за рамки экрана. */
@Composable
fun PillRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

private typealias RowScope = androidx.compose.foundation.layout.RowScope

/** Пустая библиотека: пользователь начинает с нуля. */
@Composable
fun EmptyLibrary(
    onPickFiles: () -> Unit,
    onNewPlaylist: (() -> Unit)? = null,
    onImport: (() -> Unit)? = null
) {
    val p = LocalPalette.current
    Column(
        Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(92.dp).clip(CircleShape).background(p.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.MusicNote, null, tint = p.accent,
                modifier = Modifier.size(42.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text("Пока пусто", color = p.text, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Добавь свои MP3 — они появятся здесь.\n" +
                    "Или ищи онлайн: введи автора или название\nв строке поиска наверху.",
            color = p.text3, fontSize = 14.sp, lineHeight = 21.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Pill("Добавить свой MP3", true, onClick = onPickFiles)
        if (onNewPlaylist != null) {
            Spacer(Modifier.height(10.dp))
            Pill("Новый плейлист", false, onClick = onNewPlaylist)
        }
        if (onImport != null) {
            Spacer(Modifier.height(10.dp))
            Pill("Импорт из Spotify / Deezer", false, onClick = onImport)
        }
    }
}

// ---------------- Моя волна ----------------

@Composable
fun WaveScreen(
    state: AuraState,
    controller: PlayerController,
    onOpenPlaylist: (String) -> Unit,
    onPickFiles: () -> Unit,
    onNewPlaylist: () -> Unit,
    onImport: (() -> Unit)? = null
) {
    val p = LocalPalette.current
    var mood by remember { mutableStateOf<String?>(null) }

    if (state.tracks.isEmpty()) {
        EmptyLibrary(onPickFiles, onNewPlaylist, onImport)
        return
    }

    val filtered = state.tracks.filter { mood == null || it.mood == mood }
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greet = when {
        hour < 6 -> "Доброй ночи"
        hour < 12 -> "Доброе утро"
        hour < 18 -> "Добрый день"
        else -> "Добрый вечер"
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            Text(greet, color = p.text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(
                "Твоя персональная волна • ${state.tracks.size} треков",
                color = p.text3, fontSize = 14.sp
            )
            Spacer(Modifier.height(12.dp))
        }
        item {
            PillRow {
                Pill("Все", mood == null) { mood = null }
                DemoData.MOODS.forEach { m ->
                    Pill(m, mood == m) { mood = if (mood == m) null else m }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        item {
            val hero = filtered.firstOrNull()
            if (hero != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.bgElevated)
                        .border(1.dp, p.line, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CoverArt(hero.cover, 88.dp)
                    Column(Modifier.weight(1f)) {
                        Text("СЕЙЧАС В ЭФИРЕ", color = p.accent, fontSize = 11.sp, letterSpacing = 1.5.sp)
                        Text(
                            hero.title, color = p.text, fontSize = 17.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${hero.artist} • ${hero.genre}",
                            color = p.text2, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(hero.mood, color = p.text3, fontSize = 12.sp, maxLines = 1)
                    }
                    PlayButton(state.isPlaying && state.currentTrackId == hero.id, {
                        if (state.currentTrackId == hero.id && state.isPlaying) controller.togglePlay()
                        else controller.playTrackById(hero.id, filtered.map { it.id })
                    }, size = 48.dp)
                }
                Spacer(Modifier.height(14.dp))
            }
        }
        item {
            SectionTitle("ТРЕКИ ДЛЯ ТЕБЯ")
            Spacer(Modifier.height(6.dp))
        }
        items(filtered.size) { i ->
            val t = filtered[i]
            TrackRow(
                track = t,
                playing = state.currentTrackId == t.id && state.isPlaying,
                liked = state.isLiked(t.id),
                onClick = { controller.playTrackById(t.id, filtered.map { x -> x.id }) },
                onLike = { controller.toggleLike(t.id) }
            )
        }
        if (state.playlists.isNotEmpty()) {
            item {
                Spacer(Modifier.height(14.dp))
                SectionTitle("ПЛЕЙЛИСТЫ")
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.playlists.take(8).forEach { pl ->
                        Column(
                            Modifier
                                .width(120.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenPlaylist(pl.id) }
                        ) {
                            CoverArt(pl.cover, 120.dp, Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Text(
                                pl.name, color = p.text, fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text("${pl.trackIds.size} треков", color = p.text3, fontSize = 11.sp)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

// ---------------- Поиск (локальный + онлайн) ----------------

@Composable
fun SearchScreen(
    state: AuraState,
    controller: PlayerController,
    onPickFiles: () -> Unit,
    onImport: (() -> Unit)? = null
) {
    val p = LocalPalette.current
    val q = state.searchQuery.trim()
    val coroutineScope = rememberCoroutineScope()

    // Дебаунс: запрос в интернет через 450 мс после ввода
    LaunchedEffect(q, state.onlineScope, state.onlineFetchKey) {
        if (q.isEmpty()) {
            state.onlineResults = emptyList()
            state.onlineArtists = emptyList()
            state.onlineArtistView = null
            state.onlineError = false
            state.onlineLoading = false
            return@LaunchedEffect
        }
        state.onlineArtistView = null
        state.onlineLoading = true
        state.onlineError = false
        delay(450)
        try {
            when (state.onlineScope) {
                OnlineScope.TRACKS -> state.onlineResults = SearchRepository.searchTracks(q)
                OnlineScope.ARTISTS -> state.onlineArtists = SearchRepository.searchArtists(q)
            }
        } catch (e: Exception) {
            state.onlineError = true
        } finally {
            state.onlineLoading = false
        }
    }

    val onlineDisplayed = SearchRepository.sort(state.onlineResults, state.onlineSort)
    val artistView = state.onlineArtistView
    val localMatches = if (q.isEmpty()) state.tracks else state.tracks.filter { t ->
        t.title.contains(q, true) || t.artist.contains(q, true) ||
                t.album.contains(q, true) || t.genre.contains(q, true) ||
                t.lyrics.any { it.second.contains(q, true) }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (q.isEmpty()) {
            // ---- пустой запрос: история и моя библиотека ----
            if (state.recentSearches.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Недавние:", color = p.text2, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text(
                            "очистить",
                            color = p.text3, fontSize = 12.sp,
                            modifier = Modifier.clickable {
                                state.recentSearches = emptyList(); state.saveState()
                            }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    PillRow {
                        state.recentSearches.take(8).forEach { rs ->
                            Pill(rs, false) { state.searchQuery = rs }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            if (state.tracks.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().height(420.dp)) {
                        EmptyLibrary(onPickFiles, null, onImport)
                    }
                }
            } else {
                item {
                    SectionTitle("ВСЕ ТРЕКИ")
                    Spacer(Modifier.height(6.dp))
                }
                items(localMatches.size) { i ->
                    val t = localMatches[i]
                    TrackRow(
                        track = t,
                        playing = state.currentTrackId == t.id && state.isPlaying,
                        liked = state.isLiked(t.id),
                        onClick = { controller.playTrackById(t.id, localMatches.map { x -> x.id }) },
                        onLike = { controller.toggleLike(t.id) }
                    )
                }
            }
        } else {
            // ---- непустой запрос: онлайн + моя библиотека ----
            item {
                if (artistView != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = p.text2,
                            modifier = Modifier
                                .size(26.dp).clip(CircleShape)
                                .clickable { state.onlineFetchKey++ }
                                .padding(4.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Треки артиста", color = p.text3, fontSize = 11.sp)
                            Text(
                                artistView.name, color = p.text, fontSize = 16.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    PillRow {
                        Pill("Треки", state.onlineScope == OnlineScope.TRACKS) {
                            state.onlineScope = OnlineScope.TRACKS
                        }
                        Pill("Артисты", state.onlineScope == OnlineScope.ARTISTS) {
                            state.onlineScope = OnlineScope.ARTISTS
                        }
                    }
                }
                if (state.onlineScope == OnlineScope.TRACKS || artistView != null) {
                    Spacer(Modifier.height(8.dp))
                    PillRow {
                        Pill("Релевантность", state.onlineSort == OnlineSort.RELEVANCE) {
                            state.onlineSort = OnlineSort.RELEVANCE
                        }
                        Pill("Популярные", state.onlineSort == OnlineSort.POPULAR) {
                            state.onlineSort = OnlineSort.POPULAR
                        }
                        Pill("Новинки", state.onlineSort == OnlineSort.NEWEST) {
                            state.onlineSort = OnlineSort.NEWEST
                        }
                        Pill("А–Я", state.onlineSort == OnlineSort.ALPHA) {
                            state.onlineSort = OnlineSort.ALPHA
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                SectionTitle(
                    when {
                        artistView != null -> "ПЕСНИ АРТИСТА · ПРЕВЬЮ 30 СЕК"
                        state.onlineScope == OnlineScope.ARTISTS -> "ОНЛАЙН · ИСПОЛНИТЕЛИ"
                        else -> "ОНЛАЙН · ПРЕВЬЮ 30 СЕК"
                    }
                )
                Spacer(Modifier.height(6.dp))
                if (state.onlineLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = p.accent, strokeWidth = 2.dp)
                        Text("Ищем музыку…", color = p.text3, fontSize = 13.sp)
                    }
                } else if (state.onlineError) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Не удалось искать — проверь интернет",
                            color = p.text3, fontSize = 13.sp, modifier = Modifier.weight(1f)
                        )
                        Pill("Повторить", false) { state.onlineFetchKey++ }
                    }
                }
            }

            if (!state.onlineLoading && !state.onlineError) {
                if (state.onlineScope == OnlineScope.ARTISTS && artistView == null) {
                    if (state.onlineArtists.isEmpty()) {
                        item { EmptyBox("Исполнители не найдены") }
                    } else {
                        items(state.onlineArtists.size) { i ->
                            ArtistCardRow(state.onlineArtists[i]) {
                                val a = state.onlineArtists[i]
                                state.onlineArtistView = a
                                state.onlineLoading = true
                                state.onlineError = false
                                state.onlineSort = OnlineSort.RELEVANCE
                                coroutineScope.launch {
                                    try {
                                        state.onlineResults = SearchRepository.artistTracks(a)
                                    } catch (e: Exception) {
                                        state.onlineError = true
                                    } finally {
                                        state.onlineLoading = false
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (onlineDisplayed.isEmpty()) {
                        item { EmptyBox("Ничего не найдено онлайн") }
                    } else {
                        items(onlineDisplayed.size) { i ->
                            val t = onlineDisplayed[i]
                            TrackRow(
                                track = t,
                                playing = state.currentTrackId == t.id && state.isPlaying,
                                liked = state.isLiked(t.id),
                                onClick = {
                                    if (state.searchQuery.isNotBlank() &&
                                        !state.recentSearches.contains(state.searchQuery.trim())
                                    ) {
                                        state.recentSearches =
                                            (listOf(state.searchQuery.trim()) + state.recentSearches).take(8)
                                        state.saveState()
                                    }
                                    controller.playTrackById(t.id, onlineDisplayed.map { x -> x.id })
                                },
                                onLike = { controller.toggleLike(t.id) }
                            )
                        }
                    }
                }
            }

            // ---- моя библиотека по тому же запросу ----
            if (artistView == null && state.tracks.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(14.dp))
                    SectionTitle("В МОЕЙ БИБЛИОТЕКЕ")
                    Spacer(Modifier.height(6.dp))
                }
                if (localMatches.isEmpty()) {
                    item { EmptyBox("Нет совпадений в библиотеке") }
                } else {
                    items(localMatches.size) { i ->
                        val t = localMatches[i]
                        TrackRow(
                            track = t,
                            playing = state.currentTrackId == t.id && state.isPlaying,
                            liked = state.isLiked(t.id),
                            onClick = { controller.playTrackById(t.id, localMatches.map { x -> x.id }) },
                            onLike = { controller.toggleLike(t.id) }
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

/** Строка артиста в онлайн-поиске. */
@Composable
private fun ArtistCardRow(a: com.aura.player.data.ArtistResult, onClick: () -> Unit) {
    val p = LocalPalette.current
    val fans = when {
        a.fans >= 1_000_000 -> String.format(java.util.Locale.US, "%.1f млн слушателей", a.fans / 1_000_000.0)
        a.fans >= 1_000 -> "${a.fans / 1000} тыс. слушателей"
        else -> ""
    }
    val subtitle = listOf(a.genre, fans).filter { it.isNotEmpty() }.joinToString(" • ")
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CoverArt(a.pictureUrl ?: "", 48.dp)
        Column(Modifier.weight(1f)) {
            Text(
                a.name, color = p.text, fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                subtitle.ifEmpty { "Онлайн-каталог" },
                color = p.text3, fontSize = 12.5.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Icon(Icons.Filled.ChevronRight, null, tint = p.text3)
    }
}

// ---------------- Коллекция ----------------

@Composable
fun CollectionScreen(
    state: AuraState,
    controller: PlayerController,
    onOpenPlaylist: (String) -> Unit,
    onNewPlaylist: () -> Unit,
    onImport: (() -> Unit)? = null
) {
    val p = LocalPalette.current

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Text("Коллекция", color = p.text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            PillRow {
                Pill("Лайки", state.collectionSubTab == "likes") {
                    state.collectionSubTab = "likes"; state.saveState()
                }
                Pill("Плейлисты", state.collectionSubTab == "playlists") {
                    state.collectionSubTab = "playlists"; state.saveState()
                }
                Pill("Альбомы", state.collectionSubTab == "albums") {
                    state.collectionSubTab = "albums"; state.saveState()
                }
                Pill("Артисты", state.collectionSubTab == "artists") {
                    state.collectionSubTab = "artists"; state.saveState()
                }
                if (onImport != null) {
                    Pill("Импорт", false, onClick = onImport)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        when (state.collectionSubTab) {
            "likes" -> {
                val liked = state.likedIds.mapNotNull { id -> state.getTrack(id) }
                if (liked.isEmpty()) {
                    item { EmptyBox("Пока пусто — нажми сердечко у трека") }
                } else {
                    items(liked.size) { i ->
                        val t = liked[i]
                        TrackRow(
                            track = t,
                            playing = state.currentTrackId == t.id && state.isPlaying,
                            liked = true,
                            onClick = { controller.playTrackById(t.id, liked.map { x -> x.id }) },
                            onLike = { controller.toggleLike(t.id) }
                        )
                    }
                }
            }
            "playlists" -> {
                if (state.playlists.isEmpty()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().padding(top = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Плейлистов пока нет", color = p.text3, fontSize = 13.sp)
                            Pill("Новый плейлист", true, onClick = onNewPlaylist)
                            if (onImport != null) {
                                Pill("Импорт из Spotify / Deezer", false, onClick = onImport)
                            }
                        }
                    }
                } else {
                    items(state.playlists.size) { i ->
                        val pl = state.playlists[i]
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenPlaylist(pl.id) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CoverArt(pl.cover, 44.dp)
                            Column(Modifier.weight(1f)) {
                                Text(pl.name, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${pl.trackIds.size} треков${if (pl.desc.isNotEmpty()) " • ${pl.desc}" else ""}",
                                    color = p.text3, fontSize = 11.5.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.Filled.ChevronRight, null, tint = p.text3)
                        }
                    }
                }
            }
            else -> {
                // альбомы / артисты — сетка карточек
                val byAlbum = state.tracks.groupBy { it.album }
                val byArtist = state.tracks.groupBy { it.artist }
                val source: List<Pair<String, List<com.aura.player.data.Track>>> =
                    if (state.collectionSubTab == "albums") byAlbum.map { it.key to it.value }
                    else byArtist.map { it.key to it.value }
                if (source.isEmpty()) {
                    item {
                        EmptyBox(
                            if (state.collectionSubTab == "albums") "Альбомы появятся после добавления треков"
                            else "Артисты появятся после добавления треков"
                        )
                    }
                }
                val rows = source.chunked(2)
                items(rows.size) { r ->
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rows[r].forEach { (name, ts) ->
                            Column(
                                Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        controller.playTrackById(ts.first().id, ts.map { it.id })
                                    }
                            ) {
                                CoverArt(ts.first().cover, 150.dp, Modifier.fillMaxWidth().height(150.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    name, color = p.text, fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text("${ts.size} треков", color = p.text3, fontSize = 11.sp)
                            }
                        }
                        if (rows[r].size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

// ---------------- Фоны (focus) ----------------

@Composable
fun FocusScreen(state: AuraState, controller: PlayerController) {
    val p = LocalPalette.current

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Фоны", color = p.text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Эмбиент для концентрации, сна и отдыха", color = p.text3, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            if (state.activeFocusSoundId != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(p.accentSoft)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EqBars(color = p.accent)
                    Text("Режим фокуса активен", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Стоп",
                        color = p.accent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { controller.playFocusSound(state.activeFocusSoundId!!) }
                    )
                }
                Spacer(Modifier.height(6.dp))
            }
        }
        val rows = DemoData.FOCUS_SOUNDS.chunked(2)
        items(rows.size) { r ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rows[r].forEach { fs ->
                    val active = state.activeFocusSoundId == fs.id
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) p.accentSoft else p.bgElevated)
                            .border(
                                1.dp,
                                if (active) p.accent else p.line,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { controller.playFocusSound(fs.id) }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(p.accent, p.accent2))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.MusicNote,
                                null, tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(fs.title, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(fs.subtitle, color = p.text3, fontSize = 11.5.sp)
                        if (active) EqBars(color = p.accent)
                    }
                }
                if (rows[r].size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

// ---------------- Вкус (статистика) ----------------

@Composable
fun StatsScreen(state: AuraState, onCheckUpdate: () -> Unit) {
    val p = LocalPalette.current
    val moodPlays = state.stats.moodPlays.filter { it.value > 0 }
    val topMood = moodPlays.maxByOrNull { it.value }?.key
    val maxPlays = moodPlays.values.maxOrNull() ?: 1

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Вкус", color = p.text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Твоя статистика прослушиваний", color = p.text3, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Треков", state.stats.tracksPlayed.toString(), Modifier.weight(1f))
                StatCard("Минут", state.stats.minutesListened.toString(), Modifier.weight(1f))
                StatCard("Топ-настроение", topMood ?: "—", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
        }
        if (moodPlays.isEmpty()) {
            item { EmptyBox("Статистика появится после первых прослушиваний") }
        } else {
            item {
                SectionTitle("НАСТРОЕНИЯ")
                Spacer(Modifier.height(8.dp))
            }
            items(moodPlays.size) { i ->
                val (m, count) = moodPlays.entries.sortedByDescending { it.value }[i]
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(m, color = p.text2, fontSize = 12.5.sp, modifier = Modifier.width(110.dp))
                    Box(
                        Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.07f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(count.toFloat() / maxPlays)
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(p.accent)
                        )
                    }
                    Text(count.toString(), color = p.text3, fontSize = 12.sp, modifier = Modifier.width(28.dp))
                }
            }
        }
        item {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Filled.BarChart, null, tint = p.text3, modifier = Modifier.size(16.dp))
                Text(
                    "Версия ${com.aura.player.BuildConfig.VERSION_NAME}",
                    color = p.text3, fontSize = 12.5.sp,
                    modifier = Modifier.weight(1f)
                )
                Pill("Проверить обновления", false, onClick = onCheckUpdate)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(p.bgElevated)
            .border(1.dp, p.line, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            value, color = p.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(title, color = p.text3, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ---------------- Плейлист ----------------

@Composable
fun PlaylistScreen(state: AuraState, controller: PlayerController, onBack: () -> Unit) {
    val p = LocalPalette.current
    val pl = state.playlists.firstOrNull { it.id == state.playlistId }
    val tracks = pl?.trackIds?.mapNotNull { id -> state.getTrack(id) } ?: emptyList()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = p.text2,
                    modifier = Modifier.size(26.dp).clip(CircleShape).clickable(onClick = onBack).padding(4.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Плейлист", color = p.text2, fontSize = 13.sp)
            }
            Spacer(Modifier.height(14.dp))
            if (pl == null) {
                EmptyBox("Плейлист не найден")
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    CoverArt(pl.cover, 120.dp)
                    Column(Modifier.weight(1f)) {
                        Text(
                            pl.name, color = p.text, fontSize = 20.sp,
                            fontWeight = FontWeight.Bold, maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (pl.desc.isNotEmpty()) {
                            Text(
                                pl.desc, color = p.text2, fontSize = 12.5.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text("${tracks.size} треков", color = p.text3, fontSize = 11.5.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                PillRow {
                    Pill("Играть", true) {
                        tracks.firstOrNull()?.let { controller.playTrackById(it.id, tracks.map { t -> t.id }) }
                    }
                    Pill("Перемешать", false) {
                        state.shuffle = true
                        tracks.randomOrNull()
                            ?.let { controller.playTrackById(it.id, tracks.map { t -> t.id }) }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
        items(tracks.size) { i ->
            val t = tracks[i]
            TrackRow(
                track = t,
                playing = state.currentTrackId == t.id && state.isPlaying,
                liked = state.isLiked(t.id),
                onClick = { controller.playTrackById(t.id, tracks.map { x -> x.id }) },
                onLike = { controller.toggleLike(t.id) }
            )
        }
        if (pl != null && tracks.isEmpty()) {
            item { EmptyBox("В плейлисте пока нет треков") }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}
