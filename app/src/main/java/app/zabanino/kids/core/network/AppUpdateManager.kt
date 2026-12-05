package app.zabanino.kids.core.network

import android.content.Context
import android.content.Intent
import android.net.Uri
import app.zabanino.kids.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

/** A strict three-component version used only to compare official release tags. */
data class SemVer(val major: Int, val minor: Int, val patch: Int) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        return patch.compareTo(other.patch)
    }

    override fun toString(): String = "$major.$minor.$patch"

    companion object {
        private val REGEX = Regex("""^v?(\d+)\.(\d+)\.(\d+)$""")

        fun parse(raw: String): SemVer? {
            val match = REGEX.matchEntire(raw.trim()) ?: return null
            val major = match.groupValues[1].toIntOrNull() ?: return null
            val minor = match.groupValues[2].toIntOrNull() ?: return null
            val patch = match.groupValues[3].toIntOrNull() ?: return null
            return SemVer(major, minor, patch)
        }
    }
}

@Serializable
internal data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    @SerialName("published_at") val publishedAt: String = "",
    val draft: Boolean = false,
    val prerelease: Boolean = false,
)

data class ReleaseUpdateInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val publishedAt: String,
    val htmlUrl: String,
)

sealed class UpdateCheckResult {
    data class Available(val info: ReleaseUpdateInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String, val latestTag: String) : UpdateCheckResult()
    data class Error(val messageFa: String, val messageEn: String) : UpdateCheckResult()
}

/**
 * Parent-triggered release checker. It reads release metadata from GitHub, but never downloads,
 * requests installation of, or installs an APK. Updates are reviewed and started by the user
 * from GitHub's official release page in an external browser and Android's standard installer.
 */
object AppUpdateManager {
    private const val GITHUB_REPO = "has2sanbaba/App-English"
    private const val MAX_RELEASE_RESPONSE_BYTES = 1024L * 1024L
    private val json = Json { ignoreUnknownKeys = true }

    internal fun isAllowedHttpsUrl(rawUrl: String): Boolean {
        val parsed = runCatching { URL(rawUrl) }.getOrNull() ?: return false
        return parsed.protocol.equals("https", ignoreCase = true) &&
            parsed.host.equals("api.github.com", ignoreCase = true) &&
            parsed.port in setOf(-1, 443) &&
            parsed.userInfo == null
    }

    internal fun isAllowedReleasePageUrl(rawUrl: String, githubRepo: String = GITHUB_REPO): Boolean {
        val parsed = runCatching { URL(rawUrl) }.getOrNull() ?: return false
        if (!parsed.protocol.equals("https", ignoreCase = true) ||
            !parsed.host.equals("github.com", ignoreCase = true) ||
            parsed.port !in setOf(-1, 443) ||
            parsed.userInfo != null
        ) return false

        val expectedPrefix = "/$githubRepo/releases/tag/"
        val path = parsed.path
        val tag = path.removePrefix(expectedPrefix)
        return path.startsWith(expectedPrefix) &&
            tag.isNotBlank() &&
            '/' !in tag &&
            SemVer.parse(tag) != null &&
            parsed.query == null &&
            parsed.ref == null
    }

    suspend fun checkForUpdate(
        installedVersionName: String = BuildConfig.VERSION_NAME,
        githubRepo: String = GITHUB_REPO,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val localVersion = SemVer.parse(installedVersionName)
        if (localVersion == null || !githubRepo.matches(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"))) {
            return@withContext UpdateCheckResult.Error(
                "شماره نسخه یا نشانی مخزن معتبر نیست.",
                "The installed version or repository name is invalid.",
            )
        }

        val apiUrl = "https://api.github.com/repos/$githubRepo/releases/latest"
        if (!isAllowedHttpsUrl(apiUrl)) {
            return@withContext UpdateCheckResult.Error(
                "نشانی امن بررسی نسخه معتبر نیست.",
                "The release-check URL is not trusted.",
            )
        }

        try {
            val connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 10_000
                readTimeout = 12_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Zabanino-Android/${BuildConfig.VERSION_NAME}")
            }

            val release = try {
                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    return@withContext UpdateCheckResult.Error(
                        "بررسی نسخه با خطای سرور ($responseCode) روبه‌رو شد. بعداً دوباره تلاش کنید.",
                        "Release check returned HTTP $responseCode. Please try again later.",
                    )
                }
                val body = connection.readLimitedBody(MAX_RELEASE_RESPONSE_BYTES)
                json.decodeFromString<GitHubReleaseDto>(body)
            } finally {
                connection.disconnect()
            }

            if (release.draft || release.prerelease) {
                return@withContext UpdateCheckResult.Error(
                    "GitHub آخرین نسخه پایدار را برنگرداند؛ دریافت نسخه متوقف شد.",
                    "GitHub did not return a stable release; update check was stopped.",
                )
            }
            val remoteVersion = SemVer.parse(release.tagName)
                ?: return@withContext UpdateCheckResult.Error(
                    "قالب شماره نسخه انتشار قابل تشخیص نبود.",
                    "Unable to parse the GitHub release tag as MAJOR.MINOR.PATCH.",
                )
            if (!isAllowedReleasePageUrl(release.htmlUrl, githubRepo)) {
                return@withContext UpdateCheckResult.Error(
                    "پیوند صفحه انتشار رسمی معتبر نیست.",
                    "The official GitHub release page URL is not trusted.",
                )
            }
            if (remoteVersion <= localVersion) {
                return@withContext UpdateCheckResult.UpToDate(
                    currentVersion = installedVersionName,
                    latestTag = release.tagName,
                )
            }

            UpdateCheckResult.Available(
                ReleaseUpdateInfo(
                    tagName = release.tagName,
                    versionName = remoteVersion.toString(),
                    releaseTitle = release.name.ifBlank { "Zabanino ${release.tagName}" },
                    releaseNotes = release.body.trim(),
                    publishedAt = release.publishedAt.take(10),
                    htmlUrl = release.htmlUrl,
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            UpdateCheckResult.Error(
                "اتصال امن به GitHub برقرار نشد یا پاسخ انتشار قابل خواندن نبود.",
                "Unable to securely reach GitHub or read its release metadata.",
            )
        }
    }

    /** Opens only this repository's release page; no APK is fetched or installed by the app. */
    fun openReleasePage(context: Context, releaseUrl: String): Boolean {
        if (!isAllowedReleasePageUrl(releaseUrl)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun HttpURLConnection.readLimitedBody(maxBytes: Long): String {
        contentLength.takeIf { it >= 0 && it.toLong() > maxBytes }?.let {
            error("GitHub release response exceeds the size limit")
        }
        val output = ByteArrayOutputStream()
        inputStream.use { input ->
            val buffer = ByteArray(8 * 1024)
            var total = 0L
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total += count
                if (total > maxBytes) error("GitHub release response exceeds the size limit")
                output.write(buffer, 0, count)
            }
        }
        return output.toString(Charsets.UTF_8.name())
    }

}
