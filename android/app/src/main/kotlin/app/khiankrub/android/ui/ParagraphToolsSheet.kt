// Copyright 2026 KhianKrub Android Contributors
// Licensed under the Apache License, Version 2.0

package app.khiankrub.android.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.filled.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatLineSpacing
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

internal enum class ParagraphHubTab {
    LISTS_INDENT,
    ALIGN_SPACING,
}

internal fun thaiAlignShortLabel(align: String): String = when (align) {
    "center" -> "กลาง"
    "right" -> "ขวา"
    "justify" -> "ชิดขอบ"
    "distribute", "thaiDistribute" -> "กระจายไทย"
    else -> "ชิดซ้าย"
}

/**
 * Unified Paragraph, Lists (Bullets/Numbering), Indent/Outdent, Alignment & Spacing Hub.
 * Consolidates 8 toolbar buttons into one compact, uncluttered icon on `FormattingBottomBar`.
 */
@Composable
internal fun ParagraphToolsSheet(
    initialTab: ParagraphHubTab = ParagraphHubTab.LISTS_INDENT,
    align: String,
    isBulleted: Boolean,
    isNumbered: Boolean,
    lineSpacing: Float,
    spaceBeforePt: Float,
    spaceAfterPt: Float,
    keepNext: Boolean,
    pageBreakBefore: Boolean,
    onToggleBullets: () -> Unit,
    onSelectBulletKind: (kind: String) -> Unit,
    onSelectNumberingKind: (kind: String) -> Unit,
    onSelectMultilevelKind: (kind: String) -> Unit,
    onSelectOfficialThaiList: (style: String, digits: String) -> Unit,
    onTurnOffList: () -> Unit,
    onRestartNumbering: () -> Unit,
    onContinueNumbering: () -> Unit,
    onIndent: () -> Unit,
    onOutdent: () -> Unit,
    onApplyIndentPreset: (leftPt: Float, rightPt: Float, firstLinePt: Float) -> Unit,
    onOpenTabsSheet: () -> Unit,
    onSelectAlign: (alignKey: String, cmd: String) -> Unit,
    onSelectLineSpacing: (spacing: Float) -> Unit,
    onSetSpaceBefore: (pt: Float) -> Unit,
    onSetSpaceAfter: (pt: Float) -> Unit,
    onToggleKeepNext: (Boolean) -> Unit,
    onTogglePageBreakBefore: (Boolean) -> Unit,
    onResetParagraph: () -> Unit,
    onFixThaiWordCompat: () -> Unit,
    onClose: () -> Unit,
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ย่อหน้า รายการ และระยะห่าง",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                val listBadge = when {
                    isBulleted -> "หัวข้อย่อย · "
                    isNumbered -> "เลขลำดับ · "
                    else -> ""
                }
                val lsTxt = if (abs(lineSpacing - lineSpacing.roundToInt()) < 0.01f) {
                    "${lineSpacing.roundToInt()}.0×"
                } else {
                    "${String.format(Locale.US, "%.2f", lineSpacing).trimEnd('0').trimEnd('.')}×"
                }
                Text(
                    text = "$listBadge${thaiAlignShortLabel(align)} · บรรทัด $lsTxt · ก่อน ${spaceBeforePt.roundToInt()} / หลัง ${spaceAfterPt.roundToInt()} pt",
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

        // 2-tab segmented switcher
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
                ParaHubTabPill(
                    label = "รายการ & เยื้อง",
                    icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                    selected = activeTab == ParagraphHubTab.LISTS_INDENT,
                    onClick = { activeTab = ParagraphHubTab.LISTS_INDENT },
                    modifier = Modifier.weight(1f),
                )
                ParaHubTabPill(
                    label = "จัดแนว & ระยะห่าง",
                    icon = Icons.Default.FormatLineSpacing,
                    selected = activeTab == ParagraphHubTab.ALIGN_SPACING,
                    onClick = { activeTab = ParagraphHubTab.ALIGN_SPACING },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (activeTab) {
                ParagraphHubTab.LISTS_INDENT -> {
                    ListsAndIndentTab(
                        isBulleted = isBulleted,
                        isNumbered = isNumbered,
                        onToggleBullets = onToggleBullets,
                        onSelectBulletKind = onSelectBulletKind,
                        onSelectNumberingKind = onSelectNumberingKind,
                        onSelectMultilevelKind = onSelectMultilevelKind,
                        onSelectOfficialThaiList = onSelectOfficialThaiList,
                        onTurnOffList = onTurnOffList,
                        onRestartNumbering = onRestartNumbering,
                        onContinueNumbering = onContinueNumbering,
                        onIndent = onIndent,
                        onOutdent = onOutdent,
                        onApplyIndentPreset = onApplyIndentPreset,
                        onOpenTabsSheet = onOpenTabsSheet,
                    )
                }

                ParagraphHubTab.ALIGN_SPACING -> {
                    AlignAndSpacingTab(
                        align = align,
                        lineSpacing = lineSpacing,
                        spaceBeforePt = spaceBeforePt,
                        spaceAfterPt = spaceAfterPt,
                        keepNext = keepNext,
                        pageBreakBefore = pageBreakBefore,
                        onSelectAlign = onSelectAlign,
                        onSelectLineSpacing = onSelectLineSpacing,
                        onSetSpaceBefore = onSetSpaceBefore,
                        onSetSpaceAfter = onSetSpaceAfter,
                        onToggleKeepNext = onToggleKeepNext,
                        onTogglePageBreakBefore = onTogglePageBreakBefore,
                        onResetParagraph = onResetParagraph,
                        onFixThaiWordCompat = onFixThaiWordCompat,
                    )
                }
            }
        }
    }
}

@Composable
private fun ParaHubTabPill(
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
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(5.dp))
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
private fun ListsAndIndentTab(
    isBulleted: Boolean,
    isNumbered: Boolean,
    onToggleBullets: () -> Unit,
    onSelectBulletKind: (String) -> Unit,
    onSelectNumberingKind: (String) -> Unit,
    onSelectMultilevelKind: (String) -> Unit,
    onSelectOfficialThaiList: (style: String, digits: String) -> Unit,
    onTurnOffList: () -> Unit,
    onRestartNumbering: () -> Unit,
    onContinueNumbering: () -> Unit,
    onIndent: () -> Unit,
    onOutdent: () -> Unit,
    onApplyIndentPreset: (leftPt: Float, rightPt: Float, firstLinePt: Float) -> Unit,
    onOpenTabsSheet: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary

    // Indent / Outdent prominent controls
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "การเยื้องย่อหน้า (ชิดเข้า / ชิดออก)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clickable(onClick = onOutdent),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.AutoMirrored.Filled.FormatIndentDecrease, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ลดการเยื้อง (ชิดออก)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clickable(onClick = onIndent),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.AutoMirrored.Filled.FormatIndentIncrease, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("เพิ่มการเยื้อง (ชิดเข้า)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Quick Thai Indent Presets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            QuickChip("ชิดขอบ (0)") { onApplyIndentPreset(0f, 0f, 0f) }
            QuickChip("ย่อหน้าไทย 1.25 ซม.") { onApplyIndentPreset(0f, 0f, 1.25f * PT_PER_CM) }
            QuickChip("ย่อหน้าไทย 1.5 ซม.") { onApplyIndentPreset(0f, 0f, 1.5f * PT_PER_CM) }
            QuickChip("เยื้องแขวน 1.25 ซม.") { onApplyIndentPreset(1.25f * PT_PER_CM, 0f, -1.25f * PT_PER_CM) }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Bullets section
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("หัวข้อย่อย (Bullets)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            if (isBulleted || isNumbered) {
                TextButton(onClick = onTurnOffList) {
                    Text("ปิดรายการ", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val bullets = listOf(
                "bullet" to "• กลมทึบ",
                "◦" to "◦ โปร่ง",
                "▪" to "▪ เหลี่ยม",
                "–" to "– ขีด",
                "✓" to "✓ ถูก",
                "➤" to "➤ ลูกศร",
            )
            for ((kind, label) in bullets) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isBulleted && kind == "bullet") KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clickable {
                            if (kind == "bullet") onToggleBullets() else onSelectBulletKind(kind)
                        },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isBulleted && kind == "bullet") Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Numbering & Multilevel lists
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("เลขลำดับและหัวข้อหลายระดับ (Numbering)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        val numOptions = listOf(
            "numbered" to "1. 2. 3.",
            "numberedParen" to "1) 2) 3)",
            "thaiNumbers" to "๑. ๒. ๓.",
            "thaiLetters" to "ก. ข. ค.",
            "thaiCounting" to "หนึ่ง สอง",
            "lowerLetter" to "a) b) c)",
            "upperLetter" to "A. B. C.",
            "lowerRoman" to "i. ii. iii.",
        )
        val numRows = numOptions.chunked(4)
        for (row in numRows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for ((kind, label) in row) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isNumbered && kind == "numbered") accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = if (isNumbered && kind == "numbered") BorderStroke(1.2.dp, accent) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clickable { onSelectNumberingKind(kind) },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }
                }
                if (row.size < 4) {
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        // Multilevel Thai & Standard
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clickable { onSelectMultilevelKind("legal") },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("1.1.1 หลายระดับ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clickable { onSelectMultilevelKind("thaiLegal") },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("๑.๑.๑ หลายระดับไทย", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Thai Official Document Level Styles (KhianKrub 0.27.1 list.levelStyle)
        var officialUseThaiDigits by remember { mutableStateOf(true) }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "ลำดับเลขหนังสือราชการไทย",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = KhianKrubColors.BandNavy,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (officialUseThaiDigits) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { officialUseThaiDigits = true },
                ) {
                    Text(
                        text = "เลขไทย ๑.๑",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (officialUseThaiDigits) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (officialUseThaiDigits) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (!officialUseThaiDigits) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { officialUseThaiDigits = false },
                ) {
                    Text(
                        text = "อารบิก 1.1",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (!officialUseThaiDigits) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (!officialUseThaiDigits) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
        val officialDigits = if (officialUseThaiDigits) "thai" else "arabic"
        val officialStyles = listOf(
            "joined" to if (officialUseThaiDigits) "๑.๑.๑ ต่อเนื่อง" else "1.1.1 ต่อเนื่อง",
            "parenDecimal" to if (officialUseThaiDigits) "(๑) (๒)" else "(1) (2)",
            "parenThaiLetters" to "(ก) (ข)",
            "thaiLetterDot" to "ก. ข.",
            "thaiLetterParen" to "ก) ข)",
            "decimalDot" to if (officialUseThaiDigits) "๑. ๒." else "1. 2.",
        )
        for (row in officialStyles.chunked(3)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for ((styleKey, label) in row) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clickable { onSelectOfficialThaiList(styleKey, officialDigits) },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (isNumbered) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onRestartNumbering, modifier = Modifier.weight(1f)) {
                    Text("เริ่มนับ 1 ใหม่", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = onContinueNumbering, modifier = Modifier.weight(1f)) {
                    Text("นับต่อจากเดิม", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }

    // Link to detailed Tabs & Indents sheet
    OutlinedButton(
        onClick = onOpenTabsSheet,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("ตั้งค่าแท็บ (Tab Stops) และระยะเยื้องละเอียด…", style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun AlignAndSpacingTab(
    align: String,
    lineSpacing: Float,
    spaceBeforePt: Float,
    spaceAfterPt: Float,
    keepNext: Boolean,
    pageBreakBefore: Boolean,
    onSelectAlign: (alignKey: String, cmd: String) -> Unit,
    onSelectLineSpacing: (Float) -> Unit,
    onSetSpaceBefore: (Float) -> Unit,
    onSetSpaceAfter: (Float) -> Unit,
    onToggleKeepNext: (Boolean) -> Unit,
    onTogglePageBreakBefore: (Boolean) -> Unit,
    onResetParagraph: () -> Unit,
    onFixThaiWordCompat: () -> Unit,
) {
    // Alignment
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("การจัดแนวย่อหน้า (Alignment)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AlignTile(Icons.AutoMirrored.Filled.FormatAlignLeft, "ซ้าย", align == "left", Modifier.weight(1f)) {
                onSelectAlign("left", "para.alignLeft")
            }
            AlignTile(Icons.Default.FormatAlignCenter, "กลาง", align == "center", Modifier.weight(1f)) {
                onSelectAlign("center", "para.alignCenter")
            }
            AlignTile(Icons.AutoMirrored.Filled.FormatAlignRight, "ขวา", align == "right", Modifier.weight(1f)) {
                onSelectAlign("right", "para.alignRight")
            }
            AlignTile(Icons.Default.FormatAlignJustify, "ชิดขอบ", align == "justify", Modifier.weight(1f)) {
                onSelectAlign("justify", "para.justify")
            }
        }
        val isThaiDist = align == "thaiDistribute" || align == "distribute"
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isThaiDist) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clickable { onSelectAlign("thaiDistribute", "para.thaiDistribute") },
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    Icons.Default.FormatAlignJustify,
                    contentDescription = null,
                    tint = if (isThaiDist) KhianKrubColors.BandGold else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "กระจายแบบไทย (Thai Distributed — แนะนำสำหรับเอกสารไทย)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isThaiDist) FontWeight.Bold else FontWeight.Medium,
                    color = if (isThaiDist) Color.White else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Line spacing
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("ระยะห่างระหว่างบรรทัด (Line Spacing)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        val presets = listOf(1.0f to "1.0", 1.15f to "1.15", 1.25f to "1.25", 1.5f to "1.5", 2.0f to "2.0")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for ((value, label) in presets) {
                val active = abs(lineSpacing - value) < 0.04f
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clickable { onSelectLineSpacing(value) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${label}×",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Space Before & After paragraph
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("ระยะห่างก่อน / หลังย่อหน้า (Paragraph Spacing)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        ParaSpaceStepperRow(
            label = "ก่อนย่อหน้า",
            valuePt = spaceBeforePt,
            presets = listOf(0f, 6f, 12f, 18f),
            onChange = onSetSpaceBefore,
        )
        ParaSpaceStepperRow(
            label = "หลังย่อหน้า",
            valuePt = spaceAfterPt,
            presets = listOf(0f, 6f, 8f, 12f),
            onChange = onSetSpaceAfter,
        )
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Page break flow controls
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("ติดกับย่อหน้าถัดไป (Keep with Next)", style = MaterialTheme.typography.bodySmall)
            Switch(checked = keepNext, onCheckedChange = onToggleKeepNext)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("ขึ้นหน้าใหม่ก่อนย่อหน้านี้ (Page Break Before)", style = MaterialTheme.typography.bodySmall)
            Switch(checked = pageBreakBefore, onCheckedChange = onTogglePageBreakBefore)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(onClick = onResetParagraph, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("รีเซ็ตย่อหน้า", style = MaterialTheme.typography.labelSmall)
        }
        OutlinedButton(onClick = onFixThaiWordCompat, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.FormatAlignJustify, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("ปรับไทย Word", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun AlignTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) KhianKrubColors.BandGold else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(17.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ParaSpaceStepperRow(
    label: String,
    valuePt: Float,
    presets: List<Float>,
    onChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(76.dp),
        )
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .size(30.dp)
                .clickable { onChange((valuePt - 2f).coerceAtLeast(0f)) },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Remove, contentDescription = "ลด", modifier = Modifier.size(16.dp))
            }
        }
        Text(
            text = "${valuePt.roundToInt()} pt",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(42.dp),
        )
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .size(30.dp)
                .clickable { onChange((valuePt + 2f).coerceAtMost(144f)) },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Add, contentDescription = "เพิ่ม", modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.width(2.dp))
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (p in presets) {
                val active = abs(valuePt - p) < 0.5f
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = if (active) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clickable { onChange(p) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${p.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickChip(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .height(32.dp)
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
        }
    }
}
