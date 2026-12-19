package com.aura.player.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

/**
 * Глобальное состояние приложения (аналог state в шаблоне) + сохранение в SharedPreferences.
 */
class AuraState(context: Context) {

    private val prefs = context.getSharedPreferences("aura_state", Context.MODE_PRIVATE)

    var theme by mutableStateOf(ThemeId.VELVET)
    var tab by mutableStateOf(Tab.WAVE)
    var playlistId by mutableStateOf<String?>(null)

    var currentTrackId by mutableStateOf<String?>(null)
    var currentTime by mutableStateOf(0f)
    var isPlaying by mutableStateOf(false)
    var queue by mutableStateOf(listOf<String>())

    var shuffle by mutableStateOf(false)
    var repeat by mutableStateOf(RepeatMode.OFF)

    var likedIds by mutableStateOf(listOf<String>())
    var playlists by mutableStateOf(listOf<Playlist>())
    var localTracks by mutableStateOf(listOf<Track>())

    var searchQuery by mutableStateOf("")
    var recentSearches by mutableStateOf(listOf<String>())
    var collectionSubTab by mutableStateOf("likes") // likes | playlists | albums | artists

    var sleepTimerEnds by mutableStateOf<Long?>(null)
    var activeFocusSoundId by mutableStateOf<String?>(null)

    var stats by mutableStateOf(Stats())

    var rightPanelOpen by mutableStateOf(false)
    var rightPanelTab by mutableStateOf("lyrics") // lyrics | queue

    // Эквалайзер: линейные коэффициенты усиления
    var eqBass by mutableStateOf(1f)
    var eqMid by mutableStateOf(1f)
    var eqTreble by mutableStateOf(1f)
    var volume by mutableStateOf(1f)

    // Тосты
    var toast by mutableStateOf<String?>(null)

    // Онлайн-поиск (не сохраняется — живёт только в памяти сессии)
    var onlineResults by mutableStateOf(listOf<Track>())
    var onlineArtists by mutableStateOf(listOf<ArtistResult>())
    var onlineLoading by mutableStateOf(false)
    var onlineError by mutableStateOf(false)
    var onlineSort by mutableStateOf(OnlineSort.RELEVANCE)
    var onlineScope by mutableStateOf(OnlineScope.TRACKS)
    var onlineArtistView by mutableStateOf<ArtistResult?>(null)
    var onlineFetchKey by mutableStateOf(0)

    /** Каталог: только то, что добавил пользователь. */
    val tracks: List<Track>
        get() = localTracks

    fun getTrack(id: String?): Track? {
        if (id == null) return null
        localTracks.firstOrNull { it.id == id }?.let { return it }
        return onlineResults.firstOrNull { it.id == id }
    }

    fun isLiked(id: String) = likedIds.contains(id)

    /**
     * Импорт плейлиста: треки попадают в онлайн-каталог (с дедупом по id),
     * создаётся локальный плейлист. Онлайн-треки, на которые ссылаются
     * плейлисты/лайки, переживают рестарт — см. saveState/loadState.
     */
    fun addImportedPlaylist(name: String, tracks: List<Track>): Int {
        val have = (localTracks + onlineResults).map { it.id }.toHashSet()
        onlineResults = onlineResults + tracks.filter { it.id !in have }
        val ids = tracks.map { it.id }.distinct()
        val covers = listOf("tokyo", "lofi", "moon", "sunset", "waves", "retro")
        playlists = playlists + Playlist(
            "pl_${System.currentTimeMillis()}",
            name.ifBlank { "Импорт" },
            "Импорт из каталога",
            covers.random(),
            ids
        )
        saveState()
        return ids.size
    }

    private fun trackToJson(t: Track): JSONObject = JSONObject().apply {
        put("id", t.id); put("title", t.title); put("artist", t.artist); put("album", t.album)
        put("genre", t.genre); put("mood", t.mood); put("bpm", t.bpm); put("duration", t.duration)
        put("cover", t.cover); put("uri", t.uri ?: JSONObject.NULL)
        put("releasedAt", t.releasedAt); put("popularity", t.popularity); put("source", t.source)
    }

    private fun trackFromJson(o: JSONObject?): Track? = o?.let { j ->
        runCatching {
            Track(
                id = j.getString("id"),
                title = j.optString("title"),
                artist = j.optString("artist"),
                album = j.optString("album"),
                genre = j.optString("genre"),
                mood = j.optString("mood"),
                bpm = j.optInt("bpm"),
                duration = j.optInt("duration"),
                cover = j.optString("cover"),
                uri = if (j.isNull("uri")) null else j.optString("uri"),
                releasedAt = j.optLong("releasedAt"),
                popularity = j.optInt("popularity"),
                source = j.optString("source", "deezer")
            )
        }.getOrNull()
    }

    fun showToast(msg: String) {
        toast = msg
    }

    // ---------- сохранение ----------

    fun saveState() {
        try {
            val o = JSONObject()
            o.put("theme", theme.name)
            o.put("tab", tab.name)
            o.put("playlistId", playlistId ?: JSONObject.NULL)
            o.put("currentTrackId", currentTrackId ?: JSONObject.NULL)
            o.put("currentTime", currentTime.toDouble())
            o.put("queue", JSONArray(queue))
            o.put("shuffle", shuffle)
            o.put("repeat", repeat.name)
            o.put("likedIds", JSONArray(likedIds))
            o.put("recentSearches", JSONArray(recentSearches))
            o.put("collectionSubTab", collectionSubTab)
            o.put("sleepTimerEnds", sleepTimerEnds ?: JSONObject.NULL)
            o.put("rightPanelOpen", rightPanelOpen)
            o.put("rightPanelTab", rightPanelTab)
            o.put("eqBass", eqBass.toDouble())
            o.put("eqMid", eqMid.toDouble())
            o.put("eqTreble", eqTreble.toDouble())
            o.put("volume", volume.toDouble())

            val st = JSONObject()
            st.put("tracksPlayed", stats.tracksPlayed)
            st.put("minutesListened", stats.minutesListened)
            val mp = JSONObject()
            stats.moodPlays.forEach { (k, v) -> mp.put(k, v) }
            st.put("moodPlays", mp)
            o.put("stats", st)

            val pls = JSONArray()
            playlists.forEach { p ->
                val po = JSONObject()
                po.put("id", p.id); po.put("name", p.name); po.put("desc", p.desc)
                po.put("cover", p.cover); po.put("trackIds", JSONArray(p.trackIds))
                pls.put(po)
            }
            o.put("playlists", pls)

            // онлайн-треки, на которые ссылаются плейлисты/лайки (импорт переживает рестарт)
            val referenced = (likedIds + playlists.flatMap { it.trackIds }).toHashSet()
            val onl = JSONArray()
            onlineResults.filter { referenced.contains(it.id) }.forEach { onl.put(trackToJson(it)) }
            o.put("onlineTracks", onl)

            val lt = JSONArray()
            localTracks.forEach { t ->
                val to = JSONObject()
                to.put("id", t.id); to.put("title", t.title); to.put("artist", t.artist)
                to.put("album", t.album); to.put("genre", t.genre); to.put("mood", t.mood)
                to.put("bpm", t.bpm); to.put("duration", t.duration); to.put("cover", t.cover)
                to.put("uri", t.uri ?: JSONObject.NULL)
                val ly = JSONArray()
                t.lyrics.forEach { (ts, tx) -> ly.put(JSONArray().put(ts).put(tx)) }
                to.put("lyrics", ly)
                lt.put(to)
            }
            o.put("localTracks", lt)

            prefs.edit().putString("state", o.toString()).apply()
        } catch (_: Exception) {
        }
    }

    fun loadState() {
        val s = prefs.getString("state", null) ?: return
        try {
            val o = JSONObject(s)
            theme = runCatching { ThemeId.valueOf(o.getString("theme")) }.getOrDefault(ThemeId.VELVET)
            tab = runCatching { Tab.valueOf(o.getString("tab")) }.getOrDefault(Tab.WAVE)
            playlistId = if (o.isNull("playlistId")) null else o.optString("playlistId")
            currentTrackId = if (o.isNull("currentTrackId")) null else o.optString("currentTrackId")
            currentTime = o.optDouble("currentTime", 0.0).toFloat()
            queue = o.optJSONArray("queue")?.let { arr -> (0 until arr.length()).map { arr.getString(it) } } ?: emptyList()
            shuffle = o.optBoolean("shuffle", false)
            repeat = runCatching { RepeatMode.valueOf(o.getString("repeat")) }.getOrDefault(RepeatMode.OFF)
            likedIds = o.optJSONArray("likedIds")?.let { arr -> (0 until arr.length()).map { arr.getString(it) } } ?: emptyList()
            recentSearches = o.optJSONArray("recentSearches")?.let { arr -> (0 until arr.length()).map { arr.getString(it) } } ?: emptyList()
            collectionSubTab = o.optString("collectionSubTab", "likes")
            sleepTimerEnds = if (o.isNull("sleepTimerEnds")) null else o.optLong("sleepTimerEnds")
            rightPanelOpen = o.optBoolean("rightPanelOpen", false)
            rightPanelTab = o.optString("rightPanelTab", "lyrics")
            eqBass = o.optDouble("eqBass", 1.0).toFloat()
            eqMid = o.optDouble("eqMid", 1.0).toFloat()
            eqTreble = o.optDouble("eqTreble", 1.0).toFloat()
            volume = o.optDouble("volume", 1.0).toFloat()

            o.optJSONObject("stats")?.let { st ->
                val mp = st.optJSONObject("moodPlays")
                val map = mutableMapOf<String, Int>()
                mp?.keys()?.forEach { k -> map[k] = mp.optInt(k) }
                stats = Stats(st.optInt("tracksPlayed"), st.optInt("minutesListened"), map)
            }

            o.optJSONArray("playlists")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val po = arr.getJSONObject(i)
                    val ids = po.optJSONArray("trackIds")
                    Playlist(
                        po.getString("id"), po.getString("name"), po.optString("desc"),
                        po.optString("cover"),
                        ids?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList()
                    )
                }
                playlists = list
            }

            o.optJSONArray("onlineTracks")?.let { arr ->
                val list = (0 until arr.length()).mapNotNull { i -> trackFromJson(arr.optJSONObject(i)) }
                if (list.isNotEmpty()) onlineResults = list
            }

            o.optJSONArray("localTracks")?.let { arr ->
                localTracks = (0 until arr.length()).map { i ->
                    val to = arr.getJSONObject(i)
                    val ly = to.optJSONArray("lyrics")
                    Track(
                        id = to.getString("id"), title = to.getString("title"),
                        artist = to.getString("artist"), album = to.optString("album"),
                        genre = to.optString("genre"), mood = to.optString("mood"),
                        bpm = to.optInt("bpm", 100), duration = to.optInt("duration", 210),
                        cover = to.optString("cover", "tokyo"),
                        uri = if (to.isNull("uri")) null else to.optString("uri"),
                        lyrics = ly?.let { a ->
                            (0 until a.length()).map { j ->
                                val pair = a.getJSONArray(j)
                                pair.getInt(0) to pair.getString(1)
                            }
                        } ?: listOf(0 to "Локальный аудиофайл")
                    )
                }
            }
        } catch (_: Exception) {
        }
    }
}
