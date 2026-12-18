package com.aura.player.data

/**
 * Демо-каталог в духе шаблона: 12 синтезируемых треков + звуки фокуса.
 * Тексты — короткие RU-куплеты для панели «Текст».
 */
object DemoData {

    private fun L(vararg items: Any): List<Pair<Int, String>> {
        val out = ArrayList<Pair<Int, String>>()
        var i = 0
        while (i + 1 < items.size) {
            out.add((items[i] as Int) to (items[i + 1] as String))
            i += 2
        }
        return out
    }

    val TRACKS: List<Track> = listOf(
        Track(
            id = "t01", title = "Неоновый дождь", artist = "АУРА", album = "Ночной город",
            genre = "Синтвейв", mood = "Ночной драйв", bpm = 118, duration = 198,
            cover = "tokyo", baseFreq = 220.0, chord = listOf(0, 3, 7, 10), waveType = "sawtooth",
            lyrics = L(0, "Неон льётся по асфальту вживую", 16, "Город спит, а мы не спим с тобой", 40, "Фары режут ночь на длинные полосы", 72, "И этот ритм не даст нам уснуть")
        ),
        Track(
            id = "t02", title = "Оранжевый закат", artist = "Море Внутри", album = "Прибой",
            genre = "Инди", mood = "Спокойствие", bpm = 96, duration = 221,
            cover = "sunset", baseFreq = 246.94, chord = listOf(0, 4, 7, 9),
            lyrics = L(0, "Солнце тонет в тёплом песке", 20, "Мы считаем волны не спеша", 52, "Закат горит оранжевым огнём", 96, "И время тает за горизонтом")
        ),
        Track(
            id = "t03", title = "Тихий океан", artist = "Море Внутри", album = "Прибой",
            genre = "Эмбиент", mood = "Спокойствие", bpm = 72, duration = 264,
            cover = "waves", baseFreq = 174.61, chord = listOf(0, 5, 7, 12),
            lyrics = L(0, "Тихий океан дышит ровно", 30, "Волны гладят босые ноги", 80, "Глубина хранит все наши слова", 150, "Плывём туда, где тишина")
        ),
        Track(
            id = "t04", title = "Кассета 89", artist = "Ретро Клуб", album = "Плёнка",
            genre = "Синтвейв", mood = "Весёлое", bpm = 124, duration = 187,
            cover = "retro", baseFreq = 261.63, chord = listOf(0, 4, 7, 11), waveType = "square",
            lyrics = L(0, "Нажми play на старой кассете", 14, "Восемьдесят девять вернётся вновь", 42, "Басы стучат по деревянным полам", 88, "Танцуй, пока не села батарейка")
        ),
        Track(
            id = "t05", title = "Северный ветер", artist = "Горный Шум", album = "Высота",
            genre = "Фолк", mood = "Энергия", bpm = 108, duration = 205,
            cover = "wind", baseFreq = 196.0, chord = listOf(0, 4, 7, 12),
            lyrics = L(0, "Северный ветер зовёт вперёд", 22, "Горы отвечают эхом в долине", 60, "Мы идём по краю облаков", 120, "И город внизу как игрушечный")
        ),
        Track(
            id = "t06", title = "Пульс", artist = "КИОТ", album = "Дождь за окном",
            genre = "Лоу-фай", mood = "Фокус", bpm = 84, duration = 232,
            cover = "lofi", baseFreq = 207.65, chord = listOf(0, 3, 7, 10),
            lyrics = L(0, "Пульс тихий, как стук по стеклу", 26, "Строки ложатся ровно в тетрадь", 70, "Мир снаружи растворяется в дымке", 140, "Оставь только ритм и дыхание")
        ),
        Track(
            id = "t07", title = "Голоса ночи", artist = "ЛУНА И НЕОНО", album = "Сумерки над луной",
            genre = "Инди", mood = "Меланхолия", bpm = 88, duration = 246,
            cover = "moon", baseFreq = 233.08, chord = listOf(0, 5, 8, 12),
            lyrics = L(0, "Голоса ночи зовут по имени", 24, "Луна печатает тени на стене", 64, "Я ловлю их на конце нити", 130, "И прячу в карман до утра")
        ),
        Track(
            id = "t08", title = "Дым и кассеты", artist = "Ретро Клуб", album = "Плёнка",
            genre = "Синтвейв", mood = "Ночной драйв", bpm = 130, duration = 176,
            cover = "retro", baseFreq = 293.66, chord = listOf(0, 3, 7, 10), waveType = "sawtooth",
            lyrics = L(0, "Дым и кассеты, город в огне", 12, "Колёса шуршат по мокрой траве", 40, "Мы убегаем от рассвета", 84, "Назад, назад, в восемьдесятые")
        ),
        Track(
            id = "t09", title = "Кофе и дождь", artist = "КИОТ", album = "Дождь за окном",
            genre = "Лоу-фай", mood = "Фокус", bpm = 78, duration = 254,
            cover = "rain", baseFreq = 164.81, chord = listOf(0, 4, 9, 11),
            lyrics = L(0, "Кофе остывает, дождь стучит в стекло", 30, "Страницы шепчут что-то про любовь", 86, "Ты пишешь, я слушаю басы", 160, "И город растворяется в тумане")
        ),
        Track(
            id = "t10", title = "Высота 5000", artist = "Горный Шум", album = "Высота",
            genre = "Фолк", mood = "Энергия", bpm = 114, duration = 199,
            cover = "wind", baseFreq = 220.0, chord = listOf(0, 4, 7, 9), waveType = "triangle",
            lyrics = L(0, "Пять тысяч метров над сомненьями", 18, "Сердце колотится в такт шагам", 56, "Отсюда видно все дороги мира", 118, "Выбери свою — и не оглядывайся")
        ),
        Track(
            id = "t11", title = "Тёплый подоконник", artist = "КИОТ ЛОУ-ФАЙ", album = "Дождь за окном",
            genre = "Лоу-фай", mood = "Фокус", bpm = 74, duration = 185,
            cover = "lofi", baseFreq = 196.0, chord = listOf(0, 4, 7, 11), waveType = "triangle",
            lyrics = L(0, "Инструментальный лоу-фай для учёбы и кода", 55, "Мягкий трек винила и тёплые клавиши", 120, "Время течёт незаметно")
        ),
        Track(
            id = "t12", title = "Орбита двоих", artist = "ЛУНА И НЕОНО", album = "Сумерки над луной",
            genre = "Инди", mood = "Весёлое", bpm = 110, duration = 214,
            cover = "moon", baseFreq = 261.63, chord = listOf(0, 4, 7, 11), waveType = "triangle",
            lyrics = L(0, "Мы летим по своей орбите", 28, "Мимо сонных планет", 58, "Если спросят, где нас искать", 88, "Скажем: там, где розовый свет", 124, "Твой смех звучит громче гитар", 160, "И этот вечер — лучший на свете")
        )
    )

    val FOCUS_SOUNDS: List<FocusSound> = listOf(
        FocusSound("f1", "Дождь в Токио", "Мягкий шум дождя", "cloud-rain", "rain"),
        FocusSound("f2", "Прибой", "Волны океана", "waves", "waves"),
        FocusSound("f3", "Северный лес", "Ветер в соснах", "wind", "wind"),
        FocusSound("f4", "Кофейня", "Гул разговоров", "coffee", "cafe"),
        FocusSound("f5", "Камин", "Треск огня", "flame", "fire")
    )

    val MOODS: List<String> = listOf("Ночной драйв", "Спокойствие", "Весёлое", "Фокус", "Энергия", "Меланхолия")

    val GENRES: List<String> = listOf("Синтвейв", "Инди", "Лоу-фай", "Эмбиент", "Фолк")

    val DEFAULT_PLAYLISTS = listOf(
        Playlist("pl1", "Ночная волна", "Под вечер и в дорогу", "tokyo", listOf("t01", "t08", "t04", "t12")),
        Playlist("pl2", "Для фокуса", "Работа, код, учёба", "lofi", listOf("t06", "t09", "t11", "t03"))
    )
}
