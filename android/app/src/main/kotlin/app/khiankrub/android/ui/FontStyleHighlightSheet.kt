// Copyright 2026 KhianKrub Android Contributors
// Licensed under the Apache License, Version 2.0

package app.khiankrub.android.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatClear
import androidx.compose.material.icons.filled.FormatColorReset
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Subscript
import androidx.compose.material.icons.filled.Superscript
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

internal enum class FontHubTab {
    COLOR_HIGHLIGHT,
    FONT,
    STYLES,
}

internal data class WordHighlightColor(
    val ooxml: String,
    val hex: String,
    val thaiLabel: String,
    val swatch: Color,
)

/** Standard 15 Microsoft Word OOXML highlight colors (`w:highlight`). */
internal val WORD_HIGHLIGHT_COLORS: List<WordHighlightColor> = listOf(
    WordHighlightColor("yellow", "FFFF00", "เหลือง", Color(0xFFFFFF00)),
    WordHighlightColor("green", "00FF00", "เขียวสว่าง", Color(0xFF00FF00)),
    WordHighlightColor("cyan", "00FFFF", "ฟ้าอ่อน", Color(0xFF00FFFF)),
    WordHighlightColor("magenta", "FF00FF", "ชมพู", Color(0xFFFF00FF)),
    WordHighlightColor("blue", "0000FF", "น้ำเงิน", Color(0xFF0000FF)),
    WordHighlightColor("red", "FF0000", "แดง", Color(0xFFFF0000)),
    WordHighlightColor("darkBlue", "000080", "กรมท่า", Color(0xFF000080)),
    WordHighlightColor("darkCyan", "008080", "เขียวอมฟ้า", Color(0xFF008080)),
    WordHighlightColor("darkGreen", "008000", "เขียวเข้ม", Color(0xFF008000)),
    WordHighlightColor("darkMagenta", "800080", "ม่วงเข้ม", Color(0xFF800080)),
    WordHighlightColor("darkRed", "800000", "แดงเข้ม", Color(0xFF800000)),
    WordHighlightColor("darkYellow", "808000", "เขียวมะกอก", Color(0xFF808000)),
    WordHighlightColor("darkGray", "808080", "เทาเข้ม", Color(0xFF808080)),
    WordHighlightColor("lightGray", "C0C0C0", "เทาอ่อน", Color(0xFFC0C0C0)),
    WordHighlightColor("black", "000000", "ดำ", Color(0xFF000000)),
)

internal data class TextColorSwatch(
    val hex: String,
    val thaiLabel: String,
    val swatch: Color,
)

internal val TEXT_COLOR_SWATCHES: List<TextColorSwatch> = listOf(
    TextColorSwatch("000000", "ดำ", Color(0xFF000000)),
    TextColorSwatch("4B5563", "เทาเข้ม", Color(0xFF4B5563)),
    TextColorSwatch("1E3A8A", "กรมท่า", Color(0xFF1E3A8A)),
    TextColorSwatch("2563EB", "น้ำเงิน", Color(0xFF2563EB)),
    TextColorSwatch("0284C7", "ฟ้า", Color(0xFF0284C7)),
    TextColorSwatch("166534", "เขียวเข้ม", Color(0xFF166534)),
    TextColorSwatch("16A34A", "เขียว", Color(0xFF16A34A)),
    TextColorSwatch("991B1B", "แดงเข้ม", Color(0xFF991B1B)),
    TextColorSwatch("DC2626", "แดง", Color(0xFFDC2626)),
    TextColorSwatch("EA580C", "ส้ม", Color(0xFFEA580C)),
    TextColorSwatch("D97706", "ทอง", Color(0xFFD97706)),
    TextColorSwatch("7C3AED", "ม่วง", Color(0xFF7C3AED)),
    TextColorSwatch("DB2777", "ชมพูเข้ม", Color(0xFFDB2777)),
    TextColorSwatch("78350F", "น้ำตาล", Color(0xFF78350F)),
)

internal data class ParagraphStylePreset(
    val id: String,
    val thaiTitle: String,
    val subtitle: String,
    val previewSp: Int,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val accentTint: Boolean = false,
    val quoteBar: Boolean = false,
)

internal val PARAGRAPH_STYLE_PRESETS: List<ParagraphStylePreset> = listOf(
    ParagraphStylePreset("Normal", "ปกติ", "เนื้อหาเอกสารทั่วไป", 15),
    ParagraphStylePreset("Heading1", "หัวข้อ 1", "หัวข้อหลัก / ชื่อบท", 19, bold = true, accentTint = true),
    ParagraphStylePreset("Heading2", "หัวข้อ 2", "หัวข้อย่อยระดับ 2", 17, bold = true, accentTint = true),
    ParagraphStylePreset("Heading3", "หัวข้อ 3", "หัวข้อย่อยระดับ 3", 15, bold = true, accentTint = true),
    ParagraphStylePreset("Title", "ชื่อเรื่อง", "หัวเรื่องใหญ่หน้าปก", 20, bold = true),
    ParagraphStylePreset("Subtitle", "ชื่อเรื่องรอง", "คำอธิบายใต้ชื่อเรื่อง", 14, italic = true),
    ParagraphStylePreset("Quote", "คำคม / อ้างอิง", "ข้อความอ้างอิงเยื้องขอบ", 14, italic = true, quoteBar = true),
    ParagraphStylePreset("NoSpacing", "ไม่มีช่องว่าง", "ย่อหน้าชิดกันไม่เว้นระยะ", 14),
)

internal fun thaiStyleLabel(styleId: String, styleName: String): String = when {
    styleId.equals("Normal", ignoreCase = true) || styleName.equals("Normal", ignoreCase = true) -> "ปกติ"
    styleId.equals("NoSpacing", ignoreCase = true) || styleName.equals("No Spacing", ignoreCase = true) -> "ไม่เว้นระยะ"
    styleId.equals("Heading1", ignoreCase = true) || styleName.equals("Heading 1", ignoreCase = true) -> "หัวข้อ 1"
    styleId.equals("Heading2", ignoreCase = true) || styleName.equals("Heading 2", ignoreCase = true) -> "หัวข้อ 2"
    styleId.equals("Heading3", ignoreCase = true) || styleName.equals("Heading 3", ignoreCase = true) -> "หัวข้อ 3"
    styleId.equals("Heading4", ignoreCase = true) || styleName.equals("Heading 4", ignoreCase = true) -> "หัวข้อ 4"
    styleId.equals("Title", ignoreCase = true) || styleName.equals("Title", ignoreCase = true) -> "ชื่อเรื่อง"
    styleId.equals("Subtitle", ignoreCase = true) || styleName.equals("Subtitle", ignoreCase = true) -> "ชื่อเรื่องรอง"
    styleId.equals("Quote", ignoreCase = true) || styleName.equals("Quote", ignoreCase = true) -> "คำคม"
    styleId.equals("ListParagraph", ignoreCase = true) || styleName.equals("List Paragraph", ignoreCase = true) -> "รายการ"
    styleName.isNotBlank() -> styleName
    styleId.isNotBlank() -> styleId
    else -> "ปกติ"
}

internal fun parseHexColorOrNull(hex: String?): Color? {
    val clean = hex?.trim()?.removePrefix("#") ?: return null
    if (clean.length != 6 || clean.equals("auto", ignoreCase = true) || clean.equals("none", ignoreCase = true)) {
        return null
    }
    val rgb = clean.toLongOrNull(16) ?: return null
    return Color((0xFF000000L or rgb))
}

internal fun contrastIconColor(bg: Color): Color =
    if (bg.luminance() > 0.42f) Color(0xFF111827) else Color.White

/**
 * Toolbar button with an icon and a live colored underline bar underneath
 * (used for Text Color `A` and Highlight marker on `FormattingBottomBar`).
 */
@Composable
internal fun ColorIndicatorIconBtn(
    icon: ImageVector,
    description: String,
    indicatorColor: Color?,
    emptyIndicatorColor: Color,
    active: Boolean,
    onClick: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    val bgColor = when {
        active && indicatorColor != null -> indicatorColor.copy(alpha = 0.22f)
        active -> accent.copy(alpha = 0.18f)
        else -> Color.Transparent
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        modifier = Modifier
            .size(36.dp)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = if (active) accent else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(indicatorColor ?: emptyIndicatorColor)
                    .border(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(2.dp),
                    ),
            )
        }
    }
}

/**
 * Unified Font, Style, Text Color & Highlight Hub bottom sheet.
 * Keeps formatting easy, discoverable, and uncluttered from one compact sheet.
 */
@Composable
internal fun FontStyleHighlightSheet(
    initialTab: FontHubTab,
    highlightFirst: Boolean,
    fontName: String,
    fontSize: Float?,
    bold: Boolean,
    italic: Boolean,
    underline: Boolean,
    strike: Boolean,
    superscript: Boolean,
    subscript: Boolean,
    textColorHex: String,
    highlightHex: String?,
    styleId: String,
    styleName: String,
    onSelectHighlight: (ooxmlColor: String, hex: String) -> Unit,
    onClearHighlight: () -> Unit,
    onSelectTextColor: (hexOrAuto: String) -> Unit,
    onOpenFontPicker: () -> Unit,
    onImportFont: () -> Unit,
    onOpenSizePicker: () -> Unit,
    onSelectSize: (Float) -> Unit,
    onGrowFont: () -> Unit,
    onShrinkFont: () -> Unit,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit,
    onToggleStrike: () -> Unit,
    onToggleSuperscript: () -> Unit,
    onToggleSubscript: () -> Unit,
    onToggleThaiDigits: () -> Unit,
    onSelectStyle: (styleId: String, thaiLabel: String) -> Unit,
    onClearFormatting: () -> Unit,
    onFixThaiWordCompat: () -> Unit,
    onClose: () -> Unit,
) {
    var activeTab by remember(initialTab, highlightFirst) { mutableStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ฟอนต์ สี ไฮไลต์ และสไตล์",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                val sizeSummary = fontSize?.let {
                    if (it % 1f == 0f) "${it.toInt()} pt" else "$it pt"
                } ?: "ขนาดผสม"
                Text(
                    text = "${thaiStyleLabel(styleId, styleName)} · $fontName · $sizeSummary",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Close, contentDescription = "ปิด", modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(8.dp))

        // 3-tab segmented switcher
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                HubTabPill(
                    label = "ไฮไลต์ & สี",
                    icon = Icons.Default.Palette,
                    selected = activeTab == FontHubTab.COLOR_HIGHLIGHT,
                    onClick = { activeTab = FontHubTab.COLOR_HIGHLIGHT },
                    modifier = Modifier.weight(1f),
                )
                HubTabPill(
                    label = "ฟอนต์",
                    icon = Icons.Default.TextFields,
                    selected = activeTab == FontHubTab.FONT,
                    onClick = { activeTab = FontHubTab.FONT },
                    modifier = Modifier.weight(1f),
                )
                HubTabPill(
                    label = "สไตล์",
                    icon = Icons.Default.Style,
                    selected = activeTab == FontHubTab.STYLES,
                    onClick = { activeTab = FontHubTab.STYLES },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Scrollable tab content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (activeTab) {
                FontHubTab.COLOR_HIGHLIGHT -> {
                    if (highlightFirst) {
                        HighlightPaletteSection(
                            currentHighlightHex = highlightHex,
                            onSelectHighlight = onSelectHighlight,
                            onClearHighlight = onClearHighlight,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        TextColorPaletteSection(
                            currentTextColorHex = textColorHex,
                            onSelectTextColor = onSelectTextColor,
                        )
                    } else {
                        TextColorPaletteSection(
                            currentTextColorHex = textColorHex,
                            onSelectTextColor = onSelectTextColor,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        HighlightPaletteSection(
                            currentHighlightHex = highlightHex,
                            onSelectHighlight = onSelectHighlight,
                            onClearHighlight = onClearHighlight,
                        )
                    }
                }

                FontHubTab.FONT -> {
                    FontTabSection(
                        fontName = fontName,
                        fontSize = fontSize,
                        bold = bold,
                        italic = italic,
                        underline = underline,
                        strike = strike,
                        superscript = superscript,
                        subscript = subscript,
                        onOpenFontPicker = onOpenFontPicker,
                        onImportFont = onImportFont,
                        onOpenSizePicker = onOpenSizePicker,
                        onSelectSize = onSelectSize,
                        onGrowFont = onGrowFont,
                        onShrinkFont = onShrinkFont,
                        onToggleBold = onToggleBold,
                        onToggleItalic = onToggleItalic,
                        onToggleUnderline = onToggleUnderline,
                        onToggleStrike = onToggleStrike,
                        onToggleSuperscript = onToggleSuperscript,
                        onToggleSubscript = onToggleSubscript,
                        onToggleThaiDigits = onToggleThaiDigits,
                        onClearFormatting = onClearFormatting,
                    )
                }

                FontHubTab.STYLES -> {
                    StylesTabSection(
                        currentStyleId = styleId,
                        currentStyleName = styleName,
                        onSelectStyle = onSelectStyle,
                        onClearFormatting = onClearFormatting,
                        onFixThaiWordCompat = onFixThaiWordCompat,
                    )
                }
            }
        }
    }
}

@Composable
private fun HubTabPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) KhianKrubColors.BandNavy else Color.Transparent,
        modifier = modifier
            .height(34.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) KhianKrubColors.BandGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HighlightPaletteSection(
    currentHighlightHex: String?,
    onSelectHighlight: (ooxmlColor: String, hex: String) -> Unit,
    onClearHighlight: () -> Unit,
) {
    val activeHex = currentHighlightHex?.trim()?.removePrefix("#")?.uppercase()
    val hasHighlight = activeHex != null && activeHex.length == 6 && activeHex != "NONE"
    val activeColor = parseHexColorOrNull(activeHex)
    val matchedPreset = WORD_HIGHLIGHT_COLORS.firstOrNull { it.hex.equals(activeHex, ignoreCase = true) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = Icons.Default.BorderColor,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "สีไฮไลต์ข้อความ (Highlight)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (hasHighlight) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (activeColor != null) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(activeColor)
                                .border(0.8.dp, Color.Gray, CircleShape),
                        )
                    }
                    Text(
                        text = matchedPreset?.thaiLabel ?: "#$activeHex",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Clear / No highlight button
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (!hasHighlight) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            border = BorderStroke(
                width = if (!hasHighlight) 1.5.dp else 1.dp,
                color = if (!hasHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClearHighlight),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.FormatColorReset,
                    contentDescription = null,
                    tint = if (!hasHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "ไม่มีสี (ล้างไฮไลต์และพื้นหลังข้อความ)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (!hasHighlight) FontWeight.Bold else FontWeight.Medium,
                    color = if (!hasHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                if (!hasHighlight) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // 5 columns x 3 rows grid of all 15 official Word highlight colors
        val rows = WORD_HIGHLIGHT_COLORS.chunked(5)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (rowItems in rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (item in rowItems) {
                        val selected = activeHex.equals(item.hex, ignoreCase = true)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    else Color.Transparent
                                )
                                .clickable { onSelectHighlight(item.ooxml, item.hex) }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(item.swatch)
                                    .border(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(8.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = item.thaiLabel,
                                        tint = contrastIconColor(item.swatch),
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.thaiLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TextColorPaletteSection(
    currentTextColorHex: String,
    onSelectTextColor: (String) -> Unit,
) {
    val cleanCur = currentTextColorHex.trim().removePrefix("#").uppercase()
    val isAuto = cleanCur.isBlank() || cleanCur == "AUTO"

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = Icons.Default.FormatColorText,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "สีตัวอักษร",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = if (isAuto) "อัตโนมัติ" else TEXT_COLOR_SWATCHES.firstOrNull { it.hex == cleanCur }?.thaiLabel ?: "#$cleanCur",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Auto color chip
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isAuto) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(
                width = if (isAuto) 1.5.dp else 1.dp,
                color = if (isAuto) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectTextColor("auto") },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(1.dp, Color.Gray, CircleShape),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "อัตโนมัติ (ดำ/ขาวตามโหมดหน้ากระดาษ)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isAuto) FontWeight.Bold else FontWeight.Medium,
                    color = if (isAuto) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                if (isAuto) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // 7 columns x 2 rows rich text color swatches
        val rows = TEXT_COLOR_SWATCHES.chunked(7)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (rowItems in rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (item in rowItems) {
                        val selected = !isAuto && cleanCur == item.hex
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectTextColor(item.hex) }
                                .padding(vertical = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(item.swatch)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) KhianKrubColors.BandGold else Color.Gray.copy(alpha = 0.5f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = item.thaiLabel,
                                        tint = contrastIconColor(item.swatch),
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.thaiLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FontTabSection(
    fontName: String,
    fontSize: Float?,
    bold: Boolean,
    italic: Boolean,
    underline: Boolean,
    strike: Boolean,
    superscript: Boolean,
    subscript: Boolean,
    onOpenFontPicker: () -> Unit,
    onImportFont: () -> Unit,
    onOpenSizePicker: () -> Unit,
    onSelectSize: (Float) -> Unit,
    onGrowFont: () -> Unit,
    onShrinkFont: () -> Unit,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit,
    onToggleStrike: () -> Unit,
    onToggleSuperscript: () -> Unit,
    onToggleSubscript: () -> Unit,
    onToggleThaiDigits: () -> Unit,
    onClearFormatting: () -> Unit,
) {
    // Font family card
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenFontPicker)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "แบบอักษร (Font)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = fontName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(onClick = onOpenFontPicker) {
                Text("เปลี่ยน…")
            }
            IconButton(onClick = onImportFont, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.FontDownload, contentDescription = "นำเข้าฟอนต์ .ttf/.otf", modifier = Modifier.size(18.dp))
            }
        }
    }

    // Font size controls + quick chips
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "ขนาดตัวอักษร",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .size(34.dp)
                    .clickable(onClick = onShrinkFont),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Remove, contentDescription = "ลดขนาดอักษร", modifier = Modifier.size(18.dp))
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = KhianKrubColors.BandNavy,
                modifier = Modifier
                    .height(34.dp)
                    .clickable(onClick = onOpenSizePicker),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val txt = when {
                        fontSize == null -> "ขนาดผสม"
                        fontSize % 1f == 0f -> "${fontSize.toInt()} pt"
                        else -> "$fontSize pt"
                    }
                    Text(txt, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .size(34.dp)
                    .clickable(onClick = onGrowFont),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "เพิ่มขนาดอักษร", modifier = Modifier.size(18.dp))
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val quickSizes = listOf(11f, 12f, 14f, 16f, 18f, 20f, 22f, 24f, 28f)
            for (sz in quickSizes) {
                val active = fontSize != null && abs(fontSize - sz) < 0.25f
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = if (active) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .height(32.dp)
                        .clickable { onSelectSize(sz) },
                ) {
                    Box(modifier = Modifier.padding(horizontal = 11.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "${sz.toInt()}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }

    // Formatting toggles (2 rows of 3)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "ลักษณะตัวอักษร",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FmtToggleChip(Icons.Default.FormatBold, "ตัวหนา", bold, onToggleBold, Modifier.weight(1f))
            FmtToggleChip(Icons.Default.FormatItalic, "ตัวเอียง", italic, onToggleItalic, Modifier.weight(1f))
            FmtToggleChip(Icons.Default.FormatUnderlined, "ขีดเส้นใต้", underline, onToggleUnderline, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FmtToggleChip(Icons.Default.FormatStrikethrough, "ขีดฆ่า", strike, onToggleStrike, Modifier.weight(1f))
            FmtToggleChip(Icons.Default.Superscript, "ตัวยก x²", superscript, onToggleSuperscript, Modifier.weight(1f))
            FmtToggleChip(Icons.Default.Subscript, "ตัวห้อย x₂", subscript, onToggleSubscript, Modifier.weight(1f))
        }
    }

    // Quick utility actions
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onToggleThaiDigits,
            modifier = Modifier.weight(1f),
        ) {
            Text("สลับเลขไทย ๑๒๓", style = MaterialTheme.typography.labelMedium)
        }
        OutlinedButton(
            onClick = onClearFormatting,
            modifier = Modifier.weight(1f),
        ) {
            Icon(Icons.Default.FormatClear, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("ล้างรูปแบบ", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun FmtToggleChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
            .height(40.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) KhianKrubColors.BandGold else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StylesTabSection(
    currentStyleId: String,
    currentStyleName: String,
    onSelectStyle: (styleId: String, thaiLabel: String) -> Unit,
    onClearFormatting: () -> Unit,
    onFixThaiWordCompat: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "สไตล์ย่อหน้าและหัวข้อ (Styles)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        val rows = PARAGRAPH_STYLE_PRESETS.chunked(2)
        for (pair in rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (preset in pair) {
                    val selected = currentStyleId.equals(preset.id, ignoreCase = true) ||
                        currentStyleName.replace(" ", "").equals(preset.id, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            width = if (selected) 1.8.dp else 1.dp,
                            color = if (selected) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectStyle(preset.id, preset.thaiTitle) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (preset.quoteBar) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(accent.copy(alpha = 0.7f)),
                                )
                                Spacer(Modifier.width(7.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.thaiTitle,
                                    fontSize = preset.previewSp.sp,
                                    fontWeight = if (preset.bold) FontWeight.Bold else FontWeight.Medium,
                                    fontStyle = if (preset.italic) FontStyle.Italic else FontStyle.Normal,
                                    color = if (preset.accentTint || selected) accent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onClearFormatting,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.FormatClear, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("ล้างรูปแบบ", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = onFixThaiWordCompat,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.FormatAlignJustify, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("ปรับไทย Word", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
