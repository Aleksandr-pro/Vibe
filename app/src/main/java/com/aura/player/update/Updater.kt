package com.aura.player.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Самообновление: проверка GitHub Releases → скачивание APK → установка.
 */
object Updater {

    private const val OWNER = "Aleksandr-pro"
    private const val REPO = "Vibe"

    data class Release(
        val tag: String,
        val version: String,
        val notes: String,
        val apkUrl: String
    )

    fun check(currentVersion: String): Release? {
        return try {
            val conn = URL("https://api.github.com/repos/$OWNER/$REPO/releases/latest")
                .openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "AuraPlayer")
            val code = conn.responseCode
            if (code != 200) return null
            val body = conn.inputStream.bufferedReader().readText()
            conn.disconnect()

            val o = JSONObject(body)
            val tag = o.optString("tag_name", "")
            if (tag.isEmpty()) return null
            val version = tag.removePrefix("v")
            if (!isNewer(version, currentVersion)) return null

            val assets = o.optJSONArray("assets") ?: return null
            var apkUrl: String? = null
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                val name = a.optString("name", "")
                val url = a.optString("browser_download_url", "")
                if (name.endsWith(".apk") && url.isNotEmpty()) {
                    apkUrl = url
                    break
                }
            }
            if (apkUrl == null) {
                // APK может лежать в самом релизе как ссылка в описании
                return null
            }
            Release(tag, version, o.optString("body", ""), apkUrl)
        } catch (_: Exception) {
            null
        }
    }

    private fun isNewer(candidate: String, current: String): Boolean {
        val c = candidate.split('.').map { it.toIntOrNull() ?: 0 }
        val u = current.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(c.size, u.size)) {
            val a = c.getOrElse(i) { 0 }
            val b = u.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    fun download(context: Context, url: String, onDone: (File?) -> Unit) {
        Thread {
            var file: File? = null
            try {
                val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                val f = File(dir, "aura-update.apk")
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 15000
                conn.readTimeout = 30000
                conn.instanceFollowRedirects = true
                if (conn.responseCode != 200) throw IllegalStateException("HTTP ${conn.responseCode}")
                conn.inputStream.use { input ->
                    f.outputStream().use { output -> input.copyTo(output) }
                }
                conn.disconnect()
                file = f
            } catch (_: Exception) {
                file = null
            }
            android.os.Handler(android.os.Looper.getMainLooper()).post { onDone(file) }
        }.start()
    }

    fun install(context: Context, apk: File) {
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
