package com.example.ui.screens.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AdminSectionA(
    draft: InstituteConfig,
    vm: MainViewModel
) {
    val clipboard = LocalClipboardManager.current
    var pickTarget by remember { mutableStateOf("") }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val target = pickTarget
            vm.uploadAdminImage(uri, folder = "branding", fileKey = target.ifBlank { "logo" }) { cloudUrl ->
                vm.updateDraftConfig { c ->
                    when (target) {
                        "splash" -> c.copy(splashLogoUrl = cloudUrl)
                        "header" -> c.copy(headerLogoUrl = cloudUrl)
                        "login" -> c.copy(loginLogoUrl = cloudUrl)
                        "report" -> c.copy(reportCardLogoUrl = cloudUrl)
                        "watermark" -> c.copy(watermarkLogoUrl = cloudUrl)
                        "homeBg" -> c.copy(homeBgImageUrl = cloudUrl, homeBgType = "IMAGE")
                        else -> c
                    }
                }
            }
        }
    }

    var exportedTheme by remember { mutableStateOf("") }
    var importThemeInput by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "A1. लोगो प्रबंधन (Logos & Branding)",
            subtitle = "गैलरी से फोटो चुनते ही वह सीधे Firebase Storage में अपलोड होकर सभी विद्यार्थियों तक पहुँचेगी; खाली रखने पर आपका मूल STAMBH लोगो दिखेगा।"
        ) {
            Text(
                "नोट: ऐप आइकन Android लांचर पर सुरक्षित STAMBH अनुकूली आइकन रहता है; अंदर के सभी लोगो यहाँ से लाइव बदलते हैं।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            listOf(
                Triple("splash", "स्प्लैश स्क्रीन लोगो (Splash Logo)", draft.splashLogoUrl),
                Triple("header", "टॉप हेडर लोगो (Header Logo)", draft.headerLogoUrl),
                Triple("login", "लॉगिन स्क्रीन लोगो (Login Logo)", draft.loginLogoUrl),
                Triple("report", "रिपोर्ट कार्ड लोगो (Report Card Logo)", draft.reportCardLogoUrl),
                Triple("watermark", "PDF वॉटरमार्क लोगो (Watermark Logo)", draft.watermarkLogoUrl)
            ).forEach { (key, label, value) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = value,
                        onValueChange = { nv ->
                            vm.updateDraftConfig { c ->
                                when (key) {
                                    "splash" -> c.copy(splashLogoUrl = nv)
                                    "header" -> c.copy(headerLogoUrl = nv)
                                    "login" -> c.copy(loginLogoUrl = nv)
                                    "report" -> c.copy(reportCardLogoUrl = nv)
                                    else -> c.copy(watermarkLogoUrl = nv)
                                }
                            }
                        },
                        label = { Text(label) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalIconButton(onClick = {
                        pickTarget = key
                        vm.markExternalPickerLaunched()
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick image")
                    }
                }
            }
        }

        AdminSectionCard(
            title = "A2. नाम, टैगलाइन और स्प्लैश स्क्रीन",
            subtitle = "संस्था का नाम, स्थापना वर्ष, स्प्लैश संदेश, समय (ms) व एनिमेशन बदलें।"
        ) {
            AdminField(draft.instituteName, { v -> vm.updateDraftConfig { it.copy(instituteName = v) } }, "संस्था / ऐप नाम (Institute Name)")
            AdminField(draft.establishedYear, { v -> vm.updateDraftConfig { it.copy(establishedYear = v) } }, "स्थापना वर्ष (Established Year)")
            AdminField(draft.taglineHi, { v -> vm.updateDraftConfig { it.copy(taglineHi = v) } }, "टैगलाइन (हिंदी)")
            AdminField(draft.taglineEn, { v -> vm.updateDraftConfig { it.copy(taglineEn = v) } }, "Tagline (English)")
            AdminField(draft.splashMessageHi, { v -> vm.updateDraftConfig { it.copy(splashMessageHi = v) } }, "स्प्लैश संदेश (हिंदी)")
            AdminField(draft.splashMessageEn, { v -> vm.updateDraftConfig { it.copy(splashMessageEn = v) } }, "Splash Message (English)")

            Text("स्प्लैश समय (Duration): ${draft.splashDurationMs} ms", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = draft.splashDurationMs.toFloat().coerceIn(400f, 3500f),
                onValueChange = { v -> vm.updateDraftConfig { it.copy(splashDurationMs = v.toLong()) } },
                valueRange = 400f..3500f
            )
            Text("स्प्लैश एनिमेशन (Animation)", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SplashAnimationMode.entries) { anim ->
                    FilterChip(
                        selected = draft.splashAnimation == anim.name,
                        onClick = { vm.updateDraftConfig { it.copy(splashAnimation = anim.name) } },
                        label = { Text(anim.labelHi) }
                    )
                }
            }
        }

        AdminSectionCard(
            title = "A3. रंग और 1-टैप थीम प्रीसेट",
            subtitle = "मुख्य, दूसरा, ज़ोर, बैकग्राउंड, कार्ड, टेक्स्ट, बटन, स्टेटस बार व नेविगेशन बार के रंग।"
        ) {
            Text("1-टैप तैयार थीम (Presets)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val presets = listOf(
                    Triple("नीला (STAMBH)", "#0E4DA4", "#006A6A" to "#E65100"),
                    Triple("हरा (Emerald)", "#15803D", "#0D9488" to "#EA580C"),
                    Triple("केसरिया (Saffron)", "#C2410C", "#0369A1" to "#D97706"),
                    Triple("गहरा रॉयल", "#1E293B", "#4F46E5" to "#F59E0B")
                )
                items(presets) { (name, pri, secAcc) ->
                    FilledTonalButton(onClick = {
                        vm.updateDraftConfig {
                            it.copy(
                                primaryColorHex = pri,
                                secondaryColorHex = secAcc.first,
                                accentColorHex = secAcc.second
                            )
                        }
                    }) { Text(name) }
                }
            }
            ColorPickerControl("मुख्य रंग (Primary Color)", draft.primaryColorHex) { v -> vm.updateDraftConfig { it.copy(primaryColorHex = v) } }
            ColorPickerControl("दूसरा रंग (Secondary Color)", draft.secondaryColorHex) { v -> vm.updateDraftConfig { it.copy(secondaryColorHex = v) } }
            ColorPickerControl("ज़ोर का रंग (Accent / Tertiary)", draft.accentColorHex) { v -> vm.updateDraftConfig { it.copy(accentColorHex = v) } }
            ColorPickerControl("बैकग्राउंड रंग (Background - Light)", draft.backgroundColorHex) { v -> vm.updateDraftConfig { it.copy(backgroundColorHex = v) } }
            ColorPickerControl("कार्ड रंग (Card Surface)", draft.cardColorHex) { v -> vm.updateDraftConfig { it.copy(cardColorHex = v) } }
            ColorPickerControl("टेक्स्ट रंग (Primary Text)", draft.textColorHex) { v -> vm.updateDraftConfig { it.copy(textColorHex = v) } }
            ColorPickerControl("बटन रंग (Button Override)", draft.buttonColorHex) { v -> vm.updateDraftConfig { it.copy(buttonColorHex = v) } }
            ColorPickerControl("स्टेटस बार रंग (Status Bar)", draft.statusBarColorHex) { v -> vm.updateDraftConfig { it.copy(statusBarColorHex = v) } }
            ColorPickerControl("नेविगेशन बार रंग (Nav Bar)", draft.navBarColorHex) { v -> vm.updateDraftConfig { it.copy(navBarColorHex = v) } }
        }

        AdminSectionCard(
            title = "A4. फ़ॉन्ट, आकार, कोने, बटन व थीम मोड",
            subtitle = "हिंदी फ़ॉन्ट (Noto, Mukta, Hind), टेक्स्ट साइज, कार्ड गोल कोने व Light/Dark मोड नियंत्रित करें।"
        ) {
            Text("हिंदी व अंग्रेज़ी फ़ॉन्ट", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AppFontChoice.entries) { f ->
                    FilterChip(
                        selected = draft.fontFamily == f.name,
                        onClick = { vm.updateDraftConfig { it.copy(fontFamily = f.name) } },
                        label = { Text(f.labelHi) }
                    )
                }
            }
            Text("टेक्स्ट आकार (Font Size)", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FontScaleMode.entries.forEach { fs ->
                    FilterChip(
                        selected = draft.fontScaleMode == fs.name,
                        onClick = { vm.updateDraftConfig { it.copy(fontScaleMode = fs.name) } },
                        label = { Text(fs.labelHi) }
                    )
                }
            }
            Text("कोने की गोलाई (Corner Radius): ${draft.cornerRadiusDp} dp", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = draft.cornerRadiusDp.toFloat().coerceIn(4f, 28f),
                onValueChange = { v -> vm.updateDraftConfig { it.copy(cornerRadiusDp = v.toLong()) } },
                valueRange = 4f..28f
            )
            Text("कार्ड ऊँचाई/छाया (Card Elevation): ${draft.cardElevationDp} dp", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = draft.cardElevationDp.toFloat().coerceIn(0f, 10f),
                onValueChange = { v -> vm.updateDraftConfig { it.copy(cardElevationDp = v.toLong()) } },
                valueRange = 0f..10f
            )
            Text("बटन शैली (Button Style)", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ButtonStyleMode.entries) { bs ->
                    FilterChip(
                        selected = draft.buttonStyle == bs.name,
                        onClick = { vm.updateDraftConfig { it.copy(buttonStyle = bs.name) } },
                        label = { Text(bs.labelHi) }
                    )
                }
            }
            Text("डिफ़ॉल्ट ऐप थीम (Default Theme)", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { tm ->
                    FilterChip(
                        selected = draft.defaultThemeMode == tm.name,
                        onClick = { vm.updateDraftConfig { it.copy(defaultThemeMode = tm.name) } },
                        label = { Text(tm.name) }
                    )
                }
            }
            AdminSettingSwitch(
                title = "विद्यार्थी थीम बदल सके",
                description = "बंद करने पर ऊपर व प्रोफ़ाइल में Light/Dark टॉगल छिप जाएगा।",
                checked = draft.showThemeToggleToStudent,
                onCheckedChange = { v -> vm.updateDraftConfig { it.copy(showThemeToggleToStudent = v) } }
            )
        }

        AdminSectionCard(
            title = "A5. होम बैकग्राउंड व थीम JSON एक्सपोर्ट/इम्पोर्ट",
            subtitle = "ठोस रंग, ग्रेडिएंट या फोटो बैकग्राउंड लगाएँ और थीम साझा करें।"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DEFAULT" to "सादा", "SOLID" to "ठोस रंग", "GRADIENT" to "ग्रेडिएंट", "IMAGE" to "फोटो").forEach { (id, lbl) ->
                    FilterChip(
                        selected = draft.homeBgType == id,
                        onClick = { vm.updateDraftConfig { it.copy(homeBgType = id) } },
                        label = { Text(lbl) }
                    )
                }
            }
            if (draft.homeBgType == "SOLID" || draft.homeBgType == "GRADIENT") {
                ColorPickerControl("बैकग्राउंड रंग 1", draft.homeBgColor1Hex) { v -> vm.updateDraftConfig { it.copy(homeBgColor1Hex = v) } }
            }
            if (draft.homeBgType == "GRADIENT") {
                ColorPickerControl("बैकग्राउंड रंग 2", draft.homeBgColor2Hex) { v -> vm.updateDraftConfig { it.copy(homeBgColor2Hex = v) } }
            }
            if (draft.homeBgType == "IMAGE") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = draft.homeBgImageUrl,
                        onValueChange = { v -> vm.updateDraftConfig { it.copy(homeBgImageUrl = v) } },
                        label = { Text("Home Background Image URL") },
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalIconButton(onClick = {
                        pickTarget = "homeBg"
                        vm.markExternalPickerLaunched()
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick BG") }
                }
            }
            HorizontalDivider()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = {
                    exportedTheme = vm.exportThemeJson()
                    clipboard.setText(AnnotatedString(exportedTheme))
                    vm.showMessage("थीम JSON कॉपी हो गई ✓")
                }, modifier = Modifier.weight(1f)) { Text("थीम Export/Copy") }
            }
            if (exportedTheme.isNotBlank()) {
                OutlinedTextField(value = exportedTheme, onValueChange = {}, readOnly = true, maxLines = 4, modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(
                value = importThemeInput,
                onValueChange = { importThemeInput = it },
                label = { Text("Paste Theme JSON to Import") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = { if (importThemeInput.isNotBlank()) vm.importThemeJson(importThemeInput) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("थीम JSON इम्पोर्ट करें") }
        }
    }
}

@Composable
fun AdminSectionB(
    draft: InstituteConfig,
    vm: MainViewModel
) {
    var slideTitleHi by remember { mutableStateOf("") }
    var slideTitleEn by remember { mutableStateOf("") }
    var slideImg by remember { mutableStateOf("") }
    var slideActionType by remember { mutableStateOf("ROUTE") }
    var slideTarget by remember { mutableStateOf("inquiry") }

    val slidePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            vm.uploadAdminImage(uri, folder = "banners", fileKey = "slide_${System.currentTimeMillis()}") { cloudUrl ->
                slideImg = cloudUrl
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSectionCard(
            title = "B1. नीचे के टैब (3–5 Bottom Tabs)",
            subtitle = "टैब का नाम, आइकन बदलें, क्रम ऊपर-नीचे करें या चालू/बंद करें (कम से कम 3 आवश्यक)।"
        ) {
            val tabs = draft.navTabs.ifEmpty { com.example.data.DefaultSeedData.defaultNavTabs }.sortedBy { it.orderIndex }
            tabs.forEachIndexed { index, tab ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}. ${tab.id.uppercase()}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = {
                                    if (index > 0) {
                                        val mut = tabs.toMutableList()
                                        val tmp = mut[index - 1]
                                        mut[index - 1] = mut[index]
                                        mut[index] = tmp
                                        val reindexed = mut.mapIndexed { i, t -> t.copy(orderIndex = i.toLong()) }
                                        vm.updateDraftConfig { it.copy(navTabs = reindexed) }
                                    }
                                },
                                enabled = index > 0
                            ) { Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up") }
                            IconButton(
                                onClick = {
                                    if (index < tabs.lastIndex) {
                                        val mut = tabs.toMutableList()
                                        val tmp = mut[index + 1]
                                        mut[index + 1] = mut[index]
                                        mut[index] = tmp
                                        val reindexed = mut.mapIndexed { i, t -> t.copy(orderIndex = i.toLong()) }
                                        vm.updateDraftConfig { it.copy(navTabs = reindexed) }
                                    }
                                },
                                enabled = index < tabs.lastIndex
                            ) { Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down") }
                            val enabledCount = tabs.count { it.enabled }
                            Switch(
                                checked = tab.enabled,
                                onCheckedChange = { en ->
                                    if (!en && enabledCount <= 3) {
                                        vm.showMessage("कम से कम 3 टैब चालू रहना ज़रूरी है")
                                    } else {
                                        val upd = tabs.map { if (it.id == tab.id) it.copy(enabled = en) else it }
                                        vm.updateDraftConfig { it.copy(navTabs = upd) }
                                    }
                                }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tab.titleHi,
                                onValueChange = { v ->
                                    val upd = tabs.map { if (it.id == tab.id) it.copy(titleHi = v) else it }
                                    vm.updateDraftConfig { it.copy(navTabs = upd) }
                                },
                                label = { Text("हिंदी नाम") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = tab.titleEn,
                                onValueChange = { v ->
                                    val upd = tabs.map { if (it.id == tab.id) it.copy(titleEn = v) else it }
                                    vm.updateDraftConfig { it.copy(navTabs = upd) }
                                },
                                label = { Text("English") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("HOME", "BOOK", "QUIZ", "NOTICES", "PROFILE", "STAR", "SCHOOL")) { ic ->
                                FilterChip(
                                    selected = tab.iconName == ic,
                                    onClick = {
                                        val upd = tabs.map { if (it.id == tab.id) it.copy(iconName = ic) else it }
                                        vm.updateDraftConfig { it.copy(navTabs = upd) }
                                    },
                                    label = { Text(ic) }
                                )
                            }
                        }
                    }
                }
            }
        }

        AdminSectionCard(
            title = "B2. साइड ड्रॉअर (Navigation Drawer)",
            subtitle = "ऊपर बाएँ मेनू बटन व उसमें दिखने वाले आइटम नियंत्रित करें।"
        ) {
            AdminSettingSwitch(
                title = "साइड मेनू दराज (Drawer) चालू करें",
                checked = draft.drawerEnabled,
                onCheckedChange = { v -> vm.updateDraftConfig { it.copy(drawerEnabled = v) } }
            )
            AdminField(
                value = draft.drawerItemsCsv,
                onValueChange = { v -> vm.updateDraftConfig { it.copy(drawerItemsCsv = v) } },
                label = "Drawer Items (comma separated)",
                helper = "विकल्प: about,inquiry,toppers,doubts,attendance,materials,fees,custom"
            )
        }

        AdminSectionCard(
            title = "B3. होम स्क्रीन ब्लॉक क्रम (Reorder & Toggle)",
            subtitle = "होम स्क्रीन के कार्ड ऊपर-नीचे करें या छुपाएँ।"
        ) {
            val blocks = draft.homeBlocks.ifEmpty { com.example.data.DefaultSeedData.defaultHomeBlocks }.sortedBy { it.orderIndex }
            blocks.forEachIndexed { idx, blk ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${idx + 1}. ${blk.titleHi}", fontWeight = FontWeight.SemiBold)
                        Text(blk.id, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = {
                        if (idx > 0) {
                            val mut = blocks.toMutableList()
                            val t = mut[idx - 1]; mut[idx - 1] = mut[idx]; mut[idx] = t
                            vm.updateDraftConfig { it.copy(homeBlocks = mut.mapIndexed { i, b -> b.copy(orderIndex = i.toLong()) }) }
                        }
                    }, enabled = idx > 0) { Icon(Icons.Default.ArrowUpward, contentDescription = "Up") }
                    IconButton(onClick = {
                        if (idx < blocks.lastIndex) {
                            val mut = blocks.toMutableList()
                            val t = mut[idx + 1]; mut[idx + 1] = mut[idx]; mut[idx] = t
                            vm.updateDraftConfig { it.copy(homeBlocks = mut.mapIndexed { i, b -> b.copy(orderIndex = i.toLong()) }) }
                        }
                    }, enabled = idx < blocks.lastIndex) { Icon(Icons.Default.ArrowDownward, contentDescription = "Down") }
                    Switch(checked = blk.enabled, onCheckedChange = { en ->
                        val upd = blocks.map { if (it.id == blk.id) it.copy(enabled = en) else it }
                        vm.updateDraftConfig { it.copy(homeBlocks = upd) }
                    })
                }
                HorizontalDivider()
            }
        }

        AdminSectionCard(
            title = "B4. स्लाइड होने वाले बैनर (Banner Carousel)",
            subtitle = "होम पर फोटो स्लाइड, लिंक व तारीख़ जोड़ें।"
        ) {
            AdminField(slideTitleHi, { slideTitleHi = it }, "बैनर शीर्षक (हिंदी)")
            AdminField(slideTitleEn, { slideTitleEn = it }, "Banner Title (English)")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = slideImg, onValueChange = { slideImg = it }, label = { Text("Image URL (Optional)") }, modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = {
                    vm.markExternalPickerLaunched()
                    slidePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick banner image") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ROUTE", "URL", "PHONE", "WHATSAPP").forEach { act ->
                    FilterChip(selected = slideActionType == act, onClick = { slideActionType = act }, label = { Text(act) })
                }
            }
            AdminField(slideTarget, { slideTarget = it }, "Action Target (e.g. inquiry, toppers, https://...)")
            Button(
                onClick = {
                    if (slideTitleHi.isNotBlank() || slideImg.isNotBlank()) {
                        val slide = BannerSlide(
                            id = "slide_${System.currentTimeMillis()}",
                            titleHi = slideTitleHi.ifBlank { slideTitleEn },
                            titleEn = slideTitleEn.ifBlank { slideTitleHi },
                            imageUrl = slideImg,
                            actionType = slideActionType,
                            actionTarget = slideTarget
                        )
                        vm.updateDraftConfig { it.copy(bannerSlides = it.bannerSlides + slide) }
                        slideTitleHi = ""; slideTitleEn = ""; slideImg = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("बैनर स्लाइड जोड़ें") }

            draft.bannerSlides.forEach { sl ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("${sl.titleHi} (${sl.actionType})", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = {
                        vm.updateDraftConfig { c -> c.copy(bannerSlides = c.bannerSlides.filterNot { it.id == sl.id }) }
                    }) { Icon(Icons.Default.Delete, contentDescription = "Delete slide", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }

        AdminSectionCard(
            title = "B5. फ़्लोटिंग बटन (FAB), पॉपअप और चलती पट्टी (Marquee)",
            subtitle = "कॉल/WhatsApp फ़्लोटिंग बटन, ऐप खुलते ही ऑफर पॉपअप व स्क्रॉलिंग न्यूज़ बार।"
        ) {
            AdminSettingSwitch("फ़्लोटिंग कॉल/WhatsApp बटन चालू करें", checked = draft.fabEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(fabEnabled = v) } })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("WHATSAPP", "CALL", "BOTH").forEach { m ->
                    FilterChip(selected = draft.fabMode == m, onClick = { vm.updateDraftConfig { it.copy(fabMode = m) } }, label = { Text(m) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("END" to "दाएँ (Right)", "START" to "बाएँ (Left)").forEach { (p, lbl) ->
                    FilterChip(selected = draft.fabPosition == p, onClick = { vm.updateDraftConfig { it.copy(fabPosition = p) } }, label = { Text(lbl) })
                }
            }
            ColorPickerControl("FAB रंग", draft.fabColorHex) { v -> vm.updateDraftConfig { it.copy(fabColorHex = v) } }

            HorizontalDivider()
            AdminSettingSwitch("शुरुआती पॉपअप संदेश (Startup Popup)", "ऐप खुलने पर विशेष सूचना या ऑफर दिखाएँ", draft.popupEnabled) { v ->
                vm.updateDraftConfig { it.copy(popupEnabled = v) }
            }
            AdminField(draft.popupTitleHi, { v -> vm.updateDraftConfig { it.copy(popupTitleHi = v) } }, "पॉपअप शीर्षक (हिंदी)")
            AdminField(draft.popupTitleEn, { v -> vm.updateDraftConfig { it.copy(popupTitleEn = v) } }, "Popup Title (English)")
            AdminField(draft.popupBodyHi, { v -> vm.updateDraftConfig { it.copy(popupBodyHi = v) } }, "पॉपअप संदेश (हिंदी)", minLines = 2)
            AdminField(draft.popupBodyEn, { v -> vm.updateDraftConfig { it.copy(popupBodyEn = v) } }, "Popup Body (English)", minLines = 2)
            AdminField(draft.popupImageUrl, { v -> vm.updateDraftConfig { it.copy(popupImageUrl = v) } }, "Popup Image URL (Optional)")
            AdminField(draft.popupBtnTextHi, { v -> vm.updateDraftConfig { it.copy(popupBtnTextHi = v) } }, "बटन टेक्स्ट (हिंदी)")
            AdminField(draft.popupActionUrl, { v -> vm.updateDraftConfig { it.copy(popupActionUrl = v) } }, "Action (e.g. route://inquiry or https://...)")
            AdminField(draft.popupMaxShows.toString(), { v -> vm.updateDraftConfig { it.copy(popupMaxShows = v.toLongOrNull() ?: 2L) } }, "अधिकतम कितनी बार दिखे (Max Shows)")

            HorizontalDivider()
            AdminSettingSwitch("चलती पट्टी / न्यूज़ टिकर (Marquee)", checked = draft.marqueeEnabled, onCheckedChange = { v -> vm.updateDraftConfig { it.copy(marqueeEnabled = v) } })
            AdminField(draft.marqueeTextHi, { v -> vm.updateDraftConfig { it.copy(marqueeTextHi = v) } }, "चलती पट्टी टेक्स्ट (हिंदी)")
            AdminField(draft.marqueeTextEn, { v -> vm.updateDraftConfig { it.copy(marqueeTextEn = v) } }, "Marquee Text (English)")
        }
    }
}
