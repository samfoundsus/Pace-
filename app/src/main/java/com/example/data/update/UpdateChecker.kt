package com.example.data.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val versionName: String,
    val apkDownloadUrl: String,
)

sealed interface UpdateCheckResult {
    data object Disabled : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateCheckResult
    data object Error : UpdateCheckResult
}

/**
 * Lightweight GitHub Releases update checker using java.net only with 10s timeouts.
 * Handles offline and parsing errors quietly off the main thread.
 */
object UpdateChecker {

    private const val TIMEOUT_MS = 10_000
    const val AUTO_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1_000L

    suspend fun checkForUpdate(
        githubRepo: String,
        currentVersionName: String,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val repo = githubRepo.trim()
        if (repo.isEmpty() || !repo.contains('/')) {
            return@withContext UpdateCheckResult.Disabled
        }

        val url = URL("https://api.github.com/repos/$repo/releases/latest")
        var connection: HttpURLConnection? = null
        try {
            connection = (url.openConnection() as? HttpURLConnection)
                ?: return@withContext UpdateCheckResult.Error
            connection.apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error
            }

            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val release = parseLatestRelease(body) ?: return@withContext UpdateCheckResult.Error

            if (isNewerVersion(remote = release.versionName, current = currentVersionName)) {
                UpdateCheckResult.UpdateAvailable(release)
            } else {
                UpdateCheckResult.UpToDate
            }
        } catch (_: Exception) {
            UpdateCheckResult.Error
        } finally {
            connection?.disconnect()
        }
    }

    internal fun parseLatestRelease(jsonBody: String): ReleaseInfo? {
        return runCatching {
            val root = JSONObject(jsonBody)
            val rawTag = root.optString("tag_name", "").trim()
            if (rawTag.isEmpty()) return null
            val version = rawTag.removePrefix("v").removePrefix("V").trim()
            if (parseSemVer(version) == null) return null

            val assets = root.optJSONArray("assets") ?: return null
            var apkUrl: String? = null
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "")
                val downloadUrl = asset.optString("browser_download_url", "")
                if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.startsWith("https://")) {
                    apkUrl = downloadUrl
                    break
                }
            }
            if (apkUrl == null) return null
            ReleaseInfo(versionName = version, apkDownloadUrl = apkUrl)
        }.getOrNull()
    }

    internal fun isNewerVersion(remote: String, current: String): Boolean {
        val remoteVer = parseSemVer(remote) ?: return false
        val currentVer = parseSemVer(current) ?: return false
        return when {
            remoteVer.major != currentVer.major -> remoteVer.major > currentVer.major
            remoteVer.minor != currentVer.minor -> remoteVer.minor > currentVer.minor
            else -> remoteVer.patch > currentVer.patch
        }
    }

    private data class SemVer(val major: Int, val minor: Int, val patch: Int)

    private fun parseSemVer(raw: String): SemVer? {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val match = Regex("""^(\d+)\.(\d+)\.(\d+)""").find(cleaned) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        val patch = match.groupValues[3].toIntOrNull() ?: return null
        return SemVer(major, minor, patch)
    }
}
