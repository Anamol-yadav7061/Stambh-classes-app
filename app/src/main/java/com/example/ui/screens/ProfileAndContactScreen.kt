package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.InputValidator
import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.model.InstituteConfig
import com.example.model.StudentProfile
import com.example.model.ThemeMode
import com.example.ui.components.IntentActions

@Composable
fun ProfileAndContactScreen(
    config: InstituteConfig,
    studentProfile: StudentProfile?,
    userEmail: String,
    userDisplayName: String,
    isGuest: Boolean = false,
    language: AppLanguage,
    themeMode: ThemeMode,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSaveProfile: (name: String, studentClass: Long, phone: String, board: String, hideLeaderboard: Boolean, dobLabel: String) -> Unit,
    onNavigateToSubScreen: (String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val s = stringsFor(language, config.customLabels)
    val isHindi = language == AppLanguage.HINDI

    var nameInput by remember(studentProfile, userDisplayName) {
        mutableStateOf(studentProfile?.name?.ifBlank { userDisplayName } ?: userDisplayName)
    }
    var phoneInput by remember(studentProfile) { mutableStateOf(studentProfile?.phone ?: "") }
    var dobInput by remember(studentProfile) { mutableStateOf(studentProfile?.dobLabel ?: "") }
    var classInput by remember(studentProfile) { mutableLongStateOf(studentProfile?.studentClass ?: 10L) }
    var boardInput by remember(studentProfile) { mutableStateOf(studentProfile?.board ?: "BSEB") }

    var phoneError by remember { mutableStateOf<String?>(null) }
    var dobError by remember { mutableStateOf<String?>(null) }
    var buildTapCount by remember { mutableIntStateOf(0) }
    var showAboutDeviceDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Student Profile Card
        item {
            Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.studentProfile, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (isGuest) (if (isHindi) "गेस्ट मोड" else "Guest Mode") else userEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (studentProfile != null) {
                            AssistChip(onClick = {}, label = { Text(studentProfile.assignedBatch) })
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text(s.fullName) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("profile_name_input"))
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = {
                                phoneInput = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15)
                                phoneError = null
                            },
                            label = { Text(s.phoneNumber) },
                            isError = phoneError != null,
                            supportingText = phoneError?.let { err -> { Text(err) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1.4f).testTag("profile_phone_input")
                        )
                        OutlinedTextField(
                            value = dobInput,
                            onValueChange = {
                                dobInput = it.filter { ch -> ch.isDigit() || ch == '/' }.take(5)
                                dobError = null
                            },
                            label = { Text(if (isHindi) "जन्मतिथि (dd/MM)" else "DOB (dd/MM)") },
                            isError = dobError != null,
                            supportingText = dobError?.let { err -> { Text(err) } },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(s.selectClass, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        (7L..12L).forEach { cls ->
                            FilterChip(selected = classInput == cls, onClick = { classInput = cls }, label = { Text("$cls") })
                        }
                    }
                    Text(s.selectBoard, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        listOf("BSEB", "CBSE").forEach { b ->
                            FilterChip(selected = boardInput == b, onClick = { boardInput = b }, label = { Text(b) })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (!isGuest) {
                                val normalizedPhone = if (phoneInput.isBlank()) "" else InputValidator.normalizeIndianPhone(phoneInput)
                                if (normalizedPhone == null) {
                                    phoneError = if (isHindi) "सही 10-अंकीय नंबर डालें" else "Enter valid 10-digit number"
                                    return@Button
                                }
                                if (!InputValidator.isValidOptionalDob(dobInput)) {
                                    dobError = if (isHindi) "प्रारूप: dd/MM (जैसे 15/08)" else "Format: dd/MM (e.g. 15/08)"
                                    return@Button
                                }
                                onSaveProfile(nameInput.trim(), classInput, normalizedPhone, boardInput, studentProfile?.hideFromLeaderboard ?: false, dobInput.trim())
                            } else {
                                onSaveProfile(nameInput, classInput, phoneInput, boardInput, false, dobInput)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_button")
                    ) { Text(if (isGuest) (if (isHindi) "Google से लॉगिन कर सेव करें" else "Sign in to Save") else s.saveProfile) }
                }
            }
        }

        // 2. Contact, Opening Hours, Social Links & Location Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text(s.contactLocation, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("${config.instituteName} (${config.establishedYear})", fontWeight = FontWeight.Bold)
                    Text(config.address, style = MaterialTheme.typography.bodyMedium)
                    Text(if (isHindi) config.openingHoursHi else config.openingHoursEn, style = MaterialTheme.typography.labelSmall)
                    Text("GPS Pin: ${config.latitude}, ${config.longitude}", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(8.dp))
                    Text("• ${config.primaryName}: ${config.primaryPhone}", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${config.secondaryName}: ${config.secondaryPhone}", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${if (isHindi) "हेल्पलाइन" else "Helpline"}: ${config.tertiaryPhone}", style = MaterialTheme.typography.bodyMedium)
                    if (config.instituteEmail.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable { IntentActions.sendEmail(context, config.instituteEmail) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text("• Email: ${config.instituteEmail}", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    config.contacts.forEach { cp ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Text("• ${cp.name} (${cp.role}): ${cp.phone}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            if (cp.enableCall) IconButton(onClick = { IntentActions.dialPhone(context, cp.phone) }, modifier = Modifier.size(48.dp)) { Icon(Icons.Default.Call, contentDescription = "Call ${cp.name}", modifier = Modifier.size(18.dp)) }
                            if (cp.enableWhatsapp) IconButton(onClick = { IntentActions.openWhatsApp(context, cp.phone, "नमस्ते ${config.instituteName}") }, modifier = Modifier.size(48.dp)) { Icon(Icons.Default.Chat, contentDescription = "WhatsApp ${cp.name}", modifier = Modifier.size(18.dp)) }
                        }
                    }

                    val socialLinks = listOf(
                        "YouTube" to config.youtubeUrl,
                        "Instagram" to config.instagramUrl,
                        "Facebook" to config.facebookUrl,
                        "Telegram" to config.telegramUrl,
                        "WhatsApp Ch" to config.whatsappChannelUrl,
                        "Website" to config.websiteUrl
                    ).filter { it.second.isNotBlank() }
                    if (socialLinks.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(socialLinks) { (lbl, url) ->
                                AssistChip(onClick = { IntentActions.openUrl(context, url) }, label = { Text(lbl) })
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    if (config.showDirectionsBtn) {
                        Button(
                            onClick = { IntentActions.openMaps(context, config.latitude, config.longitude, config.instituteName, config.mapsUrl) },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("view_directions_button")
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(s.viewDirections)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { IntentActions.dialPhone(context, config.primaryPhone) }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.callNow)
                        }
                        OutlinedButton(
                            onClick = { IntentActions.openWhatsApp(context, config.primaryPhone, if (isHindi) "नमस्ते ${config.instituteName}, मुझे जानकारी चाहिए।" else "Hello ${config.instituteName}, I need coaching info.") },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("WhatsApp")
                        }
                    }
                }
            }
        }

        // 3. Settings, Theme, Fees, Share, Rate, Privacy/Terms & About Device (7-Tap Admin Trigger!)
        item {
            Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(s.settingsAboutDevice, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    if (config.showThemeToggleToStudent) {
                        Text(s.themeModeLabel, style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(selected = themeMode == mode, onClick = { onSetThemeMode(mode) }, label = { Text(mode.name) })
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    }

                    ListItem(headlineContent = { Text(s.aboutFaculty) }, leadingContent = { Icon(Icons.Default.School, contentDescription = null) }, modifier = Modifier.clickable { onNavigateToSubScreen("about") })
                    ListItem(headlineContent = { Text(s.inquiryForm) }, leadingContent = { Icon(Icons.Default.EditNote, contentDescription = null) }, modifier = Modifier.clickable { onNavigateToSubScreen("inquiry") })
                    if (config.feesEnabled) {
                        ListItem(headlineContent = { Text(if (isHindi) "मेरी फीस एवं रसीद" else "My Fees & Receipts") }, leadingContent = { Icon(Icons.Default.ReceiptLong, contentDescription = null) }, modifier = Modifier.clickable { onNavigateToSubScreen("fees") })
                    }
                    if (config.shareAppEnabled) {
                        ListItem(headlineContent = { Text(s.shareApp) }, leadingContent = { Icon(Icons.Default.Share, contentDescription = null) }, modifier = Modifier.clickable { IntentActions.shareApp(context, language) })
                    }
                    if (config.rateAppEnabled) {
                        ListItem(headlineContent = { Text(s.rateApp) }, leadingContent = { Icon(Icons.Default.StarRate, contentDescription = null) }, modifier = Modifier.clickable { IntentActions.rateApp(context) })
                    }
                    ListItem(headlineContent = { Text(s.privacyPolicy) }, leadingContent = { Icon(Icons.Default.PrivacyTip, contentDescription = null) }, modifier = Modifier.clickable { onNavigateToSubScreen("privacy") })
                    ListItem(headlineContent = { Text(if (isHindi) "नियम और शर्तें" else "Terms & Conditions") }, leadingContent = { Icon(Icons.Default.Gavel, contentDescription = null) }, modifier = Modifier.clickable { onNavigateToSubScreen("terms") })
                    ListItem(headlineContent = { Text(if (isHindi) "ऐप के बारे में" else "About App") }, leadingContent = { Icon(Icons.Default.Verified, contentDescription = null) }, modifier = Modifier.clickable { onNavigateToSubScreen("aboutApp") })

                    ListItem(
                        headlineContent = { Text(s.aboutDevice) },
                        supportingContent = { Text("${config.instituteName} v1.0.0") },
                        leadingContent = { Icon(Icons.Default.Info, contentDescription = null) },
                        modifier = Modifier
                            .clickable { buildTapCount = 0; showAboutDeviceDialog = true }
                            .testTag("about_device_item")
                    )

                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isGuest) (if (isHindi) "Google से लॉगिन करें" else "Exit Guest / Sign In") else s.signOut)
                    }
                }
            }
        }
    }

    if (showAboutDeviceDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDeviceDialog = false },
            title = { Text(s.aboutDevice) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ListItem(headlineContent = { Text(if (isHindi) "ऐप का नाम" else "App Name") }, supportingContent = { Text(config.instituteName) })
                    ListItem(headlineContent = { Text(s.appVersion) }, supportingContent = { Text("1.0.0") })
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                buildTapCount++
                                when {
                                    buildTapCount in 3..6 -> {
                                        val left = 7 - buildTapCount
                                        val msg = if (isHindi) "अब आप डेवलपर बनने से $left कदम दूर हैं।"
                                        else "You are now $left steps away from being a developer."
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                    buildTapCount >= 7 -> {
                                        buildTapCount = 0
                                        showAboutDeviceDialog = false
                                        onOpenAdminPanel()
                                    }
                                }
                            }
                            .testTag("build_number_item")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(s.buildNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("STAMBH.2026.1127.01", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAboutDeviceDialog = false }) { Text(if (isHindi) "ठीक है" else "OK") } }
        )
    }
}
