package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.graphics.scale
import com.google.firebase.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.max

data class UploadedPdfInfo(
    val downloadUrl: String,
    val sizeLabel: String,
    val sizeMb: Double
)

class FirebaseStorageManager(
    private val context: Context,
    private val storageProvider: () -> FirebaseStorage = { Firebase.storage }
) {
    companion object {
        const val MAX_IMAGE_BYTES = 10L * 1024L * 1024L
        const val MAX_RAW_IMAGE_INPUT_BYTES = 20L * 1024L * 1024L
        const val MAX_PDF_BYTES = 50L * 1024L * 1024L

        fun isCloudUrl(url: String): Boolean {
            val t = url.trim().lowercase(Locale.US)
            return t.startsWith("https://") || t.startsWith("http://")
        }

        fun formatFileSize(bytes: Long): String {
            val kb = (bytes / 1024L).coerceAtLeast(1L)
            return if (kb >= 1024L) {
                String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
            } else {
                "$kb KB"
            }
        }
    }

    private val _uploadProgress = MutableStateFlow<Float?>(null)
    val uploadProgress: StateFlow<Float?> = _uploadProgress.asStateFlow()

    private val _uploadLabel = MutableStateFlow<String?>(null)
    val uploadLabel: StateFlow<String?> = _uploadLabel.asStateFlow()

    suspend fun uploadImage(
        uri: Uri,
        folder: String,
        fileKey: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val rawTemp = File(context.cacheDir, "stambh_img_raw_${System.currentTimeMillis()}.tmp")
        var processedTemp: File? = null
        try {
            _uploadLabel.value = "फोटो तैयार हो रही है..."
            _uploadProgress.value = 0.02f

            copyUriToTempWithLimit(uri, rawTemp, MAX_RAW_IMAGE_INPUT_BYTES)
                ?: return@withContext Result.failure(IllegalStateException("फ़ोटो पढ़ने में असमर्थ / Cannot read image"))

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(rawTemp.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return@withContext Result.failure(
                    IllegalStateException("चुनी गई फ़ाइल वैध फ़ोटो नहीं है / Invalid image file")
                )
            }

            val mime = context.contentResolver.getType(uri)?.lowercase(Locale.US) ?: ""
            val isSmallPng = mime.contains("png") && rawTemp.length() <= 3L * 1024L * 1024L

            val (uploadFile, contentType, ext) = if (isSmallPng && max(bounds.outWidth, bounds.outHeight) <= 1920) {
                Triple(rawTemp, "image/png", "png")
            } else {
                val decoded = decodeSampledBitmap(rawTemp, 1920, 1920)
                    ?: return@withContext Result.failure(IllegalStateException("फ़ोटो डिकोड नहीं हो सकी / Failed to decode image"))
                val outFile = File(context.cacheDir, "stambh_img_up_${System.currentTimeMillis()}.jpg")
                processedTemp = outFile
                try {
                    val scaled = scaleBitmapIfNeeded(decoded, 1920)
                    try {
                        FileOutputStream(outFile).use { fos ->
                            scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                        }
                    } finally {
                        if (scaled !== decoded) scaled.recycle()
                    }
                } finally {
                    decoded.recycle()
                }
                Triple(outFile, "image/jpeg", "jpg")
            }

            if (uploadFile.length() > MAX_IMAGE_BYTES) {
                return@withContext Result.failure(
                    IllegalStateException("फ़ोटो का आकार 10 MB से अधिक है / Image exceeds 10 MB limit")
                )
            }

            val safeFolder = sanitizeSegment(folder).ifBlank { "misc" }
            val safeKey = sanitizeSegment(fileKey).ifBlank { "img" }
            val objectPath = "stambh_goh/images/$safeFolder/${safeKey}_${System.currentTimeMillis()}.$ext"
            val storageRef = storageProvider().reference.child(objectPath)
            val metadata = StorageMetadata.Builder()
                .setContentType(contentType)
                .build()

            _uploadLabel.value = "फोटो क्लाउड पर अपलोड हो रही है..."
            val uploadTask = storageRef.putFile(Uri.fromFile(uploadFile), metadata)
            uploadTask.addOnProgressListener { snap ->
                val total = snap.totalByteCount
                if (total > 0L) {
                    _uploadProgress.value = (snap.bytesTransferred.toFloat() / total.toFloat()).coerceIn(0.05f, 0.98f)
                }
            }
            uploadTask.await()
            val url = storageRef.downloadUrl.await().toString()
            Result.success(url)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(mapStorageError(e), e))
        } finally {
            rawTemp.delete()
            processedTemp?.delete()
            _uploadProgress.value = null
            _uploadLabel.value = null
        }
    }

    suspend fun uploadPdf(
        uri: Uri,
        bookId: String
    ): Result<UploadedPdfInfo> = withContext(Dispatchers.IO) {
        val tempPdf = File(context.cacheDir, "stambh_pdf_up_${System.currentTimeMillis()}.pdf")
        try {
            _uploadLabel.value = "PDF जाँच और तैयारी..."
            _uploadProgress.value = 0.02f

            val bytesCopied = copyUriToTempWithLimit(uri, tempPdf, MAX_PDF_BYTES)
                ?: return@withContext Result.failure(IllegalStateException("PDF फ़ाइल पढ़ने में असमर्थ / Cannot read PDF"))

            if (!hasPdfMagicHeader(tempPdf)) {
                return@withContext Result.failure(
                    IllegalStateException("चुनी गई फ़ाइल वैध PDF नहीं है / Selected file is not a valid PDF")
                )
            }

            val safeBookId = sanitizeSegment(bookId).ifBlank { "doc" }
            val objectPath = "stambh_goh/pdfs/${safeBookId}_${System.currentTimeMillis()}.pdf"
            val storageRef = storageProvider().reference.child(objectPath)
            val metadata = StorageMetadata.Builder()
                .setContentType("application/pdf")
                .build()

            _uploadLabel.value = "PDF क्लाउड पर अपलोड हो रही है (${formatFileSize(bytesCopied)})..."
            val uploadTask = storageRef.putFile(Uri.fromFile(tempPdf), metadata)
            uploadTask.addOnProgressListener { snap ->
                val total = snap.totalByteCount
                if (total > 0L) {
                    _uploadProgress.value = (snap.bytesTransferred.toFloat() / total.toFloat()).coerceIn(0.05f, 0.98f)
                }
            }
            uploadTask.await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            val sizeLabel = formatFileSize(bytesCopied)
            val sizeMb = String.format(Locale.US, "%.2f", bytesCopied / (1024.0 * 1024.0)).toDoubleOrNull() ?: 1.0
            Result.success(UploadedPdfInfo(downloadUrl = downloadUrl, sizeLabel = sizeLabel, sizeMb = sizeMb))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(mapStorageError(e), e))
        } finally {
            tempPdf.delete()
            _uploadProgress.value = null
            _uploadLabel.value = null
        }
    }

    private fun copyUriToTempWithLimit(uri: Uri, dest: File, maxBytes: Long): Long? {
        val stream = context.contentResolver.openInputStream(uri) ?: return null
        var total = 0L
        stream.use { input ->
            FileOutputStream(dest).use { out ->
                val buffer = ByteArray(32 * 1024)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    total += read
                    if (total > maxBytes) {
                        throw IllegalStateException("फ़ाइल सीमा (${formatFileSize(maxBytes)}) से बड़ी है / File exceeds size limit")
                    }
                    out.write(buffer, 0, read)
                }
            }
        }
        return total
    }

    private fun hasPdfMagicHeader(file: File): Boolean {
        if (!file.exists() || file.length() < 100L) return false
        return try {
            val header = ByteArray(1024)
            val read = FileInputStream(file).use { it.read(header) }
            read > 0 && String(header, 0, read, Charsets.US_ASCII).contains("%PDF-")
        } catch (_: Exception) {
            false
        }
    }

    private fun decodeSampledBitmap(file: File, reqWidth: Int, reqHeight: Int): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, options)
        var inSampleSize = 1
        if (options.outHeight > reqHeight || options.outWidth > reqWidth) {
            val halfH = options.outHeight / 2
            val halfW = options.outWidth / 2
            while ((halfH / inSampleSize) >= reqHeight && (halfW / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        val decodeOpts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        return BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
    }

    private fun scaleBitmapIfNeeded(bmp: Bitmap, maxDim: Int): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val longest = max(w, h)
        if (longest <= maxDim) return bmp
        val ratio = maxDim.toFloat() / longest.toFloat()
        val nw = (w * ratio).toInt().coerceAtLeast(1)
        val nh = (h * ratio).toInt().coerceAtLeast(1)
        return bmp.scale(nw, nh)
    }

    private fun sanitizeSegment(raw: String): String =
        raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(48)

    private fun mapStorageError(e: Exception): String {
        if (e is StorageException) {
            return when (e.errorCode) {
                StorageException.ERROR_BUCKET_NOT_FOUND,
                StorageException.ERROR_PROJECT_NOT_FOUND ->
                    "Firebase Storage अभी Firebase Console में चालू नहीं है। Console → Build → Storage → Get Started दबाएँ और storage.rules प्रकाशित करें।"
                StorageException.ERROR_NOT_AUTHENTICATED,
                StorageException.ERROR_NOT_AUTHORIZED ->
                    "Firebase Storage अनुमति अस्वीकृत। कृपया अधिकृत एडमिन Google खाते से साइन इन करें और storage.rules प्रकाशित करें।"
                StorageException.ERROR_QUOTA_EXCEEDED ->
                    "Firebase Storage की सीमा समाप्त हो गई है।"
                StorageException.ERROR_RETRY_LIMIT_EXCEEDED ->
                    "नेटवर्क धीमा होने के कारण अपलोड पूरा नहीं हो सका। कृपया पुनः प्रयास करें।"
                else -> e.localizedMessage ?: "Firebase Storage अपलोड विफल"
            }
        }
        val msg = e.localizedMessage ?: ""
        if (msg.contains("404", ignoreCase = true) || msg.contains("bucket", ignoreCase = true)) {
            return "Firebase Storage बकेट सक्रिय नहीं मिली। Firebase Console → Build → Storage → Get Started से बकेट चालू करें।"
        }
        return msg.ifBlank { "क्लाउड अपलोड विफल / Cloud upload failed" }
    }
}
