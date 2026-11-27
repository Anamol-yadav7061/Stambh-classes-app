package com.example

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.AdminAuthResult
import com.example.data.ConfigSerialization
import com.example.data.DefaultSeedData
import com.example.data.FirebaseStorageManager
import com.example.data.LocalPreferencesManager
import com.example.data.PdfDownloadManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Stambh Classes", appName)
    }

    @Test
    fun `pdf download manager normalizes drive urls, upgrades http, and verifies pdf magic header`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = PdfDownloadManager(context)

        assertEquals(
            "https://drive.google.com/uc?export=download&id=ABC_123-xyz",
            manager.normalizeDownloadUrl("https://drive.google.com/file/d/ABC_123-xyz/view?usp=sharing")
        )
        assertEquals(
            "https://drive.google.com/uc?export=download&id=XYZ_987",
            manager.normalizeDownloadUrl("http://drive.google.com/open?id=XYZ_987")
        )
        assertEquals(
            "https://example.com/notes.pdf",
            manager.normalizeDownloadUrl("http://example.com/notes.pdf")
        )

        val validPdf = File(context.cacheDir, "valid_test.pdf").apply {
            writeBytes(("%PDF-1.4\n" + "0".repeat(150)).toByteArray(Charsets.US_ASCII))
        }
        val fakeHtmlPdf = File(context.cacheDir, "fake_html.pdf").apply {
            writeBytes(("<!DOCTYPE html><html><body>Login</body></html>" + " ".repeat(150)).toByteArray())
        }
        assertTrue(manager.isValidPdfFile(validPdf))
        assertFalse(manager.isValidPdfFile(fakeHtmlPdf))
    }

    @Test
    fun `config serialization round trip survives malformed array entries`() {
        val original = DefaultSeedData.defaultConfig.copy(
            instituteName = "STAMBH TEST",
            primaryColorHex = "#15803D"
        )
        val json = ConfigSerialization.toJson(original)
        val restored = ConfigSerialization.fromJson(json)
        assertEquals("STAMBH TEST", restored.instituteName)
        assertEquals("#15803D", restored.primaryColorHex)
        assertEquals(original.navTabs.size, restored.navTabs.size)

        val corruptedArrayJson = """{"instituteName":"STAMBH SAFE","navTabs":["bad_string",{"id":"home","titleHi":"होम","titleEn":"Home","iconName":"HOME","enabled":true,"orderIndex":0}]}"""
        val resilient = ConfigSerialization.fromJson(corruptedArrayJson)
        assertEquals("STAMBH SAFE", resilient.instituteName)
        assertEquals(1, resilient.navTabs.size)
        assertEquals("home", resilient.navTabs.first().id)
    }

    @Test
    fun `admin auth verifies defaults, fails closed on unset pin, and persists lockout`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LocalPreferencesManager(context)

        // Pin must fail closed when not configured yet
        assertFalse(prefs.verifyAdminPin(""))
        assertFalse(prefs.verifyAdminPin("1234"))

        // Configure and verify PIN
        assertTrue(prefs.setAdminPin("4826").isSuccess)
        assertTrue(prefs.verifyAdminPin("4826"))
        assertFalse(prefs.verifyAdminPin("0000"))

        // Default credentials succeed and enforce change
        val authRes = prefs.verifyAdminLogin("admin", "password", maxAttempts = 3, lockoutMinutes = 3L)
        assertTrue(authRes is AdminAuthResult.Success && authRes.mustChangeCredentials)

        // Update credentials cleanly
        assertTrue(prefs.updateAdminCredentials("dinkar_admin", "StambhStrong#2026").isSuccess)
        val updatedRes = prefs.verifyAdminLogin("dinkar_admin", "StambhStrong#2026", maxAttempts = 3, lockoutMinutes = 3L)
        assertTrue(updatedRes is AdminAuthResult.Success && !updatedRes.mustChangeCredentials)

        // Wrong attempts trigger lockout and lockout countdown remains > 0
        val err1 = prefs.verifyAdminLogin("dinkar_admin", "wrong1", maxAttempts = 2, lockoutMinutes = 3L)
        assertTrue(err1 is AdminAuthResult.Invalid)
        val err2 = prefs.verifyAdminLogin("dinkar_admin", "wrong2", maxAttempts = 2, lockoutMinutes = 3L)
        assertTrue(err2 is AdminAuthResult.LockedOut)
        assertTrue(prefs.getLockoutRemainingSeconds() > 0L)
    }

    @Test
    fun `firebase storage manager rejects invalid pdf and image files locally before upload`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = FirebaseStorageManager(context) {
            throw AssertionError("FirebaseStorage should not be invoked for invalid local files")
        }

        assertTrue(FirebaseStorageManager.isCloudUrl("https://firebasestorage.googleapis.com/v0/b/test/o/a.pdf"))
        assertFalse(FirebaseStorageManager.isCloudUrl("local://book_1.pdf"))
        assertEquals("512 KB", FirebaseStorageManager.formatFileSize(512L * 1024L))
        assertEquals("2.0 MB", FirebaseStorageManager.formatFileSize(2L * 1024L * 1024L))

        val badPdf = File(context.cacheDir, "not_a_pdf.pdf").apply {
            writeText("<html><body>Unauthorized</body></html>" + " ".repeat(120))
        }
        val pdfRes = manager.uploadPdf(Uri.fromFile(badPdf), "book_invalid")
        assertTrue(pdfRes.isFailure)

        val badImg = File(context.cacheDir, "not_an_image.png").apply {
            writeText("plain text not an image")
        }
        val imgRes = manager.uploadImage(Uri.fromFile(badImg), "branding", "logo")
        assertTrue(imgRes.isFailure)
    }
}
