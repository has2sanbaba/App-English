package app.zabanino.kids.core.network

import android.content.Context
import android.content.Intent
import android.os.Build
import app.zabanino.kids.BuildConfig
import app.zabanino.kids.data.database.FeedbackCategory
import app.zabanino.kids.data.database.FeedbackReportEntity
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
    val attachments: List<FeedbackAttachmentUpload> = emptyList(),
)

@Serializable
private data class FeedbackRelayResponse(
    val ok: Boolean = false,
    val reference: String = "",
    val error: String = "",
)

sealed class FeedbackDispatchResult {
    data class SentPrivately(val reference: String) : FeedbackDispatchResult()
    data class SavedLocally(
        val reasonFa: String,
        val reasonEn: String,
        val httpStatus: Int? = null,
    ) : FeedbackDispatchResult()
}

internal fun feedbackSubmissionEndpoint(endpointUrl: String): String? {
    val url = runCatching { URL(endpointUrl.trim()) }.getOrNull() ?: return null
    if (!url.protocol.equals("https", ignoreCase = true) || url.host.isBlank()) return null
    if (url.userInfo != null || url.query != null || url.ref != null) return null

    // Release configuration accepts either the Worker base URL or its /health URL.
    // Reports must go to the Worker root, since POST /health is only a preflight.
    val configuredPath = url.path.trimEnd('/')
    val submissionPath = if (configuredPath.endsWith("/health", ignoreCase = true)) {
        configuredPath.dropLast("/health".length)
    } else {
        configuredPath
    }
    return runCatching {
        URL(url.protocol, url.host, url.port, submissionPath.ifBlank { "/" })
            .toExternalForm()
            .trimEnd('/')
    }.getOrNull()
}

internal fun feedbackRelayFailureMessage(code: Int): Pair<String, String> = when {
    code == 401 -> "کلید امن برنامه با سرویس ارسال هماهنگ نیست؛ گزارش در دستگاه ذخیره شد. تنظیم کلیدها باید بررسی شود." to "The app could not authenticate with the feedback service. The report is saved locally; the relay configuration needs checking."
    code == 400 -> "گزارش یا یکی از پیوست‌ها پذیرفته نشد؛ نوع و اندازهٔ فایل را بررسی کنید. گزارش در دستگاه باقی ماند." to "The report or an attachment was rejected. Check allowed file types and size; the report remains queued locally."
    code == 404 -> "آدرس سرویس ارسال پیدا نشد؛ گزارش در دستگاه ذخیره شد. آدرس Worker باید بررسی شود." to "The feedback endpoint was not found. The report is saved locally; check the Worker URL."
    code == 413 -> "گزارش بیش از اندازه بزرگ است؛ متن را کوتاه‌تر کنید." to "The report is too large. Please shorten it."
    code == 503 -> "سرویس ارسال هنوز کامل پیکربندی نشده؛ گزارش در دستگاه ذخیره شد." to "The feedback relay is not fully configured. The report is saved locally; check the relay setup."
    code == 502 -> "ارسال گزارش با مشکل روبه‌رو شد؛ گزارش در دستگاه ذخیره شد و بعداً می‌توانید دوباره تلاش کنید." to "The report could not be delivered. It is saved on this device so you can retry later."
    code !in 200..299 -> "ارسال انجام نشد (کد $code). گزارش در صف دستگاه نگه داشته شد." to "Delivery failed (HTTP $code). The report remains queued on this device."
    else -> "پاسخ سرویس قابل تأیید نبود؛ گزارش در صف دستگاه نگه داشته شد." to "The relay returned an unconfirmed response; the report remains queued on this device."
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

    fun isRelayConfigured(
        endpointUrl: String = BuildConfig.FEEDBACK_ENDPOINT_URL,
        appKey: String = BuildConfig.FEEDBACK_APP_KEY,
    ): Boolean {
        return feedbackSubmissionEndpoint(endpointUrl) != null && appKey.isNotBlank()
    }

    suspend fun sendPrivately(
        report: FeedbackReportEntity,
        endpointUrl: String = BuildConfig.FEEDBACK_ENDPOINT_URL,
        appKey: String = BuildConfig.FEEDBACK_APP_KEY,
        context: Context? = null,
    ): FeedbackDispatchResult = withContext(Dispatchers.IO) {
        if (!isRelayConfigured(endpointUrl, appKey)) {
            return@withContext FeedbackDispatchResult.SavedLocally(
                reasonFa = "گزارش با امنیت کامل در حافظه دستگاه ذخیره شد! به محض فعال شدن سرویس ارسال خصوصی، می‌توانید آن را ارسال یا مستقیم به توسعه‌دهنده بفرستید.",
                reasonEn = "Saved privately in your local outbox! Once the private feedback relay is enabled, tap Retry or share privately with the developer.",
            )
        }
        try {
            val storedAttachments = runCatching { FeedbackAttachmentStorage.decode(report.attachmentPaths) }
                .getOrElse {
                    return@withContext FeedbackDispatchResult.SavedLocally(
                        reasonFa = "اطلاعات پیوست صف‌شده قابل خواندن نیست؛ گزارش روی دستگاه باقی ماند.",
                        reasonEn = "Queued attachment metadata is unreadable; the report remains on this device.",
                    )
                }
            val uploadAttachments = if (storedAttachments.isEmpty()) {
                emptyList()
            } else {
                val attachmentContext = context ?: return@withContext FeedbackDispatchResult.SavedLocally(
                    reasonFa = "برای ارسال پیوست، دسترسی امن به فایل صف‌شده فراهم نیست؛ گزارش محلی باقی ماند.",
                    reasonEn = "Queued attachment storage is unavailable; the report remains on this device.",
                )
                runCatching { FeedbackAttachmentStorage.readForUpload(attachmentContext, storedAttachments) }
                    .getOrElse {
                        return@withContext FeedbackDispatchResult.SavedLocally(
                            reasonFa = "خواندن یکی از پیوست‌های ذخیره‌شده ناموفق بود؛ گزارش در دستگاه باقی ماند.",
                            reasonEn = "A queued attachment could not be read. The report remains on this device.",
                        )
                    }
            }
            val payload = PrivateFeedbackPayload(
                versionName = report.appVersion.ifBlank { BuildConfig.VERSION_NAME },
                versionCode = BuildConfig.VERSION_CODE,
                category = report.category,
                title = report.title.trim(),
                description = report.description.trim(),
                screenContext = report.screenContext.trim(),
                deviceSummary = report.deviceSummary.ifBlank { buildAnonymousDeviceSummary() },
                attachments = uploadAttachments,
            )
            val bodyBytes = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
            if (bodyBytes.size > 5 * 1024 * 1024) {
                return@withContext FeedbackDispatchResult.SavedLocally(
                    reasonFa = "حجم گزارش و پیوست‌ها از حد مجاز بیشتر است؛ فایل کوچک‌تری انتخاب کنید.",
                    reasonEn = "The report and attachments exceed the upload limit. Choose smaller files.",
                )
            }
            val submissionEndpoint = feedbackSubmissionEndpoint(endpointUrl)
                ?: return@withContext FeedbackDispatchResult.SavedLocally(
                    reasonFa = "آدرس سرویس ارسال معتبر نیست؛ گزارش در دستگاه ذخیره شد.",
                    reasonEn = "The feedback service URL is invalid. The report is saved locally.",
                )
            val conn = (URL(submissionEndpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 10_000
                readTimeout = 30_000
                setFixedLengthStreamingMode(bodyBytes.size)
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("User-Agent", "Zabanino-Android/${BuildConfig.VERSION_NAME}")
                if (appKey.isNotBlank()) {
                    setRequestProperty("X-Zabanino-App-Key", appKey)
                }
            }
            conn.setRequestProperty("Accept", "application/json")
            conn.outputStream.use { it.write(bodyBytes) }
            val code = conn.responseCode
            val responseBody = runCatching {
                (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    .orEmpty()
            }.getOrDefault("")
            conn.disconnect()

            val parsed = runCatching { json.decodeFromString<FeedbackRelayResponse>(responseBody) }.getOrNull()
            if (code in 200..299 && parsed?.ok == true && parsed.reference.isNotBlank()) {
                FeedbackDispatchResult.SentPrivately(parsed.reference)
            } else {
                val (reasonFa, reasonEn) = feedbackRelayFailureMessage(code)
                FeedbackDispatchResult.SavedLocally(reasonFa, reasonEn, httpStatus = code)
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
