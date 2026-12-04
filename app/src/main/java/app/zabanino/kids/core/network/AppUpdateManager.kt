package app.zabanino.kids.core.network

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import app.zabanino.kids.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class SemVer(val major: Int, val minor: Int, val patch: Int) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        return patch.compareTo(other.patch)
    }

    override fun toString(): String = "$major.$minor.$patch"

    companion object {
        private val REGEX = Regex("""v?(\d+)\.(\d+)(?:\.(\d+))?""")
        fun parse(raw: String): SemVer? {
            val match = REGEX.find(raw.trim()) ?: return null
            val maj = match.groupValues[1].toIntOrNull() ?: return null
            val min = match.groupValues[2].toIntOrNull() ?: return null
            val pat = match.groupValues.getOrNull(3)?.toIntOrNull() ?: 0
            return SemVer(maj, min, pat)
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
    val assets: List<GitHubAssetDto> = emptyList(),
)

@Serializable
internal data class GitHubAssetDto(
    val name: String = "",
    val size: Long = 0L,
    @SerialName("browser_download_url") val downloadUrl: String = "",
)

data class ReleaseUpdateInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val publishedAt: String,
    val htmlUrl: String,
    val apkName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val checksumUrl: String,
    val isNewerThanInstalled: Boolean,
)

sealed class UpdateCheckResult {
    data class Available(val info: ReleaseUpdateInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String, val latestTag: String) : UpdateCheckResult()
    data class Error(val messageFa: String, val messageEn: String) : UpdateCheckResult()
}

sealed class UpdateDownloadResult {
    data class ReadyToInstall(val apkFile: File, val sha256Hex: String, val verifiedChecksum: Boolean) : UpdateDownloadResult()
    data class Error(val messageFa: String, val messageEn: String) : UpdateDownloadResult()
}

/**
 * Security-hardened, strictly user/parent-triggered in-app self-updater backed by GitHub Releases.
 * - Zero background network polling; runs ONLY when tapped inside Settings / Parent Panel.
 * - Strict HTTPS host allowlist (api.github.com / github.com / githubusercontent.com).
 * - Live streaming SHA-256 verification against published SHA256SUMS.txt.
 * - Package archive inspection (exact packageName match + strictly newer versionCode) before install.
 */
object AppUpdateManager {

    private val json = Json { ignoreUnknownKeys = true }

    private val ALLOWED_HOSTS = setOf(
        "api.github.com",
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github-releases.githubusercontent.com",
    )

    private const val MAX_APK_SIZE_BYTES = 150L * 1024L * 1024L // 150 MB safety cap

    internal fun isAllowedHttpsUrl(rawUrl: String): Boolean {
        val parsed = runCatching { URL(rawUrl) }.getOrNull() ?: return false
        if (!parsed.protocol.equals("https", ignoreCase = true)) return false
        val host = parsed.host.lowercase()
        return host in ALLOWED_HOSTS || host.endsWith(".githubusercontent.com")
    }

    internal fun resolveRedirectUrl(baseUrl: String, locationHeader: String): String? {
        return runCatching { URL(URL(baseUrl), locationHeader.trim()).toString() }.getOrNull()
    }

    internal fun selectBestApkAsset(
        assets: List<Pair<String, String>>,
        supportedAbis: List<String>,
    ): Pair<String, String>? {
        val apks = assets.filter { it.first.lowercase().endsWith(".apk") }
        if (apks.isEmpty()) return null
        val releaseApks = apks.filter { (name, _) ->
            val low = name.lowercase()
            !low.contains("debug") && !low.contains("unsigned")
        }
        if (releaseApks.isEmpty()) return null
        val pool = releaseApks
        // Prefer ABI-specific release match if present, else universal release APK
        for (abi in supportedAbis) {
            val match = pool.firstOrNull { it.first.contains(abi, ignoreCase = true) }
            if (match != null) return match
        }
        return pool.firstOrNull { it.first.contains("universal", ignoreCase = true) }
            ?: pool.first()
    }

    internal fun parseSha256ForFile(checksumText: String, fileName: String): String? {
        val target = fileName.trim().lowercase()
        return checksumText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .firstNotNullOfOrNull { line ->
                val parts = line.split(Regex("\\s+"))
                if (parts.size >= 2) {
                    val hash = parts[0].lowercase()
                    val name = parts.last().removePrefix("*").substringAfterLast('/').lowercase()
                    if (hash.length == 64 && hash.all { it in '0'..'9' || it in 'a'..'f' } && name == target) {
                        hash
                    } else {
                        null
                    }
                } else {
                    null
                }
            }
    }

    suspend fun checkForUpdate(
        installedVersionName: String = BuildConfig.VERSION_NAME,
        githubRepo: String = BuildConfig.GITHUB_REPO,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val apiUrl = "https://api.github.com/repos/$githubRepo/releases/latest"
        if (!isAllowedHttpsUrl(apiUrl)) {
            return@withContext UpdateCheckResult.Error(
                "نشانی مخزن به‌روزرسانی معتبر نیست.",
                "Invalid update repository endpoint.",
            )
        }
        try {
            val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 12_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Zabanino-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Error(
                    "بررسی نسخه با خطای سرور ($code) روبه‌رو شد. لطفاً بعداً دوباره امتحان کنید.",
                    "Update check returned HTTP $code. Please try again shortly.",
                )
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            conn.disconnect()

            val dto = json.decodeFromString<GitHubReleaseDto>(body)
            if (dto.draft) {
                return@withContext UpdateCheckResult.UpToDate(
                    currentVersion = installedVersionName,
                    latestTag = installedVersionName,
                )
            }
            val remoteVer = SemVer.parse(dto.tagName) ?: SemVer.parse(dto.name)
            val localVer = SemVer.parse(installedVersionName)
            if (remoteVer == null || localVer == null) {
                return@withContext UpdateCheckResult.Error(
                    "قالب شماره نسخه قابل تشخیص نبود.",
                    "Unable to parse release version tag.",
                )
            }

            if (remoteVer <= localVer) {
                return@withContext UpdateCheckResult.UpToDate(
                    currentVersion = installedVersionName,
                    latestTag = dto.tagName,
                )
            }

            val bestApkPair = selectBestApkAsset(
                assets = dto.assets.map { it.name to it.downloadUrl },
                supportedAbis = Build.SUPPORTED_ABIS.toList(),
            ) ?: return@withContext UpdateCheckResult.Error(
                "نسخه جدید (${dto.tagName}) منتشر شده اما فایل APK آماده نصب پیدا نشد.",
                "Version ${dto.tagName} is out, but no installable APK asset was found yet.",
            )
            val apkAsset = dto.assets.first { it.name == bestApkPair.first }
            val checksumAsset = dto.assets.firstOrNull {
                it.name.equals("SHA256SUMS.txt", ignoreCase = true) ||
                    it.name.endsWith(".sha256", ignoreCase = true)
            } ?: return@withContext UpdateCheckResult.Error(
                "فایل checksum امن برای نسخهٔ جدید پیدا نشد؛ دانلود به‌روزرسانی متوقف شد.",
                "The release has no SHA-256 checksum manifest; update download was rejected.",
            )
            if (!isAllowedHttpsUrl(checksumAsset.downloadUrl)) {
                return@withContext UpdateCheckResult.Error(
                    "نشانی امن checksum نسخهٔ جدید معتبر نیست.",
                    "The release checksum URL is not trusted.",
                )
            }

            UpdateCheckResult.Available(
                ReleaseUpdateInfo(
                    tagName = dto.tagName,
                    versionName = remoteVer.toString(),
                    releaseTitle = dto.name.ifBlank { "Zabanino ${dto.tagName}" },
                    releaseNotes = dto.body.trim(),
                    publishedAt = dto.publishedAt.take(10),
                    htmlUrl = dto.htmlUrl,
                    apkName = apkAsset.name,
                    apkDownloadUrl = apkAsset.downloadUrl,
                    apkSizeBytes = apkAsset.size,
                    checksumUrl = checksumAsset?.downloadUrl,
                    isNewerThanInstalled = true,
                ),
            )
        } catch (_: Exception) {
            UpdateCheckResult.Error(
                "اتصال اینترنت در دسترس نیست یا پاسخ از گیت‌هاب دریافت نشد.",
                "No internet connection or unable to reach GitHub Releases.",
            )
        }
    }

    suspend fun downloadAndVerifyApk(
        context: Context,
        info: ReleaseUpdateInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): UpdateDownloadResult = withContext(Dispatchers.IO) {
        if (!isAllowedHttpsUrl(info.apkDownloadUrl)) {
            return@withContext UpdateDownloadResult.Error(
                "لینک دانلود نامعتبر و ناامن است.",
                "Blocked untrusted download host.",
            )
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        // Clean stale APKs first
        updatesDir.listFiles()?.forEach { old -> if (old.isFile) old.delete() }

        val safeName = info.apkName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val destFile = File(updatesDir, safeName)

        try {
            // 1. Require a valid SHA-256 entry before downloading any executable APK.
            val expectedSha256 = runCatching {
                openFollowingAllowedRedirects(info.checksumUrl).useConnection { conn ->
                    if (conn.responseCode !in 200..299) return@useConnection null
                    val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    parseSha256ForFile(text, info.apkName)
                }
            }.getOrNull()
            if (expectedSha256 == null) {
                return@withContext UpdateDownloadResult.Error(
                    "راستی‌آزمایی SHA-256 برای این APK ممکن نشد؛ دانلود یا نصب انجام نشد.",
                    "A matching SHA-256 checksum could not be verified; download and installation were stopped.",
                )
            }

            // 2. Stream APK to cacheDir/updates/ while computing live SHA-256
            val digest = MessageDigest.getInstance("SHA-256")
            openFollowingAllowedRedirects(info.apkDownloadUrl).useConnection { conn ->
                if (conn.responseCode !in 200..299) {
                    return@withContext UpdateDownloadResult.Error(
                        "خطا در دانلود فایل نصب (کد ${conn.responseCode}).",
                        "Download failed with HTTP ${conn.responseCode}.",
                    )
                }
                val total = conn.getHeaderField("Content-Length")?.toLongOrNull()?.takeIf { it > 0 }
                    ?: conn.contentLength.toLong().takeIf { it > 0 }
                    ?: info.apkSizeBytes
                if (total > MAX_APK_SIZE_BYTES) {
                    return@withContext UpdateDownloadResult.Error(
                        "حجم فایل به‌روزرسانی بیش از حد مجاز است و دانلود لغو شد.",
                        "Update file exceeds the 150 MB safety cap and was rejected.",
                    )
                }
                var downloaded = 0L
                conn.inputStream.use { input ->
                    FileOutputStream(destFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var read = input.read(buffer)
                        while (read >= 0) {
                            downloaded += read
                            if (downloaded > MAX_APK_SIZE_BYTES) {
                                error("Downloaded APK exceeded safety size limit")
                            }
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            onProgress(downloaded, total)
                            read = input.read(buffer)
                        }
                    }
                }
            }

            val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }

            // 3. Hard SHA-256 verification when published
            if (expectedSha256 != null && !actualSha256.equals(expectedSha256, ignoreCase = true)) {
                destFile.delete()
                return@withContext UpdateDownloadResult.Error(
                    "امضای امنیتی SHA-256 فایل دانلودشده مطابقت ندارد! نصب برای امنیت شما لغو شد.",
                    "SHA-256 checksum mismatch! Download deleted for your security.",
                )
            }

            // 4. Verify APK packageName & versionCode before launching system installer!
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageArchiveInfo(
                    destFile.absolutePath,
                    PackageManager.PackageInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageArchiveInfo(destFile.absolutePath, 0)
            }

            if (pkgInfo == null || pkgInfo.packageName != context.packageName) {
                destFile.delete()
                return@withContext UpdateDownloadResult.Error(
                    "فایل دانلودشده متعلق به برنامه زبانینو نیست و به دلایل امنیتی حذف شد.",
                    "Downloaded APK package ID does not match Zabanino and was removed.",
                )
            }

            val remoteCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }
            if (remoteCode <= BuildConfig.VERSION_CODE.toLong()) {
                destFile.delete()
                return@withContext UpdateDownloadResult.Error(
                    "نسخه داخل فایل نصب از نسخه فعلی جدیدتر نیست.",
                    "Downloaded APK versionCode is not newer than the installed app.",
                )
            }

            UpdateDownloadResult.ReadyToInstall(
                apkFile = destFile,
                sha256Hex = actualSha256,
                verifiedChecksum = true,
            )
        } catch (_: Exception) {
            if (destFile.exists()) destFile.delete()
            UpdateDownloadResult.Error(
                "دانلود فایل به‌روزرسانی متوقف شد. لطفاً اتصال اینترنت را بررسی و دوباره تلاش کنید.",
                "Update download was interrupted. Please check your connection and try again.",
            )
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.printables.provider",
                apkFile,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun openFollowingAllowedRedirects(initialUrl: String): HttpURLConnection {
        var current = initialUrl
        repeat(5) {
            require(isAllowedHttpsUrl(current)) { "Disallowed redirect host" }
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 12_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "Zabanino-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                require(!loc.isNullOrBlank()) { "Missing redirect Location" }
                current = resolveRedirectUrl(current, loc) ?: error("Invalid redirect Location")
            } else {
                return conn
            }
        }
        error("Too many redirects")
    }

    private inline fun <T> HttpURLConnection.useConnection(block: (HttpURLConnection) -> T): T {
        return try {
            block(this)
        } finally {
            disconnect()
        }
    }
}
