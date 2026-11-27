package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppLanguage
import com.example.model.InstituteConfig
import com.example.model.ThemeMode
import com.example.ui.theme.StambhGold
import java.net.URLEncoder

@Composable
fun InstituteLogoImage(
    logoUrl: String,
    size: Dp,
    borderWidth: Dp = 1.5.dp,
    modifier: Modifier = Modifier
) {
    val mod = modifier
        .size(size)
        .clip(CircleShape)
        .border(borderWidth, StambhGold, CircleShape)
    if (logoUrl.isNotBlank()) {
        AsyncImage(
            model = logoUrl,
            contentDescription = "Institute Logo",
            placeholder = painterResource(id = R.drawable.logo),
            error = painterResource(id = R.drawable.logo),
            contentScale = ContentScale.Crop,
            modifier = mod
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "STAMBH CLASSES Logo",
            contentScale = ContentScale.Crop,
            modifier = mod
        )
    }
}

@Composable
fun StambhTopBar(
    config: InstituteConfig,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    showBack: Boolean = false,
    titleOverride: String? = null,
    onOpenDrawer: (() -> Unit)? = null,
    onBack: () -> Unit = {}
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            } else {
                if (onOpenDrawer != null && config.drawerEnabled) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("open_drawer_button")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
                InstituteLogoImage(
                    logoUrl = config.headerLogoUrl,
                    size = 40.dp
                )
                Spacer(Modifier.width(10.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleOverride ?: config.instituteName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (titleOverride == null) {
                    Text(
                        text = "${config.establishedYear} • New Area, Goh",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (config.showThemeToggleToStudent) {
                IconButton(
                    onClick = onCycleTheme,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (themeMode == ThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme"
                    )
                }
            }

            if (config.languageToggleEnabled) {
                FilledTonalButton(
                    onClick = onToggleLanguage,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("language_toggle_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (language == AppLanguage.HINDI) "हिं / EN" else "EN / हिं",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun StambhSplashScreen(
    language: AppLanguage,
    config: InstituteConfig = InstituteConfig()
) {
    var animStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animStarted = true }

    val targetScale = when (config.splashAnimation) {
        "SCALE", "PULSE" -> if (animStarted) 1f else 0.72f
        else -> 1f
    }
    val targetAlpha = when (config.splashAnimation) {
        "FADE" -> if (animStarted) 1f else 0.15f
        else -> 1f
    }
    val scale by animateFloatAsState(targetValue = targetScale, animationSpec = tween(500), label = "splashScale")
    val alpha by animateFloatAsState(targetValue = targetAlpha, animationSpec = tween(550), label = "splashAlpha")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primaryContainer
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(24.dp)
                .scale(scale)
                .alpha(alpha)
        ) {
            InstituteLogoImage(
                logoUrl = config.splashLogoUrl,
                size = 150.dp,
                borderWidth = 3.dp
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = config.instituteName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = "${config.establishedYear} • New Area, Goh",
                style = MaterialTheme.typography.labelLarge,
                color = StambhGold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (language == AppLanguage.HINDI) config.splashMessageHi else config.splashMessageEn,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

object IntentActions {
    fun dialPhone(context: Context, phone: String) {
        val cleaned = phone.trim().replace(" ", "")
        if (cleaned.isBlank()) return
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, "tel:$cleaned".toUri()))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendEmail(context: Context, email: String, subject: String = "STAMBH CLASSES Inquiry") {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) return
        try {
            val intent = Intent(Intent.ACTION_SENDTO, "mailto:$cleanEmail".toUri()).apply {
                putExtra(Intent.EXTRA_SUBJECT, subject)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No email app found", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsApp(context: Context, phone: String, message: String) {
        val digits = phone.replace(Regex("[^0-9]"), "")
        if (digits.length < 10) {
            Toast.makeText(context, "अमान्य WhatsApp नंबर / Invalid WhatsApp number", Toast.LENGTH_SHORT).show()
            return
        }
        val e164 = when {
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.substring(1)}"
            else -> digits
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        val url = "https://wa.me/$e164?text=$encoded"
        openUrl(context, url)
    }

    fun openMaps(context: Context, lat: Double, lng: Double, label: String, fallbackUrl: String) {
        val geoUri = "geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})".toUri()
        val intent = Intent(Intent.ACTION_VIEW, geoUri)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            if (fallbackUrl.isNotBlank()) openUrl(context, fallbackUrl)
        }
    }

    fun openUrl(context: Context, url: String) {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return
        val normalized = if (trimmed.startsWith("http://", ignoreCase = true)) {
            "https://" + trimmed.substring(7)
        } else {
            trimmed
        }
        if (!normalized.startsWith("https://", ignoreCase = true)) {
            Toast.makeText(context, "अमान्य या असुरक्षित लिंक / Invalid or unsafe URL", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, normalized.toUri()))
        } catch (_: Exception) {
            Toast.makeText(context, "No browser app found", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareApp(context: Context, language: AppLanguage) {
        val msg = if (language == AppLanguage.HINDI) {
            "STAMBH CLASSES (Estd-2017), New Area, Goh (कक्षा 7 से 12, BSEB & CBSE) का आधिकारिक स्टडी ऐप डाउनलोड करें। संपर्क: +91 92102 11249"
        } else {
            "Join STAMBH CLASSES (Estd-2017), New Area, Goh for Classes 7–12 (BSEB & CBSE). Notes, Quizzes & NCERT Books! Contact: +91 92102 11249"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, msg)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Share STAMBH CLASSES"))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to share", Toast.LENGTH_SHORT).show()
        }
    }

    fun rateApp(context: Context) {
        val pkg = context.packageName
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=$pkg".toUri()))
        } catch (_: Exception) {
            openUrl(context, "https://play.google.com/store/apps/details?id=$pkg")
        }
    }
}
