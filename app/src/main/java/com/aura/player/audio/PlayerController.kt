package com.aura.player.audio

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.aura.player.data.AuraState
import com.aura.player.data.RepeatMode
import com.aura.player.data.Track

/**
 * Контроллер воспроизведения: очередь, shuffle/repeat, таймер сна, статистика,
 * синтез демо-треков, локальные файлы (MediaPlayer), звуки фокуса.
 * (Повторяет поведение audioEngine + playTrackById/nextTrack/prevTrack из шаблона.)
 */
class PlayerController(
    private val context: Context,
    val state: AuraState,
    val synth: SynthEngine
) {
    private val handler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    private var lastTick = 0L

    private val ticker = object : Runnable {
        override fun run() {
            tick()
            handler.postDelayed(this, 250)
        }
    }

    init {
        state.loadState()
        applyEqToSynth()
        handler.post(ticker)
        // онлайн-треки живут только в памяти сессии — чистим очередь от осиротевших id
        state.queue = state.queue.filter { state.getTrack(it) != null }
        if (state.currentTrackId != null && state.getTrack(state.currentTrackId) == null) {
            state.currentTrackId = null
            state.currentTime = 0f
            state.isPlaying = false
        }
        if (state.currentTrackId != null && !state.queue.contains(state.currentTrackId)) {
            state.queue = listOf(state.currentTrackId!!) + state.queue
        }
    }

    // ---------- действия ----------

    fun playTrackById(id: String, newQueue: List<String>? = null) {
        val t = state.getTrack(id) ?: return
        if (!newQueue.isNullOrEmpty()) state.queue = newQueue
        else if (!state.queue.contains(id)) state.queue = listOf(id) + state.queue
        val changed = state.currentTrackId != id
        state.currentTrackId = id
        if (changed) state.currentTime = 0f
        state.isPlaying = true
        state.activeFocusSoundId = null

        startPlayback(t)

        if (changed) {
            state.stats = state.stats.copy(
                tracksPlayed = state.stats.tracksPlayed + 1,
                minutesListened = state.stats.minutesListened + (t.duration / 60),
                moodPlays = state.stats.moodPlays.toMutableMap().apply {
                    put(t.mood, (getOrDefault(t.mood, 0)) + 1)
                }
            )
        }
        state.saveState()
        lastTick = System.currentTimeMillis()
    }

    fun togglePlay() {
        if (state.isPlaying) {
            state.isPlaying = false
            synth.stop()
            pauseLocal()
        } else {
            state.activeFocusSoundId = null
            state.isPlaying = true
            val t = state.getTrack(state.currentTrackId)
            if (t != null) startPlayback(t)
            lastTick = System.currentTimeMillis()
        }
        state.saveState()
    }

    fun nextTrack() {
        val q = state.queue
        if (q.isEmpty()) return
        if (state.shuffle && q.size > 1) {
            val candidates = q.filter { it != state.currentTrackId }
            playTrackById(candidates.random())
            return
        }
        val n = (q.indexOf(state.currentTrackId) + 1) % q.size
        if (n == 0 && state.repeat == RepeatMode.OFF) {
            state.isPlaying = false
            synth.stop()
            stopLocal()
            state.currentTime = 0f
            state.saveState()
            return
        }
        playTrackById(q[n])
    }

    fun prevTrack() {
        if (state.currentTime > 4f) {
            state.currentTime = 0f
            seekLocal(0)
            return
        }
        val q = state.queue
        if (q.isEmpty()) return
        val n = (q.indexOf(state.currentTrackId) - 1 + q.size) % q.size
        playTrackById(q[n])
    }

    fun seekTo(sec: Float) {
        val t = state.getTrack(state.currentTrackId) ?: return
        state.currentTime = sec.coerceIn(0f, t.duration.toFloat())
        seekLocal((state.currentTime * 1000).toInt())
        lastTick = System.currentTimeMillis()
    }

    fun toggleLike(id: String) {
        if (state.isLiked(id)) {
            state.likedIds = state.likedIds - id
            state.showToast("Убрано из коллекции")
        } else {
            state.likedIds = listOf(id) + state.likedIds
            state.showToast("Добавлено в коллекцию")
        }
        state.saveState()
    }

    /** Звук фокуса: останавливает трек, включает ambient-шум. */
    fun playFocusSound(soundId: String) {
        if (state.activeFocusSoundId == soundId) {
            state.activeFocusSoundId = null
            state.isPlaying = false
            synth.stop()
            stopLocal()
            state.saveState()
            return
        }
        val sound = com.aura.player.data.DemoData.FOCUS_SOUNDS.firstOrNull { it.id == soundId } ?: return
        synth.stop()
        stopLocal()
        state.activeFocusSoundId = soundId
        state.isPlaying = true
        applyEqToSynth()
        synth.startNoise(sound)
        lastTick = System.currentTimeMillis()
        state.saveState()
    }

    fun setSleepTimer(seconds: Int?) {
        state.sleepTimerEnds = seconds?.let { System.currentTimeMillis() + it * 1000L }
        state.saveState()
    }

    fun applyEq() {
        applyEqToSynth()
        val mp = mediaPlayer ?: return
        val v = state.volume
        mp.setVolume(v, v)
        state.saveState()
    }

    private fun applyEqToSynth() {
        synth.bassGain = state.eqBass
        synth.midGain = state.eqMid
        synth.trebleGain = state.eqTreble
        synth.masterVolume = state.volume
    }

    // ---------- внутреннее ----------

    private fun startPlayback(t: Track) {
        applyEqToSynth()
        synth.stop()
        stopLocal()
        if (t.uri != null) {
            try {
                val mp = MediaPlayer()
                mp.setDataSource(context, Uri.parse(t.uri))
                mp.setAudioAttributes(
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                mp.isLooping = false
                mp.setVolume(state.volume, state.volume)
                mp.setOnCompletionListener { nextTrack() }
                mp.prepareAsync()
                mp.setOnPreparedListener { p ->
                    p.seekTo((state.currentTime * 1000).toInt())
                    if (state.isPlaying) p.start()
                }
                mediaPlayer = mp
            } catch (_: Exception) {
                state.showToast("Не удалось открыть файл")
            }
        } else {
            synth.startTrack(t)
        }
        lastTick = System.currentTimeMillis()
    }

    private fun pauseLocal() {
        runCatching { mediaPlayer?.pause() }
    }

    private fun stopLocal() {
        mediaPlayer?.let { mp ->
            runCatching { mp.stop() }
            runCatching { mp.release() }
        }
        mediaPlayer = null
    }

    private fun seekLocal(ms: Int) {
        runCatching { mediaPlayer?.seekTo(ms) }
    }

    private fun tick() {
        val now = System.currentTimeMillis()
        val dt = (now - lastTick) / 1000f
        lastTick = now

        // таймер сна
        state.sleepTimerEnds?.let { ends ->
            val left = ((ends - now) / 1000).coerceAtLeast(0)
            if (left <= 0) {
                state.sleepTimerEnds = null
                state.isPlaying = false
                state.activeFocusSoundId = null
                synth.stop()
                stopLocal()
                state.showToast("Таймер сна сработал")
                state.saveState()
                return
            }
        }

        if (!state.isPlaying) return

        val t = state.getTrack(state.currentTrackId) ?: return
        if (t.uri != null) {
            val mp = mediaPlayer ?: return
            if (mp.isPlaying) state.currentTime = mp.currentPosition / 1000f
            else if (mp.isPlaying.not() && state.currentTime >= t.duration) nextTrack()
            return
        }

        if (state.activeFocusSoundId != null) return // фокус-шум без прогресса трека

        state.currentTime += dt
        if (state.currentTime >= t.duration) {
            if (state.repeat == RepeatMode.ONE) {
                state.currentTime = 0f
                startPlayback(t)
            } else {
                nextTrack()
            }
        }
    }
}
