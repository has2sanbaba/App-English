package app.zabanino.kids.core.network

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

/** User-selected files are copied into app-private storage so queued reports survive retries. */
@Serializable
data class StoredFeedbackAttachment(
    val filePath: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Int,
)

data class FeedbackAttachmentSelection(
    val uri: Uri,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
)

object FeedbackAttachmentStorage {
    const val MAX_ATTACHMENTS = 3
    const val MAX_ATTACHMENT_BYTES = 1024 * 1024
    const val MAX_TOTAL_BYTES = 3 * 1024 * 1024
    private const val MAX_PENDING_ATTACHMENT_STORAGE_BYTES = 10 * 1024 * 1024

    private val mimeByExtension = mapOf(
        "png" to "image/png",
        "jpg" to "image/jpeg",
        "jpeg" to "image/jpeg",
        "gif" to "image/gif",
        "pdf" to "application/pdf",
        "txt" to "text/plain",
        "log" to "text/plain",
        "json" to "application/json",
        "csv" to "text/csv",
    )
    val supportedMimeTypes: Array<String> = mimeByExtension.values.distinct().toTypedArray()
    private val json = Json

    fun inspect(context: Context, uri: Uri): FeedbackAttachmentSelection {
        val resolver = context.contentResolver
        val displayName = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }.orEmpty().ifBlank { "attachment" }
        val extension = displayName.substringAfterLast('.', "").lowercase()
        val expectedMime = mimeByExtension[extension]
            ?: throw IllegalArgumentException("Unsupported file type")
        val providerMime = resolver.getType(uri)?.lowercase()
        if (providerMime != null && providerMime != expectedMime && providerMime != "application/octet-stream") {
            throw IllegalArgumentException("File type does not match its extension")
        }
        val size = resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else -1L
        } ?: -1L
        if (size > MAX_ATTACHMENT_BYTES) throw IllegalArgumentException("File exceeds 1 MiB")
        return FeedbackAttachmentSelection(uri, sanitizeName(displayName), expectedMime, size)
    }

    fun copySelectionsToPrivateStorage(context: Context, selections: List<FeedbackAttachmentSelection>): List<StoredFeedbackAttachment> {
        if (selections.isEmpty()) return emptyList()
        require(selections.size <= MAX_ATTACHMENTS) { "Choose no more than $MAX_ATTACHMENTS files" }
        val root = File(context.filesDir, "feedback-attachments").canonicalFile.apply { mkdirs() }
        val pendingBytes = root.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        require(pendingBytes <= MAX_PENDING_ATTACHMENT_STORAGE_BYTES) { "Pending attachments exceed local storage allowance" }
        val reportDirectory = File(root, UUID.randomUUID().toString()).canonicalFile.apply { mkdirs() }
        val copied = mutableListOf<StoredFeedbackAttachment>()
        var totalBytes = 0
        try {
            selections.forEachIndexed { index, selection ->
                val expectedMime = mimeByExtension[selection.fileName.substringAfterLast('.', "").lowercase()]
                require(expectedMime != null && expectedMime == selection.mimeType) { "Unsupported file type" }
                val file = File(reportDirectory, "${index}_${selection.fileName}").canonicalFile
                require(file.parentFile == reportDirectory && file.path.startsWith(root.path + File.separator)) { "Invalid attachment path" }
                var size = 0
                context.contentResolver.openInputStream(selection.uri)?.use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            size += read
                            totalBytes += read
                            require(size <= MAX_ATTACHMENT_BYTES && totalBytes <= MAX_TOTAL_BYTES) { "Selected files exceed the size limit" }
                            require(pendingBytes + totalBytes <= MAX_PENDING_ATTACHMENT_STORAGE_BYTES) { "Pending attachments exceed local storage allowance" }
                            output.write(buffer, 0, read)
                        }
                    }
                } ?: throw IllegalArgumentException("Unable to read selected file")
                require(size > 0) { "Empty files are not accepted" }
                copied += StoredFeedbackAttachment(file.path, selection.fileName, selection.mimeType, size)
            }
            return copied
        } catch (error: Exception) {
            reportDirectory.deleteRecursively()
            throw error
        }
    }

    fun encode(attachments: List<StoredFeedbackAttachment>): String = json.encodeToString(attachments)

    fun decode(encoded: String): List<StoredFeedbackAttachment> =
        json.decodeFromString<List<StoredFeedbackAttachment>>(encoded)

    fun deleteFromEncoded(context: Context, encoded: String) {
        runCatching { decode(encoded) }.getOrNull()?.let { deletePrivateCopies(context, it) }
    }

    fun deletePrivateCopies(context: Context, attachments: List<StoredFeedbackAttachment>) {
        val root = File(context.filesDir, "feedback-attachments").canonicalFile
        attachments.forEach { attachment ->
            runCatching {
                val file = File(attachment.filePath).canonicalFile
                if (file.path.startsWith(root.path + File.separator)) file.delete()
                val reportDir = file.parentFile
                if (reportDir?.parentFile == root) reportDir.delete()
            }
        }
    }

    fun readForUpload(context: Context, attachments: List<StoredFeedbackAttachment>): List<FeedbackAttachmentUpload> {
        val root = File(context.filesDir, "feedback-attachments").canonicalFile
        var totalBytes = 0
        return attachments.map { attachment ->
            val file = File(attachment.filePath).canonicalFile
            require(file.path.startsWith(root.path + File.separator) && file.isFile) { "Queued attachment is missing" }
            val size = file.length()
            require(size in 1..MAX_ATTACHMENT_BYTES.toLong()) { "Queued attachment size is invalid" }
            totalBytes += size.toInt()
            require(totalBytes <= MAX_TOTAL_BYTES) { "Queued attachments exceed size limit" }
            require(mimeByExtension[attachment.fileName.substringAfterLast('.', "").lowercase()] == attachment.mimeType) {
                "Queued attachment type is invalid"
            }
            FeedbackAttachmentUpload(attachment.fileName, attachment.mimeType, file.readBytes().encodeBase64())
        }
    }

    private fun sanitizeName(name: String): String {
        val base = name.substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trimStart('.')
            .takeLast(100)
        return base.ifBlank { "attachment.txt" }
    }

    private fun ByteArray.encodeBase64(): String = android.util.Base64.encodeToString(this, android.util.Base64.NO_WRAP)
}

@Serializable
data class FeedbackAttachmentUpload(
    val name: String,
    val mimeType: String,
    val base64: String,
)
