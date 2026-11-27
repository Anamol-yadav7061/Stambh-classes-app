package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import androidx.core.graphics.scale
import androidx.core.graphics.toColorInt
import com.example.R
import com.example.model.AttendanceRecord
import com.example.model.FeeRecord
import com.example.model.InstituteConfig
import com.example.model.QuizAttempt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportCardGenerator {

    suspend fun generateReportCardPdf(
        context: Context,
        destFile: File,
        config: InstituteConfig,
        studentName: String,
        studentClass: Long,
        board: String,
        batch: String,
        attendance: List<AttendanceRecord>,
        quizAttempts: List<QuizAttempt>,
        feeRecords: List<FeeRecord>
    ): Result<File> = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        return@withContext try {
            destFile.parentFile?.mkdirs()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val primaryInt = try {
                config.primaryColorHex.ifBlank { "#0E4DA4" }.toColorInt()
            } catch (_: Exception) {
                Color.rgb(14, 77, 164)
            }
            val accentInt = try {
                config.accentColorHex.ifBlank { "#E65100" }.toColorInt()
            } catch (_: Exception) {
                Color.rgb(230, 81, 0)
            }

            val bgPaint = Paint().apply { color = Color.WHITE }
            canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

            // Header Banner
            val headerPaint = Paint().apply { color = primaryInt }
            canvas.drawRect(0f, 0f, 595f, 112f, headerPaint)

            // Institute Logo
            val logoBmp = BitmapFactory.decodeResource(context.resources, R.drawable.logo)
            if (logoBmp != null) {
                val scaled = logoBmp.scale(68, 68)
                canvas.drawBitmap(scaled, null, Rect(24, 22, 92, 90), null)
                scaled.recycle()
                logoBmp.recycle()
            }

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 22f
                isFakeBoldText = true
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(240, 244, 255)
                textSize = 11f
            }
            canvas.drawText(config.instituteName.take(36), 108f, 44f, titlePaint)
            canvas.drawText("${config.establishedYear} • ${config.address.take(55)}", 108f, 64f, subPaint)
            canvas.drawText("STUDENT ACADEMIC PROGRESS REPORT CARD", 108f, 86f, subPaint.apply { isFakeBoldText = true })

            // Accent Strip
            canvas.drawRect(0f, 112f, 595f, 118f, Paint().apply { color = accentInt })

            // Student Info Card
            val boxPaint = Paint().apply {
                color = Color.rgb(245, 248, 252)
                style = Paint.Style.FILL
            }
            val borderPaint = Paint().apply {
                color = Color.rgb(208, 213, 221)
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
            }
            canvas.drawRect(28f, 136f, 567f, 224f, boxPaint)
            canvas.drawRect(28f, 136f, 567f, 224f, borderPaint)

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(16, 24, 40)
                textSize = 12.5f
                isFakeBoldText = true
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(52, 64, 84)
                textSize = 12f
            }
            val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            canvas.drawText("Student Name: ${studentName.ifBlank { "Student" }.take(32)}", 42f, 160f, labelPaint)
            canvas.drawText("Class: $studentClass (${board.take(16)})", 42f, 182f, bodyPaint)
            canvas.drawText("Batch: ${batch.ifBlank { "Regular" }.take(28)}", 42f, 204f, bodyPaint)
            canvas.drawText("Date: $today", 400f, 160f, bodyPaint)
            canvas.drawText("Contact: ${config.primaryPhone.take(20)}", 400f, 182f, bodyPaint)

            var y = 254f
            // Quiz Performance Summary
            canvas.drawText("1. Quiz & Practice Performance", 28f, y, labelPaint.apply { textSize = 14f; color = primaryInt })
            y += 22f
            val avgScore = if (quizAttempts.isEmpty()) 0 else quizAttempts.map { it.score }.average().toInt()
            canvas.drawText(
                "Total Quizzes Attempted: ${quizAttempts.size}   |   Average Score: $avgScore%",
                28f, y, bodyPaint
            )
            y += 18f
            quizAttempts.take(6).forEach { att ->
                canvas.drawText("• ${att.quizTitle.take(40)} (${att.subject}): ${att.score}% [${att.correctCount}/${att.totalQuestions}]", 36f, y, bodyPaint)
                y += 17f
            }

            y += 16f
            // Attendance & Offline Test Marks
            canvas.drawText("2. Attendance & Offline Test Marks", 28f, y, labelPaint)
            y += 22f
            val presentCount = attendance.count { it.present }
            canvas.drawText("Total Sessions: ${attendance.size}   |   Present: $presentCount", 28f, y, bodyPaint)
            y += 18f
            if (attendance.isEmpty()) {
                canvas.drawText("• No offline test records recorded yet.", 36f, y, bodyPaint)
                y += 18f
            } else {
                attendance.take(10).forEach { rec ->
                    val status = if (rec.present) "Present" else "Absent"
                    val testPart = if (rec.testTitle.isNotBlank()) " • ${rec.testTitle}: ${rec.marksObtained}/${rec.maxMarks}" else ""
                    canvas.drawText("• ${rec.dateLabel} — $status$testPart", 36f, y, bodyPaint)
                    y += 17f
                }
            }

            y += 16f
            if (y < 720f && feeRecords.isNotEmpty()) {
                canvas.drawText("3. Fee Summary", 28f, y, labelPaint)
                y += 20f
                feeRecords.take(4).forEach { fr ->
                    canvas.drawText(
                        "• Receipt ${fr.receiptNumber}: Paid ₹${fr.paidAmount} / ₹${fr.totalFee} (Due: ₹${fr.dueAmount})",
                        36f, y, bodyPaint
                    )
                    y += 17f
                }
            }

            // Footer
            canvas.drawLine(28f, 770f, 567f, 770f, borderPaint)
            canvas.drawText(config.trustLineEn.take(90), 28f, 792f, subPaint.apply { color = Color.DKGRAY; textSize = 10f; isFakeBoldText = false })
            canvas.drawText("Authorized Signatory: ${config.primaryName.take(24)}", 340f, 816f, labelPaint.apply { color = Color.BLACK; textSize = 11f })

            document.finishPage(page)
            FileOutputStream(destFile).use { out ->
                document.writeTo(out)
            }
            Result.success(destFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try {
                document.close()
            } catch (_: Exception) {
            }
        }
    }
}
