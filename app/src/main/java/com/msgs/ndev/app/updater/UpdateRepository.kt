package com.msgs.ndev.app.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

const val GITHUB_OWNER = "codebyvianca"
const val GITHUB_REPO = "iMsgs"
private const val LATEST_RELEASE_URL = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
private const val PREFS_NAME = "imsgs_updater_cache"
private const val KEY_ETAG = "latest_etag"
private const val KEY_PAYLOAD = "latest_payload"

@Serializable
data class GitHubReleaseAsset(
    val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
    val size: Long = 0L,
)

@Serializable
data class GitHubReleaseResponse(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val assets: List<GitHubReleaseAsset> = emptyList(),
)

data class ReleaseInfo(
    val tagName: String,
    val title: String,
    val changelog: String,
    val apkName: String,
    val apkUrl: String,
    val apkSizeBytes: Long,
    val htmlUrl: String,
)

class UpdateRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val updatesDir: File get() = File(context.cacheDir, "updates")

    fun cleanupOldApks() {
        runCatching {
            updatesDir.listFiles()?.forEach { file ->
                if (file.extension.equals("apk", ignoreCase = true) || file.extension.equals("part", ignoreCase = true)) {
                    file.delete()
                }
            }
        }
    }

    suspend fun fetchLatestRelease(): Result<ReleaseInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val cachedEtag = prefs.getString(KEY_ETAG, null)
            val cachedBody = prefs.getString(KEY_PAYLOAD, null)

            val conn = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 12_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "iMsgs-Android-Updater")
                if (!cachedEtag.isNullOrBlank() && !cachedBody.isNullOrBlank()) {
                    setRequestProperty("If-None-Match", cachedEtag)
                }
            }

            try {
                val code = conn.responseCode
                val body = when (code) {
                    HttpURLConnection.HTTP_NOT_MODIFIED -> cachedBody ?: return@runCatching null
                    in 200..299 -> {
                        val text = conn.inputStream.bufferedReader().use { it.readText() }
                        val newEtag = conn.getHeaderField("ETag")
                        prefs.edit()
                            .putString(KEY_PAYLOAD, text)
                            .apply { if (!newEtag.isNullOrBlank()) putString(KEY_ETAG, newEtag) }
                            .apply()
                        text
                    }
                    else -> throw IllegalStateException("GitHub returned HTTP $code")
                }
                parseReleaseInfo(body, json)
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun downloadApk(
        info: ReleaseInfo,
        onProgress: (Float) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            updatesDir.mkdirs()
            cleanupOldApks()
            val safeName = info.apkName.replace(Regex("""[^A-Za-z0-9._-]"""), "_")
                .ifBlank { "iMsgs-${info.tagName}.apk" }
            val tempFile = File(updatesDir, "$safeName.part")
            val finalFile = File(updatesDir, safeName)

            val conn = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "iMsgs-Android-Updater")
            }

            try {
                val status = conn.responseCode
                if (status !in 200..299) {
                    throw IllegalStateException("Download failed (HTTP $status)")
                }
                val total = conn.contentLengthLong.takeIf { it > 0L } ?: info.apkSizeBytes
                var downloaded = 0L
                var lastEmit = 0L
                conn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (total > 0L && (now - lastEmit >= 60L || downloaded == total)) {
                                lastEmit = now
                                onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                        output.flush()
                    }
                }
                if (finalFile.exists()) finalFile.delete()
                if (!tempFile.renameTo(finalFile)) {
                    tempFile.copyTo(finalFile, overwrite = true)
                    tempFile.delete()
                }
                onProgress(1f)
                finalFile
            } finally {
                conn.disconnect()
            }
        }
    }

    fun buildInstallIntent(apkFile: File): Intent {
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.mmsfiles", apkFile)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    companion object {
        fun parseReleaseInfo(rawJson: String, json: Json = Json { ignoreUnknownKeys = true }): ReleaseInfo? {
            val response = runCatching { json.decodeFromString<GitHubReleaseResponse>(rawJson) }.getOrNull()
                ?: return null
            val apk = response.assets.firstOrNull {
                it.name.endsWith(".apk", ignoreCase = true) && it.browserDownloadUrl.startsWith("https://")
            } ?: return null
            return ReleaseInfo(
                tagName = response.tagName,
                title = response.name.ifBlank { response.tagName },
                changelog = response.body.trim(),
                apkName = apk.name,
                apkUrl = apk.browserDownloadUrl,
                apkSizeBytes = apk.size,
                htmlUrl = response.htmlUrl,
            )
        }
    }
}
