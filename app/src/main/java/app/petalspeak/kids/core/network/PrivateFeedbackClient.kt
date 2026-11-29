package app.petalspeak.kids.core.network

import android.content.Context
import android.content.Intent
import android.os.Build
import app.petalspeak.kids.BuildConfig
import app.petalspeak.kids.data.database.FeedbackCategory
import app.petalspeak.kids.data.database.FeedbackReportEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class PrivateFeedbackPayload(
    val app: String = "Zabanino",
    val versionName: String,
    val versionCode: Int,
    val category: String,
    val title: String,
    val description: String,
    val screenContext: String,
    val deviceSummary: String,
)

@Serializable
private data class FeedbackRelayResponse(
    val ok: Boolean = false,
    val reference: String = "",
)

sealed class FeedbackDispatchResult {
    data class SentPrivately(val reference: String) : FeedbackDispatchResult()
    data class SavedLocally(val reasonFa: String, val reasonEn: String) : FeedbackDispatchResult()
}

/**
 * Privacy-first feedback submitter for Zabanino:
 * - Posts ONLY to an HTTPS serverless private relay (zero GitHub tokens in the APK!)
 *   which creates PRIVATE GitHub issues in the developer's private triage repository.
 * - Never includes child names or personal PII.
 * - Automatically falls back to local Room outbox storage if offline or relay not yet configured.
 */
object PrivateFeedbackClient {

    private val json = Json { ignoreUnknownKeys = true }

    fun buildAnonymousDeviceSummary(): String {
        return "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) • ${Build.MANUFACTURER} ${Build.MODEL}"
    }

    fun isRelayConfigured(endpointUrl: String = BuildConfig.FEEDBACK_ENDPOINT_URL): Boolean {
        val trimmed = endpointUrl.trim()
        return trimmed.startsWith("https://") && trimmed.length > 12
    }

    suspend fun sendPrivately(
        report: FeedbackReportEntity,
        endpointUrl: String = BuildConfig.FEEDBACK_ENDPOINT_URL,
        appKey: String = BuildConfig.FEEDBACK_APP_KEY,
    ): FeedbackDispatchResult = withContext(Dispatchers.IO) {
        if (!isRelayConfigured(endpointUrl)) {
            return@withContext FeedbackDispatchResult.SavedLocally(
                reasonFa = "گزارش با امنیت کامل در حافظه دستگاه ذخیره شد! به محض فعال شدن سرویس ارسال خصوصی، می‌توانید آن را ارسال یا مستقیم به توسعه‌دهنده بفرستید.",
                reasonEn = "Saved privately in your local outbox! Once the private feedback relay is enabled, tap Retry or share privately with the developer.",
            )
        }
        try {
            val payload = PrivateFeedbackPayload(
                versionName = report.appVersion.ifBlank { BuildConfig.VERSION_NAME },
                versionCode = BuildConfig.VERSION_CODE,
                category = report.category,
                title = report.title.trim(),
                description = report.description.trim(),
                screenContext = report.screenContext.trim(),
                deviceSummary = report.deviceSummary.ifBlank { buildAnonymousDeviceSummary() },
            )
            val bodyBytes = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
            val conn = (URL(endpointUrl.trim()).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 10_000
                readTimeout = 12_000
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("User-Agent", "Zabanino-Android/${BuildConfig.VERSION_NAME}")
                if (appKey.isNotBlank()) {
                    setRequestProperty("X-Zabanino-App-Key", appKey)
                }
            }
            conn.outputStream.use { it.write(bodyBytes) }
            val code = conn.responseCode
            val responseBody = runCatching {
                (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    .orEmpty()
            }.getOrDefault("")
            conn.disconnect()

            if (code in 200..299) {
                val parsed = runCatching { json.decodeFromString<FeedbackRelayResponse>(responseBody) }.getOrNull()
                val ref = parsed?.reference?.takeIf { it.isNotBlank() } ?: "ZBN-${report.id}"
                FeedbackDispatchResult.SentPrivately(ref)
            } else {
                FeedbackDispatchResult.SavedLocally(
                    reasonFa = "ارسال در این لحظه انجام نشد (کد $code). گزارش در صف محلی ذخیره شد تا بعداً دوباره ارسال شود.",
                    reasonEn = "Temporary delivery error (HTTP $code). Saved in your local outbox for retry.",
                )
            }
        } catch (_: Exception) {
            FeedbackDispatchResult.SavedLocally(
                reasonFa = "اتصال اینترنت برقرار نیست؛ گزارش در صف محلی ذخیره شد و با اتصال به اینترنت می‌توانید با یک لمس ارسال کنید.",
                reasonEn = "You appear offline — report saved safely in your local outbox to retry once connected.",
            )
        }
    }

    fun formatShareableSummary(report: FeedbackReportEntity): String {
        val cat = runCatching { FeedbackCategory.valueOf(report.category) }.getOrDefault(FeedbackCategory.BUG_REPORT)
        return buildString {
            appendLine("[Zabanino Private Feedback • v${report.appVersion}]")
            appendLine("Category: ${cat.name}")
            appendLine("Title: ${report.title}")
            if (report.screenContext.isNotBlank()) appendLine("Section: ${report.screenContext}")
            appendLine("Device: ${report.deviceSummary}")
            appendLine("---")
            appendLine(report.description)
        }
    }

    fun sharePrivatelyViaSystemChooser(context: Context, report: FeedbackReportEntity): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "[Zabanino v${report.appVersion}] ${report.title}")
                putExtra(Intent.EXTRA_TEXT, formatShareableSummary(report))
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Send Private Feedback").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }
}
