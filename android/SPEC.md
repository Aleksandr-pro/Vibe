# АУРА — Плеер: спецификация (по HTML-шаблону с Google Drive)

Источник: `Vibe/базовый шаблон.html` (213 КБ) — одностраничное веб-приложение «АУРА — Плеер».
Нативная реализация: Kotlin + Jetpack Compose. Пакет: `com.aura.player`.

## Дизайн-токены (CSS :root / темы)

Общее: фон `--bg`, сайдбар `--bg-sidebar`, elevated `--bg-elevated`, hover `rgba(255,255,255,0.045)`,
active `rgba(255,255,255,0.075)`, линии `--line rgba(255,255,255,0.065)` / `--line-strong rgba(255,255,255,0.12)`,
текст `--text #F2EFF7` / `--text-2 #9C93AE` / `--text-3 #635B74`, акцент `--accent`, `--accent-2`, `--accent-3`,
`--accent-soft` (акцент с прозрачностью 0.14). Шрифт Inter, база 14px, скругления 8-12px.

Темы (переключатель в шапке, 3 кнопки-кружка):
- **velvet / Nocturne Coral**: bg `#0D0B12`, sidebar `#0A080E`, elevated `#171320`, accent `#FF6B4A`, accent-2 `#A78BFA`, accent-3 `#2DD4BF`
- **mint / Bio Mint**: bg `#080E12`, sidebar `#060B0E`, elevated `#101B22`, accent `#2DD4BF`, accent-2 `#38BDF8`, accent-3 `#F472B6`
- **amber / Sunset Amber**: bg `#0E0A08`, sidebar `#0A0706`, elevated `#1A130F`, accent `#F59E0B`, accent-2 `#FB7185`, accent-3 `#34D399`

Компоненты: `accent-play` (кнопка play: фон accent, текст `#0B0810`), `pill` (фильтры, active = accent-soft + accent-рамка),
`track-row` (radius 8, playing = accent-soft фон), `pl-chip`, `slim-range` (ползунок seek, высота 3px, thumb 10px),
`.eq-bars` (3 столбика-визуализатор, анимация), `lyric-line` (active = белый + 600).

## Структура экрана

- **Сайдбар** (десктоп): логотип (точка accent + «АУРА»), навигация: Моя волна (sparkles), Поиск (search),
  Коллекция (heart, бейдж числа лайков), Фоны (headphones), Вкус (bar-chart-2); раздел «Плейлисты» со списком и «+»;
  внизу «Добавить свой MP3» (загрузка файлов).
- **Шапка** (h-56): глобальный поиск «Поиск треков, артистов, текста...», переключатель темы (3 кружка),
  кнопка EQ и таймера сна (sliders-horizontal), кнопка правой панели (panel-right).
- **Мобильная нижняя навигация**: Волна, Поиск, Моя (коллекция), Фоны, Вкус (5 пунктов, иконки+подписи 10px).
- **Правая панель** (xl+): вкладки «Текст» / «Очередь».
- **Плеер-бар** (низ): обложка, название/артист, лайк, play/pause, shuffle, repeat, seek-ползунок, время, визуализатор.
- **Полноэкранный оверлей**: большая обложка, текст песни (клик по строке = перемотка), контролы.

## Экраны (вкладки)

1. **Моя волна (wave)** — персональная лента: пилюли настроений (mood), подборки треков, список треков.
2. **Поиск (search)** — фильтрация по title/artist/album/text (lyrics), «Недавние:» чипы с очисткой, пусто → «Ничего не найдено».
3. **Коллекция (collection)** — субвкладки: likes («Пока пусто — нажми сердечко у трека»), playlists (строки: обложка,
   имя, «N треков • описание», chevron), albums (сетка 2-4 колонки), artists.
4. **Фоны (podcasts)** — FOCUS_SOUNDS: ambient-звуки (Дождь в Токио, …) — {id,title,subtitle,icon,noise}; play → «Режим фокуса».
5. **Вкус (stats)** — статистика: tracksPlayed, minutesListened, moodPlays (столбики по настроениям).
6. **Плейлист (playlist)** — обложка, имя, описание, список треков; создание через модалку («Новый плейлист»).

## Модалки / оверлеи

- **EQ и таймер сна**: вертикальные слайдеры эквалайзера (rotated), пресеты; таймер сна (badge «Сон MM:SS» в шапке,
  по истечении: стоп воспроизведения + тост «Таймер сна сработал»).
- **Новый плейлист**: имя, описание, обложка.
- **Тосты**: fade-in снизу («Добавлено в коллекцию», «Убрано из коллекции», «Добавлено: N»…).

## Данные

Track: `{id, title, artist, album, genre, mood, bpm, duration(сек), cover, baseFreq?, chord?[полутон], waveType?, lyrics:[[ts,text]], objectUrl?}`
- Демо-треки t01..t12 синтезируются Web Audio (baseFreq + аккорд chord, waveType triangle, bpm) — **без аудиофайлов**.
  Примеры: t11 «Тёплый подоконник» / КИОТ ЛОУ-ФАЙ / «Дождь за окном» / Лоу-фай / Фокус / 74bpm / 185s / COVERS.lofi /
  baseFreq 196.00 / chord [0,4,7,11]; t12 «Орбита двоих» / ЛУНА И НЕОНО / «Сумерки над луной» / Инди / Весёлое / 110bpm / 214s /
  COVERS.moon / baseFreq 261.63 / chord [0,4,7,11].
- Локальные MP3: input[type=file] multiple → objectUrl; трек: artist «Мой файл», album «Загрузки», genre «Своё»,
  mood «Ночной драйв», bpm 100, duration 210, cover COVERS.tokyo, lyrics [[0,'Локальный аудиофайл']]; unshift в tracks, плейлист[0] и очередь.
- Стейт (persist в localStorage → в нативе SharedPreferences/JSON): theme, tracks(+local), playlists[{id,name,desc,cover,trackIds}],
  likedIds, queue, currentTrackId, currentTime, isPlaying, shuffle, repeat(off|one|all), searchQuery, recentSearches,
  collectionSubTab, tab, sleepTimerEnds, activeFocusSoundId, stats{tracksPlayed, minutesListened, moodPlays}.

## Поведение плеера

- playTrackById(id, newQueue?): очередь = newQueue или unshift; смена трека → currentTime=0, статистика (+1 трек, +минуты, moodPlays[mood]++).
- togglePlay / nextTrack (shuffle=random из очереди; в конце: repeat off → стоп) / prevTrack (>4с → перемотка в 0) / seekTo.
- Тексты: активная строка подсвечивается по currentTime, клик по строке → seekTo(ts).
- Клавиатура (десктоп): Space play, N/P next/prev, L лайк, M mute, ←/→ ±10с, Esc закрыть.
- Визуализатор `.eq-bars` играет при воспроизведении.

## Обновления (натив)

Проверка `https://api.github.com/repos/Aleksandr-pro/Vibe/releases/latest` → сравнение versionName →
скачивание APK → установка через FileProvider + ACTION_VIEW (REQUEST_INSTALL_PACKAGES).

## CI

GitHub Actions: сборка APK (ubuntu, Java 17, Gradle) на теге → Release с APK; на push/PR — сборка как проверка.
