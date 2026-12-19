package app.zabanino.kids.ui.features.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.zabanino.kids.BuildConfig
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.network.AppUpdateManager
import app.zabanino.kids.core.network.FeedbackAttachmentSelection
import app.zabanino.kids.core.network.FeedbackAttachmentStorage
import app.zabanino.kids.core.network.FeedbackDispatchResult
import app.zabanino.kids.core.network.PrivateFeedbackClient
import app.zabanino.kids.core.network.ReleaseUpdateInfo
import app.zabanino.kids.core.network.UpdateCheckResult
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.data.database.FeedbackCategory
import app.zabanino.kids.data.database.FeedbackReportEntity
import app.zabanino.kids.data.database.FeedbackSyncStatus
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PetalTopBar
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipMascot
import app.zabanino.kids.ui.components.PrimaryPillButton
import app.zabanino.kids.ui.components.TagPill
import app.zabanino.kids.ui.state.AppUiState
import kotlinx.coroutines.launch

/**
 * In-App Private Bug Report & Feature Suggestions Screen.
 * - Reports are NEVER posted to the public GitHub repository.
 * - Sent over HTTPS to the private serverless relay -> Private GitHub Issue triage repo.
 * - Offline-first Room outbox keeps every report safe with 1-tap Retry or Private Share.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrivateFeedbackScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onSubmitReport: suspend (FeedbackCategory, String, String, String, List<FeedbackAttachmentSelection>) -> FeedbackDispatchResult,
    onRetryReport: suspend (FeedbackReportEntity) -> FeedbackDispatchResult,
    onDeleteReport: (Long) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var category by remember { mutableStateOf(FeedbackCategory.BUG_REPORT) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("") }
    var attachments by remember { mutableStateOf<List<FeedbackAttachmentSelection>>(emptyList()) }
    var attachmentError by remember { mutableStateOf<String?>(null) }
    val unsupportedAttachmentMessage = tr("نوع یکی از فایل‌ها پشتیبانی نمی‌شود یا پسوند و محتوا سازگار نیست.", "One selected file type is unsupported or its extension does not match.")
    val attachmentLimitMessage = tr("حداکثر ۳ فایل و در مجموع ۳ مگابایت مجاز است.", "Choose up to 3 files, no more than 3 MiB in total.")
    val attachmentReadFailureMessage = tr("یکی از پیوست‌ها خوانده نشد یا از حد مجاز بزرگ‌تر است؛ فایل دیگری انتخاب کنید.", "An attachment could not be read or exceeds the size limit. Choose a different file.")
    val attachmentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { selectedUris ->
        val inspected = selectedUris.distinctBy { it.toString() }.mapNotNull { uri ->
            runCatching { FeedbackAttachmentStorage.inspect(context, uri) }.getOrNull()
        }
        val allValid = inspected.size == selectedUris.distinctBy { it.toString() }.size
        val totalKnownBytes = inspected.sumOf { it.sizeBytes.coerceAtLeast(0L) }
        if (!allValid) {
            attachmentError = unsupportedAttachmentMessage
        } else if (inspected.size > FeedbackAttachmentStorage.MAX_ATTACHMENTS || totalKnownBytes > FeedbackAttachmentStorage.MAX_TOTAL_BYTES) {
            attachmentError = attachmentLimitMessage
        } else {
            attachments = inspected
            attachmentError = null
        }
    }
    var isSending by remember { mutableStateOf(false) }
    var retryingReportId by remember { mutableLongStateOf(0L) }
    var bannerMessage by remember { mutableStateOf<String?>(null) }
    var bannerSuccess by remember { mutableStateOf(false) }

    val errShortTitle = tr("لطفاً عنوان کوتاه (حداقل ۳ کاراکتر) بنویسید.", "Please enter a short title (at least 3 characters).")
    val errShortDesc = tr("لطفاً توضیح کوتاه (حداقل ۵ کاراکتر) بنویسید.", "Please enter a brief description (at least 5 characters).")
    val sentOkPrefix = tr("گزارش شما با موفقیت و کاملاً خصوصی ارسال شد! کد پیگیری: ", "Submitted privately to the developer! Reference: ")
    val sendFailedMessage = tr("ارسال انجام نشد؛ متن گزارش را نگه داشتیم تا دوباره تلاش کنید.", "Submission failed; your draft is still here so you can retry.")
    val retryFailedMessage = tr("ارسال ناموفق بود؛ گزارش در صف محلی باقی ماند.", "Retry failed; the report remains safely queued.")
    val relayConfigured = remember { PrivateFeedbackClient.isRelayConfigured() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PetalTopBar(
            title = tr("گزارش خطا و پیشنهاد خصوصی", "Private Feedback & Bug Report"),
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().imePadding().testTag("feedback_screen_form"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "feedback_delivery_status") {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (relayConfigured) PetalColors.MeadowGreenLight.copy(alpha = 0.55f)
                    else PetalColors.SunnyGoldLight,
                ) {
                    Text(
                        text = if (relayConfigured) {
                            tr(
                                "ارسال خصوصی در این نسخه پیکربندی شده است. برای ارسال، اینترنت لازم است؛ اگر سرویس پاسخ ندهد گزارش در همین دستگاه می‌ماند و می‌توانید دوباره تلاش کنید.",
                                "Private delivery is configured in this build. Internet is required; if the relay cannot confirm delivery, the report stays on this device for retry.",
                            )
                        } else {
                            tr(
                                "ارسال خصوصی در این نسخه فعال نشده است؛ گزارش فقط روی دستگاه ذخیره می‌شود. برای ارسال واقعی، سرور خصوصی و دو کلید Release را طبق راهنمای راه‌اندازی تنظیم و نسخه جدید بسازید.",
                                "Private delivery is not configured in this build, so reports are saved only on this device. Configure the private relay and both Release secrets, then install a newly built release to send them.",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
            item {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tr("نوع پیام", "Category"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            FeedbackCategory.BUG_REPORT to tr("گزارش خطا", "Bug Report"),
                            FeedbackCategory.FEATURE_SUGGESTION to tr("پیشنهاد جدید", "Suggestion"),
                            FeedbackCategory.CONTENT_CORRECTION to tr("اصلاح محتوا", "Content Fix"),
                            FeedbackCategory.UI_IMPROVEMENT to tr("بهبود طراحی", "UI / UX"),
                        ).forEach { (cat, label) ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(label) },
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 100) title = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(tr("عنوان کوتاه", "Short Title")) },
                        placeholder = { Text(tr("مثلاً: مشکل صدا در یونیت ۴ یا پیشنهاد بازی جدید", "e.g., Audio glitch in Unit 4 or new game idea")) },
                        shape = RoundedCornerShape(16.dp),
                    )

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = section,
                        onValueChange = { if (it.length <= 60) section = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(tr("بخش مربوطه (اختیاری)", "Related Screen / Unit (optional)")) },
                        placeholder = { Text(tr("مثلاً: یونیت ۲، بازی‌ها، آزمون استارترز", "e.g., Unit 2, Games, Starters")) },
                        shape = RoundedCornerShape(16.dp),
                    )

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (it.length <= 2000) description = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 8,
                        label = { Text(tr("توضیحات کامل", "Details")) },
                        placeholder = {
                            Text(
                                tr(
                                    "چه اتفاقی افتاد یا چه پیشنهادی برای بهتر شدن زبانینو دارید؟",
                                    "Tell us what happened or how we can make Zabanino even better...",
                                ),
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                    )

                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { attachmentPickerLauncher.launch(FeedbackAttachmentStorage.supportedMimeTypes) },
                        enabled = !isSending && attachments.size < FeedbackAttachmentStorage.MAX_ATTACHMENTS,
                    ) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" " + tr("افزودن تصویر یا فایل", "Add image or file"))
                    }
                    Text(
                        text = tr(
                            "تا ۳ فایل، هرکدام حداکثر ۱ مگابایت (تصویر، PDF، متن، JSON یا CSV). انتخاب با شماست؛ فایل‌ها فقط همراه گزارش خصوصی ارسال می‌شوند.",
                            "Up to 3 files, max 1 MiB each (images, PDF, text, JSON, or CSV). Files are only sent with this private report.",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    attachments.forEachIndexed { index, attachment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${attachment.fileName} • ${if (attachment.sizeBytes >= 0) "${(attachment.sizeBytes / 1024).coerceAtLeast(1)} KB" else "size checked on send"}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { attachments = attachments.filterIndexed { i, _ -> i != index } }) {
                                Icon(Icons.Rounded.Close, contentDescription = tr("حذف پیوست", "Remove attachment"))
                            }
                        }
                    }
                    attachmentError?.let { message ->
                        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        text = tr(
                            "اطلاعات فنی ناشناس پیوست‌شده: زبانینو v${BuildConfig.VERSION_NAME} • ${PrivateFeedbackClient.buildAnonymousDeviceSummary()}",
                            "Anonymous technical info attached: Zabanino v${BuildConfig.VERSION_NAME} • ${PrivateFeedbackClient.buildAnonymousDeviceSummary()}",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tr(
                            "برای حفظ حریم خصوصی، نام کودک یا اطلاعات شناسایی‌کننده را در متن گزارش ننویسید.",
                            "To protect privacy, do not include a child's name or other identifying information in your report.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )

                    bannerMessage?.let { msg ->
                        Spacer(Modifier.height(10.dp))
                        PetalCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = if (bannerSuccess) PetalColors.MeadowGreenLight else PetalColors.SunnyGoldLight,
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    PrimaryPillButton(
                        text = if (isSending) tr("در حال ارسال...", "Sending...") else tr("ارسال خصوصی گزارش", "Send Privately"),
                        icon = Icons.AutoMirrored.Rounded.Send,
                        enabled = !isSending,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (title.trim().length < 3) {
                                bannerSuccess = false
                                bannerMessage = errShortTitle
                                return@PrimaryPillButton
                            }
                            if (description.trim().length < 5) {
                                bannerSuccess = false
                                bannerMessage = errShortDesc
                                return@PrimaryPillButton
                            }
                            isSending = true
                            bannerMessage = null
                            scope.launch {
                                try {
                                    val res = onSubmitReport(category, title, description, section, attachments)
                                    when (res) {
                                    is FeedbackDispatchResult.SentPrivately -> {
                                        bannerSuccess = true
                                        bannerMessage = "$sentOkPrefix${res.reference}"
                                        title = ""
                                        description = ""
                                        section = ""
                                        attachments = emptyList()
                                        attachmentError = null
                                    }
                                    is FeedbackDispatchResult.SavedLocally -> {
                                        // Keep the draft visible until delivery is confirmed. The report
                                        // is also safely queued below for an explicit retry.
                                        bannerSuccess = false
                                        bannerMessage = if (state.settings.language == app.zabanino.kids.data.settings.UiLanguage.PERSIAN) {
                                            res.reasonFa
                                        } else {
                                            res.reasonEn
                                        }
                                    }
                                    }
                                } catch (_: IllegalArgumentException) {
                                    bannerSuccess = false
                                    bannerMessage = attachmentReadFailureMessage
                                } catch (_: Exception) {
                                    bannerSuccess = false
                                    bannerMessage = sendFailedMessage
                                } finally {
                                    isSending = false
                                }
                            }
                        },
                    )
                }
            }

            if (state.feedbackReports.isNotEmpty()) {
                item {
                    Text(
                        tr("گزارش‌های ثبت‌شده شما (${state.feedbackReports.size})", "Your Saved Reports (${state.feedbackReports.size})"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(state.feedbackReports, key = { it.id }) { report ->
                    val sent = report.status == FeedbackSyncStatus.SENT_PRIVATE.name
                    PetalCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = report.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            TagPill(
                                text = if (sent) {
                                    tr("ارسال خصوصی ✓", "Sent ✓")
                                } else {
                                    tr("ذخیره محلی", "Queued")
                                },
                                color = if (sent) PetalColors.MeadowGreen else PetalColors.SunnyGold,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = report.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                        )
                        if (report.attachmentPaths != "[]") {
                            Text(
                                text = tr("پیوست‌ها به‌صورت خصوصی روی دستگاه نگه داشته شده‌اند و با تلاش مجدد ارسال می‌شوند.", "Attachments are kept privately on this device and will be included on retry."),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (report.remoteReference.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tr("کد پیگیری: ${report.remoteReference}", "Reference: ${report.remoteReference}"),
                                style = MaterialTheme.typography.labelSmall,
                                color = PetalColors.Teal,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!sent) {
                                TextButton(
                                    enabled = retryingReportId != report.id,
                                    onClick = {
                                        retryingReportId = report.id
                                        scope.launch {
                                            try {
                                                val res = onRetryReport(report)
                                                bannerSuccess = res is FeedbackDispatchResult.SentPrivately
                                                bannerMessage = when (res) {
                                                    is FeedbackDispatchResult.SentPrivately -> "$sentOkPrefix${res.reference}"
                                                    is FeedbackDispatchResult.SavedLocally ->
                                                        if (state.settings.language == app.zabanino.kids.data.settings.UiLanguage.PERSIAN) res.reasonFa else res.reasonEn
                                                }
                                            } catch (_: Exception) {
                                                bannerSuccess = false
                                                bannerMessage = retryFailedMessage
                                            } finally {
                                                retryingReportId = 0L
                                            }
                                        }
                                    },
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(" " + if (retryingReportId == report.id) tr("در حال تلاش...", "Retrying...") else tr("تلاش مجدد", "Retry"))
                                }
                            }
                            TextButton(
                                onClick = { PrivateFeedbackClient.sharePrivatelyViaSystemChooser(context, report) },
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(" " + tr("اشتراک خصوصی", "Share"))
                            }
                            IconButton(onClick = { onDeleteReport(report.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, tint = PetalColors.Coral)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Parent-triggered version check. APK retrieval and installation are delegated to GitHub's
 * release page, the browser, and Android; this app never requests package-install permission.
 */
@Composable
fun AppUpdateScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isChecking by remember { mutableStateOf(false) }
    var checkResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var releasePageError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PetalTopBar(
            title = tr("به‌روزرسانی زبانینو", "Zabanino Updates"),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PetalColors.TealLight.copy(alpha = 0.4f),
                    borderColor = PetalColors.Teal.copy(alpha = 0.35f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PipMascot(emotion = PipEmotion.HAPPY, size = 70.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr("نسخه نصب‌شده فعلی", "Installed Version"),
                                style = MaterialTheme.typography.labelMedium,
                                color = PetalColors.Teal,
                            )
                            Text(
                                text = "Zabanino v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = tr(
                                    "بیلد ${BuildConfig.VERSION_CODE} • بررسی دستی از صفحه رسمی GitHub",
                                    "Build ${BuildConfig.VERSION_CODE} • Manual check via the official GitHub page",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    PrimaryPillButton(
                        text = if (isChecking) tr("در حال بررسی...", "Checking...") else tr("بررسی وجود نسخه جدید", "Check for Updates"),
                        icon = Icons.Rounded.SystemUpdate,
                        enabled = !isChecking,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            isChecking = true
                            releasePageError = false
                            scope.launch {
                                checkResult = AppUpdateManager.checkForUpdate()
                                isChecking = false
                            }
                        },
                    )
                    if (isChecking) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), color = PetalColors.Teal)
                        }
                    }
                }
            }

            when (val result = checkResult) {
                is UpdateCheckResult.UpToDate -> item {
                    PetalCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = PetalColors.MeadowGreenLight.copy(alpha = 0.6f),
                        borderColor = PetalColors.MeadowGreen.copy(alpha = 0.4f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PetalColors.MeadowGreen, modifier = Modifier.size(30.dp))
                            Column {
                                Text(
                                    tr("برنامه شما به‌روز است", "You're Up to Date"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    tr(
                                        "نسخه نصب‌شده (${result.currentVersion}) هم‌نسخه یا جدیدتر از انتشار پایدار ${result.latestTag} است.",
                                        "Installed v${result.currentVersion} is at least as recent as stable release ${result.latestTag}.",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }

                is UpdateCheckResult.Error -> item {
                    PetalCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = PetalColors.CoralLight.copy(alpha = 0.45f),
                    ) {
                        Text(
                            text = tr(result.messageFa, result.messageEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PetalColors.Coral,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                is UpdateCheckResult.Available -> item {
                    UpdateAvailableCard(
                        info = result.info,
                        openError = releasePageError,
                        onOpenReleasePage = {
                            releasePageError = !AppUpdateManager.openReleasePage(context, result.info.htmlUrl)
                        },
                    )
                }

                null -> item {
                    PetalCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            tr("به‌روزرسانی امن از صفحه رسمی", "Updates from the Official Release Page"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr(
                                "• هیچ بررسی اینترنتی در پس‌زمینه انجام نمی‌شود.\n• برنامه فقط با درخواست والد، اطلاعات نسخه را از GitHub می‌خواند و خودش APK را دانلود یا نصب نمی‌کند.\n• برای دریافت، صفحه رسمی GitHub در مرورگر باز می‌شود. فایل را از همان Release بگیرید و checksum را بررسی کنید.\n• اگر Play Protect هشدار داد، نصب را متوقف کنید و هشدار را بررسی کنید.",
                                "• No background network checks.\n• Only when a parent asks, the app reads release metadata; it never downloads or installs APKs.\n• Downloads are handled on the official GitHub page and by Android. Verify the checksum.\n• If Play Protect warns, stop and investigate the warning.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateAvailableCard(
    info: ReleaseUpdateInfo,
    openError: Boolean,
    onOpenReleasePage: () -> Unit,
) {
    PetalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = PetalColors.PurpleLight.copy(alpha = 0.4f),
        borderColor = PetalColors.Purple.copy(alpha = 0.4f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tr("نسخه جدید در GitHub منتشر شده", "A New GitHub Release Is Available"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = PetalColors.Purple,
            )
            TagPill(text = info.tagName, color = PetalColors.Purple)
        }
        Text(
            text = "${info.releaseTitle}${info.publishedAt.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (info.releaseNotes.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("تغییرات این نسخه:", "What's New:"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(text = info.releaseNotes.take(900), style = MaterialTheme.typography.bodySmall)
            }
        }
        if (openError) {
            Spacer(Modifier.height(8.dp))
            Text(
                tr("مرورگر برای بازکردن صفحه در دسترس نیست.", "No browser is available to open the release page."),
                color = PetalColors.Coral,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(14.dp))
        PrimaryPillButton(
            text = tr("مشاهده و دریافت از صفحه رسمی GitHub", "View and Download from Official GitHub"),
            icon = Icons.Rounded.SystemUpdate,
            containerColor = PetalColors.MeadowGreen,
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenReleasePage,
        )
    }
}
