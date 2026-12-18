package com.aura.player

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.player.audio.PlayerController
import com.aura.player.audio.SynthEngine
import com.aura.player.data.AuraState
import com.aura.player.data.Track
import com.aura.player.ui.AuraTheme
import com.aura.player.ui.LocalPalette
import com.aura.player.ui.Pill
import com.aura.player.ui.Shell
import com.aura.player.update.Updater

class MainActivity : ComponentActivity() {

    private lateinit var state: AuraState
    private lateinit var controller: PlayerController

    private var pendingUpdate by mutableStateOf<Updater.Release?>(null)

    private val pickAudio =
        registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris.isNotEmpty()) importLocalFiles(uris)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        state = AuraState(applicationContext)
        controller = PlayerController(applicationContext, state, SynthEngine())

        val currentVersion = BuildConfig.VERSION_NAME
        Thread {
            val rel = Updater.check(currentVersion)
            if (rel != null) {
                runOnUiThread { pendingUpdate = rel }
            }
        }.start()

        setContent {
            AuraTheme(state.theme) {
                Box(Modifier.fillMaxSize().background(LocalPalette.current.bg)) {
                    Shell(
                        state = state,
                        controller = controller,
                        onPickFiles = { pickAudio.launch(arrayOf("audio/*")) },
                        onCheckUpdate = {
                            state.showToast("Проверяем обновления…")
                            Thread {
                                val rel = Updater.check(currentVersion)
                                runOnUiThread {
                                    if (rel != null) pendingUpdate = rel
                                    else state.showToast("Обновлений нет")
                                }
                            }.start()
                        }
                    )
                    pendingUpdate?.let { rel ->
                        UpdateDialog(
                            release = rel,
                            onLater = { pendingUpdate = null },
                            onInstall = {
                                state.showToast("Скачиваем обновление…")
                                Updater.download(this@MainActivity, rel.apkUrl) { file ->
                                    if (file != null) {
                                        Updater.install(this@MainActivity, file)
                                    } else {
                                        state.showToast("Не удалось скачать обновление")
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    private fun importLocalFiles(uris: List<Uri>) {
        val added = mutableListOf<Track>()
        for (uri in uris) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            val name = queryDisplayName(uri) ?: "Трек"
            val title = name.substringBeforeLast('.')
            val id = "local" + System.currentTimeMillis() + "_" + added.size
            val durationMs = queryDuration(uri)
            added.add(
                Track(
                    id = id,
                    title = title,
                    artist = "Мой файл",
                    album = "Загрузки",
                    genre = "Своё",
                    mood = "Ночной драйв",
                    bpm = 100,
                    duration = if (durationMs > 0) (durationMs / 1000).toInt() else 210,
                    cover = "tokyo",
                    uri = uri.toString(),
                    lyrics = listOf(0 to "Локальный аудиофайл")
                )
            )
        }
        if (added.isEmpty()) return
        state.localTracks = added.reversed() + state.localTracks
        state.playlists = state.playlists.toMutableList().apply {
            if (isNotEmpty()) {
                val p0 = this[0]
                this[0] = p0.copy(trackIds = added.map { it.id } + p0.trackIds)
            }
        }
        state.queue = added.map { it.id } + state.queue
        state.showToast(
            if (added.size == 1) "Добавлено: ${added[0].title}" else "Добавлено: ${added.size}"
        )
        state.saveState()
    }

    private fun queryDisplayName(uri: Uri): String? = try {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    } catch (_: Exception) {
        null
    }

    private fun queryDuration(uri: Uri): Long = try {
        val r = android.media.MediaMetadataRetriever()
        r.setDataSource(this, uri)
        val d = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0
        r.release()
        d
    } catch (_: Exception) {
        0
    }
}

@androidx.compose.runtime.Composable
private fun UpdateDialog(
    release: Updater.Release,
    onLater: () -> Unit,
    onInstall: () -> Unit
) {
    val p = LocalPalette.current
    Box(
        Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onLater),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(p.bgElevated)
                .border(1.dp, p.lineStrong, RoundedCornerShape(14.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Доступно обновление", color = p.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                "Версия ${release.version}",
                color = p.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
            )
            if (release.notes.isNotBlank()) {
                Text(
                    release.notes.take(400),
                    color = p.text2, fontSize = 12.5.sp, lineHeight = 18.sp
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                Pill("Позже", false, onClick = onLater)
                Pill("Обновить", true, onClick = onInstall)
            }
        }
    }
}
