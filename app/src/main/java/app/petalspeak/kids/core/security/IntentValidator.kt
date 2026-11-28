package app.petalspeak.kids.core.security

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * Validates incoming Activity Intents safely (per Android Intent Security skill).
 * Blocks nested intent redirection, forbidden URI grant flags, and untrusted payloads.
 */
object IntentValidator {

    private val allowedActions = setOf(
        Intent.ACTION_MAIN,
        Intent.ACTION_VIEW,
    )

    fun isSafeLaunchIntent(intent: Intent?): Boolean {
        if (intent == null) return true
        val action = intent.action
        if (action != null && action !in allowedActions) {
            return false
        }
        val forbiddenFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
            Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
        if ((intent.flags and forbiddenFlags) != 0) {
            return false
        }
        return true
    }

    fun sanitizeUnitDeepLink(intent: Intent?): String? {
        if (!isSafeLaunchIntent(intent)) return null
        val raw = runCatching { intent?.getStringExtra("unit_id") }.getOrNull() ?: return null
        return if (Regex("^(welcome|unit_0[1-9]|checkpoint_0[1-3])$").matches(raw)) raw else null
    }
}

/**
 * Copies custom A4 printable PDFs from app assets into strictly scoped cache/printables/
 * for Android PrintManager or scoped FileProvider sharing (never wildcard paths!).
 */
object PrintablePdfExporter {

    private val allowedFileNameRegex = Regex("^[a-z0-9_]+\\.pdf$")

    fun copyToScopedCache(context: Context, pdfAssetPath: String): File? {
        val fileName = pdfAssetPath.substringAfterLast('/')
        if (!allowedFileNameRegex.matches(fileName)) return null
        val dir = File(context.cacheDir, "printables").apply { mkdirs() }
        val outFile = File(dir, fileName)
        return runCatching {
            context.assets.open(pdfAssetPath).use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
            outFile
        }.getOrNull()
    }

    fun printA4Pdf(context: Context, pdfAssetPath: String, jobTitle: String): Boolean {
        val file = copyToScopedCache(context, pdfAssetPath) ?: return false
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?,
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(file.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback,
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .build()
        printManager.print(jobTitle, adapter, attrs)
        return true
    }

    fun shareA4Pdf(context: Context, pdfAssetPath: String, title: String): Boolean {
        val file = copyToScopedCache(context, pdfAssetPath) ?: return false
        val authority = "${context.packageName}.printables.provider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return runCatching {
            context.startActivity(Intent.createChooser(shareIntent, title))
            true
        }.getOrDefault(false)
    }
}
