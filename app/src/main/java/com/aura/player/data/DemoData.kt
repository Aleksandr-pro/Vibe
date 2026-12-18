package com.aura.player.data

/**
 * Справочные данные приложения: настроения-фильтры и звуки фокуса.
 * Каталог треков и плейлистов пользователь создаёт с нуля — заготовок нет.
 */
object DemoData {

    val FOCUS_SOUNDS: List<FocusSound> = listOf(
        FocusSound("f1", "Дождь в Токио", "Мягкий шум дождя", "cloud-rain", "rain"),
        FocusSound("f2", "Прибой", "Волны океана", "waves", "waves"),
        FocusSound("f3", "Северный лес", "Ветер в соснах", "wind", "wind"),
        FocusSound("f4", "Кофейня", "Гул разговоров", "coffee", "cafe"),
        FocusSound("f5", "Камин", "Треск огня", "flame", "fire")
    )

    val MOODS: List<String> = listOf("Ночной драйв", "Спокойствие", "Весёлое", "Фокус", "Энергия", "Меланхолия")
}
