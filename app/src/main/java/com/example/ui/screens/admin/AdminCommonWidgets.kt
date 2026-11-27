package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.parseColorOrNull
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AdminSectionCard(
    title: String,
    subtitle: String = "",
    initiallyExpanded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (subtitle.isNotBlank()) {
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }
            if (expanded) {
                HorizontalDivider()
                content()
            }
        }
    }
}

@Composable
fun AdminSettingSwitch(
    title: String,
    description: String = "",
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            if (description.isNotBlank()) {
                Text(description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun AdminField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    helper: String = "",
    minLines: Int = 1,
    singleLine: Boolean = minLines == 1
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            minLines = minLines,
            singleLine = singleLine,
            modifier = Modifier.fillMaxWidth()
        )
        if (helper.isNotBlank()) {
            Text(helper, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp, start = 4.dp))
        }
    }
}

private val quickColorSwatches = listOf(
    "#0E4DA4", "#006A6A", "#E65100", "#16A34A", "#7C3AED",
    "#DC2626", "#D97706", "#0F172A", "#FFFFFF", "#F7F9FC"
)

@Composable
fun ColorPickerControl(
    label: String,
    hexValue: String,
    onHexChange: (String) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    val parsedColor = parseColorOrNull(hexValue) ?: MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(parsedColor)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable { showPicker = !showPicker }
            )
            OutlinedTextField(
                value = hexValue,
                onValueChange = onHexChange,
                label = { Text(label) },
                placeholder = { Text("#RRGGBB") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { showPicker = !showPicker }) {
                Text(if (showPicker) "बंद" else "चुनें")
            }
        }

        if (showPicker) {
            val initR = (parsedColor.red * 255f).roundToInt().coerceIn(0, 255)
            val initG = (parsedColor.green * 255f).roundToInt().coerceIn(0, 255)
            val initB = (parsedColor.blue * 255f).roundToInt().coerceIn(0, 255)
            var r by remember(hexValue) { mutableIntStateOf(initR) }
            var g by remember(hexValue) { mutableIntStateOf(initG) }
            var b by remember(hexValue) { mutableIntStateOf(initB) }

            fun emitRgb(nr: Int, ng: Int, nb: Int) {
                r = nr; g = ng; b = nb
                onHexChange(String.format(Locale.US, "#%02X%02X%02X", nr, ng, nb))
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickColorSwatches) { sw ->
                            val swColor = parseColorOrNull(sw) ?: Color.Gray
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(swColor)
                                    .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    .clickable { onHexChange(sw) }
                            )
                        }
                    }
                    Text("R: $r", style = MaterialTheme.typography.labelSmall)
                    Slider(value = r.toFloat(), onValueChange = { emitRgb(it.roundToInt(), g, b) }, valueRange = 0f..255f)
                    Text("G: $g", style = MaterialTheme.typography.labelSmall)
                    Slider(value = g.toFloat(), onValueChange = { emitRgb(r, it.roundToInt(), b) }, valueRange = 0f..255f)
                    Text("B: $b", style = MaterialTheme.typography.labelSmall)
                    Slider(value = b.toFloat(), onValueChange = { emitRgb(r, g, it.roundToInt()) }, valueRange = 0f..255f)
                    if (hexValue.isNotBlank()) {
                        TextButton(onClick = { onHexChange("") }) { Text("डिफ़ॉल्ट रंग पर रीसेट करें") }
                    }
                }
            }
        }
    }
}

data class AdminSearchGuideItem(
    val categoryCode: String,
    val titleHi: String,
    val keywords: String
)

val adminSearchDirectory = listOf(
    AdminSearchGuideItem("A", "लोगो (Splash, Header, Login, Report Card, Watermark)", "logo icon splash watermark header login"),
    AdminSearchGuideItem("A", "रंग और 1-टैप थीम प्रीसेट (Primary, Secondary, Accent, Background, Card)", "color hex theme preset picker status navigation bar"),
    AdminSearchGuideItem("A", "फ़ॉन्ट, टेक्स्ट आकार, कोने और बटन शैली", "font noto mukta hind jakarta size radius elevation button"),
    AdminSearchGuideItem("A", "होम बैकग्राउंड (Solid, Gradient, Image) और थीम JSON", "home background gradient solid image theme json"),
    AdminSearchGuideItem("B", "नीचे के 3–5 टैब और दराज (Navigation Tabs & Drawer)", "bottom tab navigation drawer menu"),
    AdminSearchGuideItem("B", "होम स्क्रीन ब्लॉक क्रम, स्लाइड बैनर, FAB, पॉपअप व टिकर", "home layout reorder carousel banner fab whatsapp popup marquee"),
    AdminSearchGuideItem("C", "ऐप के सभी लेबल (हिंदी/English शब्दकोश)", "label text custom dictionary hindi english"),
    AdminSearchGuideItem("C", "संस्था, बैच, समय-सारिणी, फीस तालिका और छुट्टियाँ", "about batch timing fee table holiday calendar"),
    AdminSearchGuideItem("C", "शिक्षक, सूचनाएँ, विचार, FAQ, टॉपर, प्रशंसापत्र और गैलरी", "teacher notice quote faq topper testimonial gallery youtube video"),
    AdminSearchGuideItem("C", "कस्टम पेज बिल्डर, कस्टम बटन व प्राइवेसी/नियम", "custom page button card privacy terms"),
    AdminSearchGuideItem("D", "संपर्क व्यक्ति, सोशल मीडिया लिंक, नक्शा और प्रवेश फॉर्म", "contact phone whatsapp email social youtube instagram map lat lng inquiry"),
    AdminSearchGuideItem("E", "किताब/PDF अपलोड, वीडियो/ऑडियो, सुरक्षा, पासकोड व कोटा", "book pdf upload multiple drive video audio watermark screenshot passcode trash quota"),
    AdminSearchGuideItem("E", "आधिकारिक NCERT लिंक व कॉपीराइट नियम", "ncert link permission copyright"),
    AdminSearchGuideItem("F", "क्विज़ निर्माता, निगेटिव मार्किंग, CSV इम्पोर्ट व ऑटो-क्विज़", "quiz mcq timer negative marks shuffle attempts certificate csv auto"),
    AdminSearchGuideItem("G", "विद्यार्थी अनुमोदन, बैच, उपस्थिति, रिपोर्ट कार्ड PDF, फीस व पुश अलर्ट", "student approval batch attendance report card fee receipt push notification birthday doubt"),
    AdminSearchGuideItem("H", "सभी 19 फ़ीचर स्विच व गेस्ट मोड", "feature toggle switch guest mode disable enable"),
    AdminSearchGuideItem("I", "पासवर्ड, PIN लॉक, मल्टी-स्टाफ़ भूमिका, मेंटेनेंस व फोर्स अपडेट", "password pin staff role teacher admin activity log remote logout device maintenance update"),
    AdminSearchGuideItem("J", "डेटा बैकअप/रिस्टोर JSON, CSV एक्सपोर्ट, विश्लेषण व सहायता", "backup restore json csv analytics storage help guide")
)
