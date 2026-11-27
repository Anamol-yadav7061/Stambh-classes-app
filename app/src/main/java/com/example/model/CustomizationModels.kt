package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppFontChoice(val labelHi: String, val labelEn: String) {
    NOTO_DEVANAGARI("Noto Sans Devanagari (मानक)", "Noto Sans Devanagari"),
    MUKTA("Mukta (आधुनिक हिंदी)", "Mukta"),
    HIND("Hind (स्पष्ट पठनीय)", "Hind"),
    PLUS_JAKARTA("Plus Jakarta Sans", "Plus Jakarta Sans")
}

enum class FontScaleMode(val scale: Float, val labelHi: String, val labelEn: String) {
    SMALL(0.90f, "छोटा", "Small"),
    NORMAL(1.00f, "सामान्य", "Normal"),
    LARGE(1.14f, "बड़ा", "Large")
}

enum class ButtonStyleMode(val labelHi: String, val labelEn: String) {
    FILLED("भरा हुआ (Filled)", "Filled"),
    TONAL("हल्का (Tonal)", "Tonal"),
    OUTLINED("बॉर्डर (Outlined)", "Outlined"),
    PILL("गोल पिल (Pill)", "Pill")
}

enum class SplashAnimationMode(val labelHi: String, val labelEn: String) {
    NONE("सादा", "None"),
    SCALE("ज़ूम स्केल", "Zoom Scale"),
    FADE("स्मूद फ़ेड", "Smooth Fade"),
    PULSE("पल्स चमक", "Pulse Glow")
}

enum class StaffRole(val labelHi: String, val labelEn: String) {
    ADMIN("सुपर एडमिन (पूर्ण नियंत्रण)", "Admin (Full Control)"),
    TEACHER("शिक्षक (सामग्री, किताबें, क्विज़, शंका)", "Teacher (Content & Quiz)"),
    STAFF("स्टाफ़ (पूछताछ, फीस, उपस्थिति, सूचना)", "Staff (Office & Fees)")
}

@Keep
@IgnoreExtraProperties
data class NavTabConfig(
    val id: String = "home",
    val titleHi: String = "होम",
    val titleEn: String = "Home",
    val iconName: String = "HOME",
    val enabled: Boolean = true,
    val orderIndex: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class HomeBlockConfig(
    val id: String = "BANNER",
    val titleHi: String = "बैनर",
    val titleEn: String = "Banner",
    val enabled: Boolean = true,
    val orderIndex: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class BannerSlide(
    val id: String = "",
    val titleHi: String = "",
    val titleEn: String = "",
    val imageUrl: String = "",
    val actionType: String = "URL", // URL, ROUTE, PHONE, WHATSAPP
    val actionTarget: String = "",
    val startMillis: Long = 0L,
    val endMillis: Long = 0L,
    val enabled: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class BatchInfo(
    val id: String = "",
    val nameHi: String = "",
    val nameEn: String = "",
    val timing: String = "",
    val startDate: String = "",
    val feeText: String = ""
)

@Keep
@IgnoreExtraProperties
data class FeeRow(
    val id: String = "",
    val className: String = "",
    val courseName: String = "",
    val amount: String = "",
    val discountNote: String = ""
)

@Keep
@IgnoreExtraProperties
data class HolidayItem(
    val id: String = "",
    val dateLabel: String = "",
    val titleHi: String = "",
    val titleEn: String = "",
    val eventType: String = "HOLIDAY" // HOLIDAY, EVENT, EXAM
)

@Keep
@IgnoreExtraProperties
data class FaqItem(
    val id: String = "",
    val questionHi: String = "",
    val questionEn: String = "",
    val answerHi: String = "",
    val answerEn: String = "",
    val orderIndex: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class TestimonialItem(
    val id: String = "",
    val studentName: String = "",
    val batchYear: String = "",
    val quoteHi: String = "",
    val quoteEn: String = ""
)

@Keep
@IgnoreExtraProperties
data class CustomPage(
    val id: String = "",
    val titleHi: String = "",
    val titleEn: String = "",
    val bodyHi: String = "",
    val bodyEn: String = "",
    val imageUrl: String = "",
    val buttonLabelHi: String = "",
    val buttonUrl: String = "",
    val pdfUrl: String = "",
    val videoUrl: String = "",
    val showInMenu: Boolean = true,
    val showOnHome: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class CustomActionCard(
    val id: String = "",
    val titleHi: String = "",
    val titleEn: String = "",
    val subtitleHi: String = "",
    val subtitleEn: String = "",
    val actionType: String = "URL", // URL, PAGE, PHONE, WHATSAPP, MAPS, ROUTE
    val actionTarget: String = "",
    val iconName: String = "STAR"
)

@Keep
@IgnoreExtraProperties
data class ContactPerson(
    val id: String = "",
    val name: String = "",
    val role: String = "",
    val phone: String = "",
    val enableCall: Boolean = true,
    val enableWhatsapp: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class NcertOfficialLink(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val studentClass: Long = 10L,
    val subject: String = "Mathematics",
    val chapterTitleHi: String = "",
    val chapterTitleEn: String = "",
    val officialUrl: String = "https://ncert.nic.in/textbook.php",
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeeRecord(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val studentUserId: String = "",
    val studentName: String = "",
    val studentClass: Long = 10L,
    val totalFee: Long = 0L,
    val paidAmount: Long = 0L,
    val dueAmount: Long = 0L,
    val receiptNumber: String = "",
    val lastPaidDate: String = "",
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TargetedNotification(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val titleHi: String = "",
    val titleEn: String = "",
    val bodyHi: String = "",
    val bodyEn: String = "",
    val targetScope: String = "ALL", // ALL, CLASS, BATCH, STUDENTS
    val targetValue: String = "",
    val targetStudentUids: List<String> = emptyList(),
    val templateName: String = "",
    val scheduledAtMillis: Long = 0L,
    val sent: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaffAccount(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val username: String = "",
    val role: String = "TEACHER", // ADMIN, TEACHER, STAFF
    val allowedTabsCsv: String = "A,B,C,D,E,F,G,H,I,J",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ActivityLogEntry(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val actorEmail: String = "",
    val actorRole: String = "ADMIN",
    val section: String = "",
    val actionSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConfigVersionSnapshot(
    @DocumentId val id: String = "",
    val instituteId: String = "stambh_goh",
    val summary: String = "",
    val savedByEmail: String = "",
    val configJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
