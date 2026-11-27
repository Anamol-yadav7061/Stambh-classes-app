package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

// बड़े PDF डाउनलोड, अधूरे डाउनलोड को फिर से शुरू करने (Resume) और ऑफ़लाइन स्टोरेज का प्रबंधन
class PdfDownloadManager(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val booksDir: File by lazy { File(context.filesDir, "offline_books").apply { mkdirs() } }
    private val activeDownloads = ConcurrentHashMap.newKeySet<String>()

    private val _downloadProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Float>> = _downloadProgress.asStateFlow()

    private val _downloadedIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadedIds: StateFlow<Set<String>> = _downloadedIds.asStateFlow()

    suspend fun refreshOfflineBooks() = withContext(Dispatchers.IO) {
        _downloadedIds.value = scanOfflineBooks()
    }

    private fun scanOfflineBooks(): Set<String> {
        return booksDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".pdf") && isValidPdfFile(it) }
            ?.map { it.nameWithoutExtension }
            ?.toSet() ?: emptySet()
    }

    fun getLocalPdfFile(bookId: String): File {
        val safeId = bookId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return File(booksDir, "$safeId.pdf")
    }

    fun isDownloaded(bookId: String): Boolean = isValidPdfFile(getLocalPdfFile(bookId))

    fun isValidPdfFile(file: File): Boolean {
        if (!file.exists() || !file.isFile || file.length() < 100L) return false
        return try {
            val header = ByteArray(1024)
            val read = FileInputStream(file).use { it.read(header) }
            if (read <= 0) return false
            String(header, 0, read, Charsets.US_ASCII).contains("%PDF-")
        } catch (_: Exception) {
            false
        }
    }

    fun deleteOfflineBook(bookId: String) {
        getLocalPdfFile(bookId).delete()
        File(booksDir, "${bookId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}.pdf.part").delete()
        _downloadedIds.value = scanOfflineBooks()
    }

    // Google Drive शेयर लिंक को डायरेक्ट डाउनलोड URL में बदलना और HTTP को HTTPS पर अपग्रेड करना
    fun normalizeDownloadUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return ""
        val upgraded = if (trimmed.startsWith("http://", ignoreCase = true)) {
            "https://" + trimmed.substring(7)
        } else {
            trimmed
        }
        val fileIdMatch = Regex("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)").find(upgraded)
        if (fileIdMatch != null) {
            return "https://drive.google.com/uc?export=download&id=${fileIdMatch.groupValues[1]}"
        }
        val openIdMatch = Regex("drive\\.google\\.com/open\\?id=([a-zA-Z0-9_-]+)").find(upgraded)
        if (openIdMatch != null) {
            return "https://drive.google.com/uc?export=download&id=${openIdMatch.groupValues[1]}"
        }
        return upgraded
    }

    // ऑफ़लाइन और रेज़्यूमेबल डाउनलोड (Range header समर्थन के साथ)
    suspend fun downloadBook(bookId: String, rawUrl: String): Result<File> = withContext(Dispatchers.IO) {
        val safeId = bookId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val finalFile = File(booksDir, "$safeId.pdf")
        val partFile = File(booksDir, "$safeId.pdf.part")
        val url = normalizeDownloadUrl(rawUrl)

        if (!activeDownloads.add(bookId)) {
            return@withContext Result.failure(IllegalStateException("Download already in progress"))
        }

        return@withContext try {
            if (url.startsWith("local://")) {
                return@withContext if (isValidPdfFile(finalFile)) {
                    _downloadedIds.value = scanOfflineBooks()
                    Result.success(finalFile)
                } else {
                    Result.failure(
                        IllegalStateException(
                            "यह PDF केवल शिक्षक के फ़ोन पर स्थानीय रूप से सेव है। कृपया एडमिन पैनल में Google Drive / HTTPS लिंक जोड़ें।"
                        )
                    )
                }
            }
            if (!url.startsWith("https://", ignoreCase = true)) {
                return@withContext Result.failure(IllegalArgumentException("Invalid or insecure PDF URL (HTTPS required)"))
            }

            _downloadProgress.update { it + (bookId to 0.01f) }
            val existingBytes = if (partFile.exists()) partFile.length() else 0L
            val requestBuilder = Request.Builder().url(url)
            if (existingBytes > 0L) {
                requestBuilder.addHeader("Range", "bytes=$existingBytes-")
            }

            client.newCall(requestBuilder.build()).execute().use { response ->
                if (!response.isSuccessful && response.code != 206) {
                    if (response.code == 416 && partFile.exists()) {
                        partFile.delete()
                    }
                    throw IllegalStateException("HTTP ${response.code}: ${response.message}")
                }
                val isResumed = response.code == 206
                val body = response.body ?: throw IllegalStateException("Empty response body")
                val contentType = response.header("Content-Type")?.lowercase(Locale.US) ?: ""
                if (contentType.contains("text/html")) {
                    partFile.delete()
                    throw IllegalStateException("लिंक से PDF नहीं मिली (वेबपेज/लॉगिन पेज मिला)। कृपया पब्लिक Google Drive / डायरेक्ट PDF लिंक दें।")
                }
                val contentLength = body.contentLength()
                val totalExpected = if (contentLength > 0) {
                    if (isResumed) existingBytes + contentLength else contentLength
                } else -1L

                FileOutputStream(partFile, isResumed).use { out ->
                    body.byteStream().use { input ->
                        val buffer = ByteArray(16 * 1024)
                        var downloaded = if (isResumed) existingBytes else 0L
                        var bytesRead: Int
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            out.write(buffer, 0, bytesRead)
                            downloaded += bytesRead
                            val progress = if (totalExpected > 0) {
                                (downloaded.toFloat() / totalExpected.toFloat()).coerceIn(0.01f, 0.99f)
                            } else 0.5f
                            _downloadProgress.update { it + (bookId to progress) }
                        }
                    }
                }
            }

            if (isValidPdfFile(partFile)) {
                if (finalFile.exists()) finalFile.delete()
                partFile.renameTo(finalFile)
                _downloadedIds.value = scanOfflineBooks()
                _downloadProgress.update { it - bookId }
                Result.success(finalFile)
            } else {
                partFile.delete()
                _downloadProgress.update { it - bookId }
                Result.failure(IllegalStateException("डाउनलोड की गई फ़ाइल वैध PDF नहीं है / Invalid PDF file"))
            }
        } catch (e: Exception) {
            _downloadProgress.update { it - bookId }
            Result.failure(e)
        } finally {
            activeDownloads.remove(bookId)
        }
    }

    // एडमिन द्वारा फोन से चुनी गई PDF फाइल को ऐप के अंदर कॉपी करना
    suspend fun importLocalPdfFromUri(bookId: String, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        val destFile = getLocalPdfFile(bookId)
        val tempFile = File(booksDir, "${destFile.name}.import_tmp")
        return@withContext try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected file"))

            if (!isValidPdfFile(tempFile)) {
                tempFile.delete()
                return@withContext Result.failure(IllegalStateException("चुनी गई फ़ाइल वैध PDF नहीं है / Selected file is not a valid PDF"))
            }
            if (destFile.exists()) destFile.delete()
            tempFile.renameTo(destFile)
            _downloadedIds.value = scanOfflineBooks()
            val kb = (destFile.length() / 1024L).coerceAtLeast(1L)
            val sizeLabel = if (kb >= 1024) String.format(Locale.US, "%.1f MB", kb / 1024.0) else "$kb KB"
            Result.success(sizeLabel)
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        }
    }
}
