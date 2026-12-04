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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.zabanino.kids.BuildConfig
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.network.AppUpdateManager
import app.zabanino.kids.core.network.FeedbackDispatchResult
import app.zabanino.kids.core.network.PrivateFeedbackClient
import app.zabanino.kids.core.network.ReleaseUpdateInfo
import app.zabanino.kids.core.network.UpdateCheckResult
import app.zabanino.kids.core.network.UpdateDownloadResult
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
import java.io.File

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
    onSubmitReport: suspend (FeedbackCategory, String, String, String) -> FeedbackDispatchResult,
    onRetryReport: suspend (FeedbackReportEntity) -> FeedbackDispatchResult,
    onDeleteReport: (Long) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var category by remember { mutableStateOf(FeedbackCategory.BUG_REPORT) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var retryingReportId by remember { mutableLongStateOf(0L) }
    var bannerMessage by remember { mutableStateOf<String?>(null) }
    var bannerSuccess by remember { mutableStateOf(false) }

    val errShortTitle = tr("لطفاً عنوان کوتاه (حداقل ۳ کاراکتر) بنویسید.", "Please enter a short title (at least 3 characters).")
    val errShortDesc = tr("لطفاً توضیح کوتاه (حداقل ۵ کاراکتر) بنویسید.", "Please enter a brief description (at least 5 characters).")
    val sentOkPrefix = tr("گزارش شما با موفقیت و کاملاً خصوصی ارسال شد! کد پیگیری: ", "Submitted privately to the developer! Reference: ")
    val sendFailedMessage = tr("ارسال انجام نشد؛ متن گزارش را نگه داشتیم تا دوباره تلاش کنید.", "Submission failed; your draft is still here so you can retry.")
    val retryFailedMessage = tr("ارسال ناموفق بود؛ گزارش در صف محلی باقی ماند.", "Retry failed; the report remains safely queued.")
    val relayConfigured = PrivateFeedbackClient.isRelayConfigured()
    val relayOnlineLabel = tr("نشانی رله پیکربندی شده", "Relay Endpoint Configured")
    val relayOfflineLabel = tr("صف محلی؛ رله پیکربندی نیست", "Local Queue; Relay Not Configured")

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
            modifier = Modifier.fillMaxSize().imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PetalColors.TealLight.copy(alpha = 0.4f),
                    borderColor = PetalColors.Teal.copy(alpha = 0.35f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = PetalColors.Teal)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr("۱۰۰٪ محرمانه — فقط توسعه‌دهنده می‌بیند", "100% Private — Visible Only to Developer"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                tr(
                                    "پیام شما هرگز در صفحه عمومی گیت‌هاب نمایش داده نمی‌شود و هیچ نام یا اطلاعات شخصی کودک ارسال نمی‌گردد.",
                                    "Your report is NEVER posted publicly, and no child name or personal data is ever attached.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (!relayConfigured) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    tr(
                                        "در این نسخه نشانی رله تنظیم نشده است؛ گزارش‌ها فقط روی دستگاه می‌مانند تا رله در پیکربندی انتشار فعال شود.",
                                        "This build has no relay endpoint configured. Reports will remain on this device until release configuration provides one.",
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PetalColors.WarmOrange,
                                )
                            }
                        }
                        TagPill(
                            text = if (relayConfigured) relayOnlineLabel else relayOfflineLabel,
                            color = PetalColors.Teal,
                        )
                    }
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
                    Text(
                        text = tr(
                            "اطلاعات فنی ناشناس پیوست‌شده: زبانینو v${BuildConfig.VERSION_NAME} • ${PrivateFeedbackClient.buildAnonymousDeviceSummary()}",
                            "Anonymous technical info attached: Zabanino v${BuildConfig.VERSION_NAME} • ${PrivateFeedbackClient.buildAnonymousDeviceSummary()}",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                    val res = onSubmitReport(category, title, description, section)
                                    when (res) {
                                    is FeedbackDispatchResult.SentPrivately -> {
                                        bannerSuccess = true
                                        bannerMessage = "$sentOkPrefix${res.reference}"
                                        title = ""
                                        description = ""
                                        section = ""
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
 * In-App Self-Updater Screen backed by GitHub Releases (has2sanbaba/App-English).
 * - Strictly user/parent-triggered (never polls in the background).
 * - Checks SemVer, displays changelog, streams APK with live SHA-256 verification,
 *   verifies packageName & versionCode, guides Android 8+ unknown-sources permission, and launches installer.
 */
@Composable
fun AppUpdateScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isChecking by remember { mutableStateOf(false) }
    var checkResult by remember { mutableStateOf<UpdateCheckResult?>(null) }

    var isDownloading by remember { mutableStateOf(false) }
    var downloadedBytes by remember { mutableLongStateOf(0L) }
    var totalBytes by remember { mutableLongStateOf(0L) }
    var downloadErrorFa by remember { mutableStateOf<String?>(null) }
    var downloadErrorEn by remember { mutableStateOf<String?>(null) }
    var readyApk by remember { mutableStateOf<File?>(null) }
    var verifiedChecksum by remember { mutableStateOf(false) }
    var needsInstallPermission by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PetalTopBar(
            title = tr("به‌روزرسانی زبانینو", "Zabanino Software Updates"),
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
                                    "بیلد ${BuildConfig.VERSION_CODE} • دریافت مستقیم و امن از GitHub Releases",
                                    "Build ${BuildConfig.VERSION_CODE} • Verified directly from GitHub Releases",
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
                        enabled = !isChecking && !isDownloading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            isChecking = true
                            downloadErrorFa = null
                            downloadErrorEn = null
                            readyApk = null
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

            when (val res = checkResult) {
                is UpdateCheckResult.UpToDate -> {
                    item {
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
                                        tr("برنامه شما کاملاً به‌روز است!", "You're Up to Date!"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        tr(
                                            "آخرین نسخه منتشرشده (${res.latestTag}) روی دستگاه شما نصب است.",
                                            "You already have the latest release (${res.latestTag}).",
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }

                is UpdateCheckResult.Error -> {
                    item {
                        PetalCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = PetalColors.CoralLight.copy(alpha = 0.45f),
                        ) {
                            Text(
                                text = tr(res.messageFa, res.messageEn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PetalColors.Coral,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                is UpdateCheckResult.Available -> {
                    item {
                        UpdateAvailableCard(
                            info = res.info,
                            isDownloading = isDownloading,
                            downloadedBytes = downloadedBytes,
                            totalBytes = totalBytes,
                            readyApk = readyApk,
                            verifiedChecksum = verifiedChecksum,
                            needsInstallPermission = needsInstallPermission,
                            errorText = downloadErrorFa?.let { fa -> tr(fa, downloadErrorEn ?: fa) },
                            onStartDownload = {
                                isDownloading = true
                                downloadedBytes = 0L
                                totalBytes = res.info.apkSizeBytes
                                downloadErrorFa = null
                                downloadErrorEn = null
                                readyApk = null
                                scope.launch {
                                    when (
                                        val dl = AppUpdateManager.downloadAndVerifyApk(
                                            context = context,
                                            info = res.info,
                                            onProgress = { cur, tot ->
                                                downloadedBytes = cur
                                                totalBytes = tot
                                            },
                                        )
                                    ) {
                                        is UpdateDownloadResult.ReadyToInstall -> {
                                            readyApk = dl.apkFile
                                            verifiedChecksum = dl.verifiedChecksum
                                            needsInstallPermission = !AppUpdateManager.canRequestPackageInstalls(context)
                                        }
                                        is UpdateDownloadResult.Error -> {
                                            downloadErrorFa = dl.messageFa
                                            downloadErrorEn = dl.messageEn
                                        }
                                    }
                                    isDownloading = false
                                }
                            },
                            onOpenPermissionSettings = {
                                AppUpdateManager.openUnknownSourcesSettings(context)
                                needsInstallPermission = !AppUpdateManager.canRequestPackageInstalls(context)
                            },
                            onInstallNow = { apk ->
                                if (!AppUpdateManager.canRequestPackageInstalls(context)) {
                                    needsInstallPermission = true
                                    AppUpdateManager.openUnknownSourcesSettings(context)
                                } else {
                                    needsInstallPermission = false
                                    AppUpdateManager.launchApkInstaller(context, apk)
                                }
                            },
                        )
                    }
                }

                null -> {
                    item {
                        PetalCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                tr("امنیت به‌روزرسانی درون‌برنامه‌ای", "Verified Update Security"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                tr(
                                    "• هیچ اتصال اینترنتی در پس‌زمینه انجام نمی‌شود.\n• پیش از نصب، امضای SHA-256، شناسه بسته و شماره نسخه APK به‌صورت خودکار بررسی می‌شود.\n• تمام پیشرفت و ستاره‌های کودک هنگام به‌روزرسانی حفظ می‌شوند.",
                                    "• Zero background network checks.\n• SHA-256 checksum, package signature ID, and versionCode are automatically verified before install.\n• All child profiles, stars, and progress are preserved seamlessly.",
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
}

@Composable
private fun UpdateAvailableCard(
    info: ReleaseUpdateInfo,
    isDownloading: Boolean,
    downloadedBytes: Long,
    totalBytes: Long,
    readyApk: File?,
    verifiedChecksum: Boolean,
    needsInstallPermission: Boolean,
    errorText: String?,
    onStartDownload: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onInstallNow: (File) -> Unit,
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
                text = tr("نسخه جدید آماده است!", "New Version Available!"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = PetalColors.Purple,
            )
            TagPill(text = info.tagName, color = PetalColors.Purple)
        }
        Spacer(Modifier.height(4.dp))
        val sizeMb = if (info.apkSizeBytes > 0) String.format(java.util.Locale.US, "%.1f MB", info.apkSizeBytes / (1024.0 * 1024.0)) else ""
        Text(
            text = "${info.releaseTitle}${if (sizeMb.isNotBlank()) " • $sizeMb" else ""}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (info.releaseNotes.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("تغییرات این نسخه:", "What's New:"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = info.releaseNotes.take(900),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        if (isDownloading) {
            Spacer(Modifier.height(12.dp))
            val fraction = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
                color = PetalColors.Teal,
            )
            Spacer(Modifier.height(4.dp))
            val curMb = String.format(java.util.Locale.US, "%.1f", downloadedBytes / (1024.0 * 1024.0))
            val totMb = String.format(java.util.Locale.US, "%.1f", totalBytes / (1024.0 * 1024.0))
            Text(
                text = tr("در حال دانلود و بررسی امنیتی... $curMb / $totMb مگابایت", "Downloading & verifying... $curMb / $totMb MB"),
                style = MaterialTheme.typography.labelSmall,
            )
        }

        errorText?.let { err ->
            Spacer(Modifier.height(10.dp))
            Text(err, color = PetalColors.Coral, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(14.dp))
        if (readyApk != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = PetalColors.MeadowGreen, modifier = Modifier.size(18.dp))
                Text(
                    text = if (verifiedChecksum) {
                        tr("فایل نصب با امضای SHA-256 تأیید شد!", "APK verified with SHA-256 checksum!")
                    } else {
                        tr("شناسه بسته و نسخه فایل نصب تأیید شد!", "APK package ID & version verified!")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = PetalColors.MeadowGreen,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(10.dp))
            if (needsInstallPermission) {
                OutlinedButton(
                    onClick = onOpenPermissionSettings,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(tr("۱. فعال‌سازی مجوز «نصب از این منبع» در اندروید", "1. Allow 'Install unknown apps' in Android"))
                }
                Spacer(Modifier.height(8.dp))
            }
            PrimaryPillButton(
                text = tr("نصب نسخه ${info.tagName}", "Install ${info.tagName}"),
                icon = Icons.Rounded.InstallMobile,
                containerColor = PetalColors.MeadowGreen,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onInstallNow(readyApk) },
            )
        } else {
            PrimaryPillButton(
                text = tr("دانلود و بررسی امنیتی فایل نصب", "Download & Verify Update"),
                icon = Icons.Rounded.Download,
                enabled = !isDownloading,
                modifier = Modifier.fillMaxWidth(),
                onClick = onStartDownload,
            )
        }
    }
}
