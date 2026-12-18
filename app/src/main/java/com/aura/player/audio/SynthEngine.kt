package com.aura.player.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.aura.player.data.FocusSound
import com.aura.player.data.Track
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Синтез демо-треков (аналог Web Audio в шаблоне: baseFreq + аккорд + волна + bpm)
 * и ambient-шумов для экрана «Фоны». Работает без единого аудиофайла.
 */
class SynthEngine {

    companion object {
        private const val SR = 44100
    }

    private var thread: Thread? = null
    @Volatile private var running = false

    @Volatile var bassGain = 1f
    @Volatile var midGain = 1f
    @Volatile var trebleGain = 1f
    @Volatile var masterVolume = 1f

    val isRunning: Boolean get() = running

    fun startTrack(track: Track) {
        stop()
        running = true
        thread = Thread({ runTrackLoop(track) }, "aura-synth").also { it.isDaemon = true; it.start() }
    }

    fun startNoise(sound: FocusSound) {
        stop()
        running = true
        thread = Thread({ runNoiseLoop(sound.noise) }, "aura-noise").also { it.isDaemon = true; it.start() }
    }

    fun stop() {
        running = false
        thread?.join(300)
        thread = null
    }

    // ---------- синтез трека ----------

    private fun runTrackLoop(track: Track) {
        val minBuf = AudioTrack.getMinBufferSize(
            SR, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val trackAudio = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SR)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf, 8192))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        trackAudio.play()

        val freqs = track.chord.map { track.baseFreq * Math.pow(2.0, it / 12.0) }
        val noteDur = 60.0 / track.bpm // длительность доли
        val buf = ShortArray(2048)

        var phaseArp = 0.0
        var phaseBass = 0.0
        var sampleIdx = 0L
        var low1 = 0.0; var low2 = 0.0
        val a1 = 1.0 - exp(-2.0 * PI * 200 / SR)   // полоса низких
        val a2 = 1.0 - exp(-2.0 * PI * 3000 / SR)  // порог высоких

        val order = intArrayOf(0, 1, 2, 3, 2, 1)

        try {
            while (running) {
                for (i in buf.indices) {
                    val t = sampleIdx / SR.toDouble()
                    val noteIdx = ((t / noteDur).toInt()) % order.size
                    val f = freqs[order[noteIdx] % freqs.size]
                    // --- арпеджио ---
                    phaseArp += 2.0 * PI * f / SR
                    if (phaseArp > 2 * PI) phaseArp -= 2 * PI
                    val noteT = t % noteDur
                    val env = noteEnv(noteT, noteDur)
                    var arp = wave(track.waveType, phaseArp) * 0.28 * env
                    // --- бас (корень на октаву ниже) ---
                    val fb = freqs[0] / 2
                    phaseBass += 2.0 * PI * fb / SR
                    if (phaseBass > 2 * PI) phaseBass -= 2 * PI
                    arp += sin(phaseBass) * 0.22
                    // --- эквалайзер (3 полосы) ---
                    low1 += a1 * (arp - low1)
                    low2 += a2 * (arp - low2)
                    val low = low1
                    val high = arp - low2
                    val mid = arp - low - high
                    var out = bassGain * low + midGain * mid + trebleGain * high
                    out *= masterVolume
                    if (out > 1) out = 1.0 else if (out < -1) out = -1.0
                    buf[i] = (out * Short.MAX_VALUE).toInt().toShort()
                    sampleIdx++
                }
                if (running) trackAudio.write(buf, 0, buf.size)
            }
        } catch (_: Exception) {
        } finally {
            runCatching {
                trackAudio.stop(); trackAudio.release()
            }
        }
    }

    private fun noteEnv(t: Double, dur: Double): Double {
        val a = 0.012
        val r = 0.06
        return when {
            t < a -> t / a
            t > dur - r -> ((dur - t) / r).coerceIn(0.0, 1.0)
            else -> 0.75
        }
    }

    private fun wave(type: String, ph: Double): Double = when (type) {
        "sine" -> sin(ph)
        "square" -> if (sin(ph) >= 0) 1.0 else -1.0
        "sawtooth" -> (ph / PI) - 1.0
        else -> { // triangle
            val p = ph / (2 * PI)
            4.0 * kotlin.math.abs(p - kotlin.math.floor(p + 0.5)) - 1.0
        }
    }

    // ---------- ambient-шумы ----------

    private fun runNoiseLoop(kind: String) {
        val minBuf = AudioTrack.getMinBufferSize(
            SR, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val trackAudio = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SR)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf, 8192))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        trackAudio.play()

        val buf = ShortArray(2048)
        var low = 0.0
        var integ = 0.0
        var lfoPhase = 0.0
        val a1 = 1.0 - exp(-2.0 * PI * 900 / SR)
        var crackle = 0.0
        var seed = 1234567L

        fun rnd(): Double { // быстрый ГПСЧ
            seed = seed * 6364136223846793005L + 1442695040888963407L
            return ((seed ushr 11).toDouble() / (1L shl 53).toDouble()) * 2.0 - 1.0
        }

        try {
            while (running) {
                for (i in buf.indices) {
                    val white = rnd()
                    var amp = 1.0
                    when (kind) {
                        "rain" -> {
                            low += a1 * (white - low)
                            if (rnd() > 0.9993) crackle = 0.9 // капли
                            crackle *= 0.999
                            low += crackle * white * 0.5
                            amp = 0.55
                        }
                        "waves" -> {
                            integ = 0.995 * integ + 0.05 * white // коричневый шум
                            lfoPhase += 2 * PI * 0.09 / SR
                            amp = 0.7 + 0.35 * sin(lfoPhase)
                        }
                        "wind" -> {
                            low += a1 * (white - low)
                            lfoPhase += 2 * PI * 0.13 / SR
                            amp = (0.5 + 0.4 * sin(lfoPhase)) * 0.8
                        }
                        "cafe" -> {
                            low += a1 * (white - low)
                            val high = white - low
                            lfoPhase += 2 * PI * 0.4 / SR
                            amp = (0.35 + 0.3 * sin(lfoPhase)) * 0.5
                            val v = (low * 0.7 + high * 0.3) * amp
                            buf[i] = (v * masterVolume * midGain * Short.MAX_VALUE).toInt().toShort()
                            continue
                        }
                        else -> { // fire
                            low += a1 * (white - low)
                            if (rnd() > 0.9985) crackle = 1.0
                            crackle *= 0.995
                            low += crackle * white
                            amp = 0.6
                        }
                    }
                    val v = (if (kind == "waves") integ * 3.0 else low) * amp
                    buf[i] = (v * masterVolume * midGain * 0.9 * Short.MAX_VALUE).toInt().toShort()
                }
                if (running) trackAudio.write(buf, 0, buf.size)
            }
        } catch (_: Exception) {
        } finally {
            runCatching { trackAudio.stop(); trackAudio.release() }
        }
    }
}
