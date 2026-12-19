package com.aura.player.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Трек из импортируемого плейлиста (только имя и артист — дальше матчится по каталогу). */
data class ImportTrack(val title: String, val artist: String)

/** Список треков, загруженный по ссылке. */
data class ImportDraft(val source: String, val name: String, val tracks: List<ImportTrack>)

/**
 * Импорт плейлистов по ссылке (без OAuth-ключей):
 *  - Spotify — публичная embed-страница, внутри JSON trackList (title/subtitle);
 *  - Deezer — официальный публичный API /playlist/{id}/tracks.
 * Яндекс.Музыка не поддерживается: их API отдаёт HTTP 451 (юрид. ограничение),
 * а страница плейлиста отдаёт данные только скриптом.
 */
object ImportRepository {

    private val spUrl = Regex("spotify\\.com/(?:[a-z]{2}(?:-[a-z]{2})?/)?playlist/([A-Za-z0-9]{10,})")
    private val spUri = Regex("spotify:playlist:([A-Za-z0-9]{10,})")
    private val dzUrl = Regex("deezer\\.com/(?:[a-z]{2}(?:-[a-z]{2})?/)?playlist/(\\d+)")

    /** Разбирает ссылку и загружает список треков. Бросает IllegalArgumentException с текстом для юзера. */
    suspend fun fetch(rawUrl: String): ImportDraft = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        val sp = spUrl.find(url)?.groupValues?.get(1) ?: spUri.find(url)?.groupValues?.get(1)
        if (sp != null) return@withContext fetchSpotify(sp)
        val dz = dzUrl.find(url)?.groupValues?.get(1)
        if (dz != null) return@withContext fetchDeezer(dz.toLong())
        throw IllegalArgumentException("Поддерживаются ссылки open.spotify.com/playlist/… и deezer.com/playlist/…")
    }

    // ---------- Spotify ----------

    private fun fetchSpotify(id: String): ImportDraft {
        val page = SearchRepository.get("https://open.spotify.com/embed/playlist/$id")
        // «name» рядом с uri плейлиста; экранирование разбираем через JSONObject
        val rawName = Regex("\"name\":\"((?:[^\"\\\\]|\\\\.)*)\",\"uri\":\"spotify:playlist:")
            .find(page)?.groupValues?.get(1)
        val name = rawName?.let { JSONObject("{\"n\":\"$it\"}").optString("n") } ?: "Плейлист Spotify"

        val key = page.indexOf("\"trackList\":[")
        if (key < 0) throw IllegalStateException("Не удалось получить список треков Spotify")
        val open = page.indexOf('[', key)
        val close = matchBracket(page, open)
        val arr = JSONArray(page.substring(open, close + 1))
        val out = ArrayList<ImportTrack>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("entityType").isNotEmpty() && o.optString("entityType") != "track") continue
            val title = o.optString("title")
            if (title.isEmpty()) continue
            out += ImportTrack(title, o.optString("subtitle"))
        }
        if (out.isEmpty()) throw IllegalStateException("Плейлист пуст или недоступен")
        return ImportDraft("Spotify", name, out)
    }

    /** Индекс закрывающей скобки, парной открытой на openIdx (с учётом строк и экранирования). */
    private fun matchBracket(s: String, openIdx: Int): Int {
        var depth = 0
        var inStr = false
        var esc = false
        for (i in openIdx until s.length) {
            val c = s[i]
            if (esc) { esc = false; continue }
            when {
                inStr && c == '\\' -> esc = true
                c == '"' -> inStr = !inStr
                inStr -> {}
                c == '[' || c == '{' -> depth++
                c == ']' || c == '}' -> { depth--; if (depth == 0) return i }
            }
        }
        throw IllegalStateException("Повреждённый ответ Spotify")
    }

    // ---------- Deezer ----------

    private fun fetchDeezer(id: Long): ImportDraft {
        val meta = runCatching {
            JSONObject(SearchRepository.get("https://api.deezer.com/playlist/$id"))
        }.getOrDefault(JSONObject())
        val name = meta.optString("title").ifBlank { "Плейлист Deezer" }
        val body = SearchRepository.get("https://api.deezer.com/playlist/$id/tracks?limit=100")
        val arr = JSONObject(body).optJSONArray("data")
            ?: throw IllegalStateException("Не удалось получить треки Deezer")
        val out = ArrayList<ImportTrack>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val title = o.optString("title")
            if (title.isEmpty()) continue
            out += ImportTrack(title, o.optJSONObject("artist")?.optString("name") ?: "")
        }
        if (out.isEmpty()) throw IllegalStateException("Плейлист пуст или недоступен")
        return ImportDraft("Deezer", name, out)
    }
}
