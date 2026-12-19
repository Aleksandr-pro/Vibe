package com.aura.player.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.Collator
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import kotlin.math.min

/** Карточка артиста из онлайн-поиска. */
data class ArtistResult(
    val name: String,
    val genre: String = "",
    val fans: Int = 0,
    val pictureUrl: String? = null,
    val itunesId: Long? = null,
    val deezerId: Long? = null
)

enum class OnlineSort { RELEVANCE, POPULAR, NEWEST, ALPHA }
enum class OnlineScope { TRACKS, ARTISTS }

/**
 * Онлайн-поиск музыки. Источники (без ключей и секретов — работает из APK):
 *  - iTunes Search API — каталоги лейблов, релизы, обложки, превью, даты (новизна);
 *  - Deezer Search API — те же каталоги, ранги популярности, слушатели артистов.
 * Spotify требует OAuth-секреты (нельзя вшить в приложение), SeFon.pro не имеет
 * публичного API — поэтому источниками выступают эти два официальных поиска.
 */
object SearchRepository {

    // ---------- публичный API ----------

    suspend fun searchTracks(term: String): List<Track> = coroutineScope {
        val dz = async(Dispatchers.IO) { runCatching { deezerTracks(term) } }
        val it = async(Dispatchers.IO) { runCatching { itunesTracks(term) } }
        val dzRes = dz.await()
        val itRes = it.await()
        if (dzRes.isFailure && itRes.isFailure) throw IllegalStateException("network")
        val merged = ArrayList<Track>()
        merged.addAll(dzRes.getOrDefault(emptyList()))   // Deezer первым — чтобы сохранить rank (популярность)
        merged.addAll(itRes.getOrDefault(emptyList()))
        dedupe(merged)
    }

    suspend fun searchArtists(term: String): List<ArtistResult> = coroutineScope {
        val dz = async(Dispatchers.IO) { runCatching { deezerArtists(term) } }
        val it = async(Dispatchers.IO) { runCatching { itunesArtists(term) } }
        val dzRes = dz.await()
        val itRes = it.await()
        if (dzRes.isFailure && itRes.isFailure) throw IllegalStateException("network")
        val merged = LinkedHashMap<String, ArtistResult>()
        for (a in dzRes.getOrDefault(emptyList()) + itRes.getOrDefault(emptyList())) {
            val key = a.name.trim().lowercase(Locale.ROOT)
            val old = merged[key]
            merged[key] = if (old == null) a else ArtistResult(
                name = old.name,
                genre = old.genre.ifEmpty { a.genre },
                fans = maxOf(old.fans, a.fans),
                pictureUrl = old.pictureUrl ?: a.pictureUrl,
                itunesId = old.itunesId ?: a.itunesId,
                deezerId = old.deezerId ?: a.deezerId
            )
        }
        merged.values.toList()
    }

    /** Все треки артиста: iTunes lookup (до 200) → Deezer top → резерв по имени. */
    suspend fun artistTracks(artist: ArtistResult): List<Track> = coroutineScope {
        val fromItunes = async(Dispatchers.IO) {
            artist.itunesId?.let { id ->
                runCatching { itunesLookup(id) }.getOrDefault(emptyList())
            } ?: emptyList()
        }
        val fromDeezer = async(Dispatchers.IO) {
            artist.deezerId?.let { id ->
                runCatching { deezerTop(id) }.getOrDefault(emptyList())
            } ?: emptyList()
        }
        var list = fromItunes.await() + fromDeezer.await()
        if (list.isEmpty()) {
            list = runCatching { itunesByArtistName(artist.name) }.getOrDefault(emptyList())
        }
        dedupe(list)
    }

    /** Клиентская сортировка результатов (без повторных запросов). */
    fun sort(list: List<Track>, sort: OnlineSort): List<Track> = when (sort) {
        OnlineSort.RELEVANCE -> list
        OnlineSort.POPULAR -> list.sortedByDescending { it.popularity }
        OnlineSort.NEWEST -> list.sortedByDescending { it.releasedAt }
        OnlineSort.ALPHA -> {
            val collator = Collator.getInstance(Locale("ru"))
            list.sortedWith { a, b -> collator.compare(a.title, b.title) }
        }
    }

    /**
     * Точное сопоставление «трек из импортированного плейлиста» → трек каталога.
     * Правило: совпадает артист (полностью или содержится) И название
     * (полностью или содержится, например с версией/ремиксом).
     */
    suspend fun matchTrack(title: String, artist: String): Track? {
        val cands = runCatching { searchTracks("$title $artist") }.getOrDefault(emptyList())
        if (cands.isEmpty()) return null
        val nt = norm(title)
        val na = norm(artist)
        var best: Track? = null
        var bestScore = 0
        for (t in cands) {
            val t1 = norm(t.title)
            val a1 = norm(t.artist)
            val titleOk = t1 == nt || (nt.isNotEmpty() && (t1.contains(nt) || nt.contains(t1)))
            val artistOk = na.isNotEmpty() && (a1 == na || a1.contains(na) || na.contains(a1))
            if (!titleOk || !artistOk) continue
            val score = (if (t1 == nt) 2 else 1) + (if (a1 == na) 2 else 1)
            if (score > bestScore) { bestScore = score; best = t }
        }
        return best
    }

    private fun norm(s: String): String =
        s.lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()

    // ---------- HTTP ----------

    internal fun get(rawUrl: String): String {
        val conn = URL(rawUrl).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 12000
        conn.setRequestProperty("User-Agent", "AuraPlayer/1.2 (Android)")
        try {
            val code = conn.responseCode
            if (code != 200) throw IllegalStateException("HTTP $code")
            return conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
        } finally {
            conn.disconnect()
        }
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    private fun parseDate(s: String): Long = runCatching {
        when {
            s.isEmpty() -> 0L
            s.length >= 19 -> Instant.parse(s).toEpochMilli()
            s.length == 10 -> LocalDate.parse(s).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            else -> 0L
        }
    }.getOrDefault(0L)

    // ---------- iTunes ----------

    private fun itunesTracks(term: String): List<Track> {
        val json = get("https://itunes.apple.com/search?term=${enc(term)}&media=music&entity=song&limit=60")
        val arr = JSONObject(json).optJSONArray("results") ?: return emptyList()
        val out = ArrayList<Track>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("wrapperType") != "track") continue
            val preview = o.optString("previewUrl")
            val title = o.optString("trackName")
            val artist = o.optString("artistName")
            if (preview.isEmpty() || title.isEmpty() || artist.isEmpty()) continue
            val fullSec = (o.optLong("trackTimeMillis") / 1000).toInt()
            out.add(
                Track(
                    id = "on_it_${o.optLong("trackId")}",
                    title = title,
                    artist = artist,
                    album = o.optString("collectionName"),
                    genre = o.optString("primaryGenreName").ifEmpty { "Онлайн" },
                    mood = "Онлайн",
                    bpm = 100,
                    duration = if (fullSec in 1..30) fullSec else 30,
                    cover = o.optString("artworkUrl100"),
                    uri = preview,
                    releasedAt = parseDate(o.optString("releaseDate")),
                    popularity = 0,
                    source = "itunes"
                )
            )
        }
        return out
    }

    private fun itunesLookup(artistId: Long): List<Track> {
        val json = get("https://itunes.apple.com/lookup?id=$artistId&media=music&entity=song&limit=200")
        val arr = JSONObject(json).optJSONArray("results") ?: return emptyList()
        return parseITunesTracks(arr)
    }

    private fun itunesByArtistName(name: String): List<Track> {
        val json = get(
            "https://itunes.apple.com/search?term=${enc(name)}&media=music" +
                    "&entity=song&attribute=artistTerm&limit=200"
        )
        val arr = JSONObject(json).optJSONArray("results") ?: return emptyList()
        val all = parseITunesTracks(arr)
        val exact = all.filter { it.artist.equals(name, ignoreCase = true) }
        return if (exact.isNotEmpty()) exact else all
    }

    private fun parseITunesTracks(arr: org.json.JSONArray): List<Track> {
        val out = ArrayList<Track>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("wrapperType") != "track") continue
            val preview = o.optString("previewUrl")
            val title = o.optString("trackName")
            if (preview.isEmpty() || title.isEmpty()) continue
            val fullSec = (o.optLong("trackTimeMillis") / 1000).toInt()
            out.add(
                Track(
                    id = "on_it_${o.optLong("trackId")}",
                    title = title,
                    artist = o.optString("artistName"),
                    album = o.optString("collectionName"),
                    genre = o.optString("primaryGenreName").ifEmpty { "Онлайн" },
                    mood = "Онлайн",
                    bpm = 100,
                    duration = if (fullSec in 1..30) fullSec else 30,
                    cover = o.optString("artworkUrl100"),
                    uri = preview,
                    releasedAt = parseDate(o.optString("releaseDate")),
                    popularity = 0,
                    source = "itunes"
                )
            )
        }
        return out
    }

    private fun itunesArtists(term: String): List<ArtistResult> {
        val json = get("https://itunes.apple.com/search?term=${enc(term)}&media=music&entity=song&limit=40")
        val arr = JSONObject(json).optJSONArray("results") ?: return emptyList()
        val out = LinkedHashMap<String, ArtistResult>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("wrapperType") != "track") continue
            val name = o.optString("artistName")
            val id = o.optLong("artistId")
            if (name.isEmpty() || id <= 0L) continue
            val key = name.lowercase(Locale.ROOT)
            if (!out.containsKey(key)) {
                out[key] = ArtistResult(
                    name = name,
                    genre = o.optString("primaryGenreName"),
                    pictureUrl = o.optString("artworkUrl100").ifEmpty { null },
                    itunesId = id
                )
            }
        }
        return out.values.toList()
    }

    // ---------- Deezer ----------

    private fun deezerTracks(term: String): List<Track> {
        val json = get("https://api.deezer.com/search/track?q=${enc(term)}&limit=50")
        val arr = JSONObject(json).optJSONArray("data") ?: return emptyList()
        val out = ArrayList<Track>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val preview = o.optString("preview")
            val title = o.optString("title")
            if (preview.isEmpty() || title.isEmpty()) continue
            val artist = o.optJSONObject("artist")?.optString("name") ?: ""
            val album = o.optJSONObject("album")
            val dur = o.optInt("duration", 30)
            out.add(
                Track(
                    id = "on_dz_${o.optLong("id")}",
                    title = title,
                    artist = artist,
                    album = album?.optString("title") ?: "",
                    genre = "Онлайн",
                    mood = "Онлайн",
                    bpm = 100,
                    duration = min(dur, 30),
                    cover = album?.optString("cover_medium") ?: "",
                    uri = preview,
                    releasedAt = parseDate(album?.optString("release_date") ?: ""),
                    popularity = o.optInt("rank", 0),
                    source = "deezer"
                )
            )
        }
        return out
    }

    private fun deezerArtists(term: String): List<ArtistResult> {
        val json = get("https://api.deezer.com/search/artist?q=${enc(term)}&limit=25")
        val arr = JSONObject(json).optJSONArray("data") ?: return emptyList()
        val out = ArrayList<ArtistResult>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("name")
            if (name.isEmpty()) continue
            out.add(
                ArtistResult(
                    name = name,
                    fans = o.optInt("nb_fan", 0),
                    pictureUrl = o.optString("picture_medium").ifEmpty { null },
                    deezerId = o.optLong("id")
                )
            )
        }
        return out
    }

    private fun deezerTop(artistId: Long): List<Track> {
        val json = get("https://api.deezer.com/artist/$artistId/top?limit=100")
        val arr = JSONObject(json).optJSONArray("data") ?: return emptyList()
        val out = ArrayList<Track>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val preview = o.optString("preview")
            val title = o.optString("title")
            if (preview.isEmpty() || title.isEmpty()) continue
            val artist = o.optJSONObject("artist")?.optString("name") ?: ""
            val album = o.optJSONObject("album")
            val dur = o.optInt("duration", 30)
            out.add(
                Track(
                    id = "on_dz_${o.optLong("id")}",
                    title = title,
                    artist = artist,
                    album = album?.optString("title") ?: "",
                    genre = "Онлайн",
                    mood = "Онлайн",
                    bpm = 100,
                    duration = min(dur, 30),
                    cover = album?.optString("cover_medium") ?: "",
                    uri = preview,
                    releasedAt = 0,
                    popularity = o.optInt("rank", 0),
                    source = "deezer"
                )
            )
        }
        return out
    }

    // ---------- утилиты ----------

    private fun dedupe(list: List<Track>): List<Track> {
        val seen = HashSet<String>()
        val out = ArrayList<Track>(list.size)
        for (t in list) {
            val key = t.title.trim().lowercase(Locale.ROOT) + "|" +
                    t.artist.trim().lowercase(Locale.ROOT)
            if (seen.add(key)) out.add(t)
        }
        return out
    }
}
