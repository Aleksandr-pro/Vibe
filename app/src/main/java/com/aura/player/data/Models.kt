package com.aura.player.data

/** Демо-трек синтезируется движком (baseFreq + аккорд) либо играет из локального файла (uri != null). */
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val mood: String,
    val bpm: Int,
    val duration: Int, // секунды
    val cover: String, // ключ обложки
    val baseFreq: Double = 220.0,
    val chord: List<Int> = listOf(0, 4, 7, 11),
    val waveType: String = "triangle",
    val lyrics: List<Pair<Int, String>> = emptyList(), // [секунда, строка]
    val uri: String? = null, // content:// для локальных файлов, https:// для превью
    val releasedAt: Long = 0, // эпоха мс — для сортировки «Новинки»
    val popularity: Int = 0,  // ранг популярности (Deezer) — для сортировки «Популярные»
    val source: String = "local" // local | itunes | deezer
)

data class Playlist(
    val id: String,
    val name: String,
    val desc: String,
    val cover: String,
    val trackIds: List<String>
)

data class Stats(
    val tracksPlayed: Int = 0,
    val minutesListened: Int = 0,
    val moodPlays: Map<String, Int> = emptyMap()
)

data class FocusSound(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String,
    val noise: String // rain | waves | wind | cafe | fire
)

enum class RepeatMode { OFF, ONE, ALL }

enum class Tab(val label: String) {
    WAVE("Моя волна"),
    SEARCH("Поиск"),
    COLLECTION("Коллекция"),
    FOCUS("Фоны"),
    STATS("Вкус"),
    PLAYLIST("Плейлист")
}

enum class ThemeId(val title: String) {
    VELVET("Nocturne Coral"),
    MINT("Bio Mint"),
    AMBER("Sunset Amber")
}
