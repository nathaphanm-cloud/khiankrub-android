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
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.BrandingWatermark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.khiankrub.android.DocumentStorage

internal enum class ThaiDocToolsTab {
    STAMPS,
    WATERMARK_MARKS,
    QR_AND_FILE,
}

private data class OfficialStampItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val defaultPlace: String,
)

private val OFFICIAL_THAI_STAMPS: List<OfficialStampItem> = listOf(
    OfficialStampItem("receive", "ตราประทับรับหนังสือ", "เลขรับ / วันที่ / เวลา", "topRight"),
    OfficialStampItem("receiveRoute", "ตรารับ + กลุ่มงาน", "4 กลุ่มงานพร้อมช่องเลือก", "topRight"),
    OfficialStampItem("draft", "ร่าง / พิมพ์ / ทาน", "ชิดซ้ายพร้อมเส้นจุดไข่ปลา", "bottomLeft"),
    OfficialStampItem("draftRight", "ร่าง / พิมพ์ / ทาน (ขวา)", "จัดแนวขวาตามแบบหนังสือ", "bottomLeft"),
    OfficialStampItem("draftCenter", "ร่าง / พิมพ์ / ทาน (กลาง)", "จัดแนวกึ่งกลางกรอบ", "bottomLeft"),
    OfficialStampItem("typeCheck", "พิมพ์ / ทาน / ตรวจ", "สำหรับงานตรวจทานต้นฉบับ", "bottomLeft"),
    OfficialStampItem("assign", "มอบพิจารณาดำเนินการ", "ช่องเลือกกลุ่มงานและรอง ผอ.", "bottomRight"),
    OfficialStampItem("toDirector", "เสนอผู้อำนวยการ", "เรียน ผอ. พร้อมช่องลงนาม", "bottomRight"),
    OfficialStampItem("order", "ข้อสั่งการผู้อำนวยการ", "ทราบ / แจ้ง / ดำเนินการ / มอบ", "bottomRight"),
    OfficialStampItem("trueCopy", "สำเนาถูกต้อง", "กรอบรับรองสำเนาพร้อมลงชื่อ", "bottomRight"),
)

/**
 * Unified Thai Official Document Tools Hub (`เครื่องมือเอกสารไทย`):
 * - Tab 1: Official Thai Stamps (10 built-in stamps from KhianKrub 0.27.1)
 * - Tab 2: Text Watermarks & Thai Official Secrecy/Urgency Marks (ชั้นความลับ/ชั้นความเร็ว)
 * - Tab 3: QR Code generator & Insert Text from File (.docx/.txt/.md/.rtf/.odt)
 */
@Composable
internal fun ThaiDocumentToolsSheet(
    initialTab: ThaiDocToolsTab = ThaiDocToolsTab.STAMPS,
    onInsertStamp: (id: String, place: String, ink: String, unit: String) -> Unit,
    onSetWatermark: (text: String, diagonal: Boolean, semitransparent: Boolean) -> Unit,
    onRemoveWatermark: () -> Unit,
    onSetOfficialMarks: (secrecy: String?, urgency: String?) -> Unit,
    onInsertQrCode: (text: String, sizePt: Float, caption: Boolean) -> Unit,
    onInsertTextFromFile: () -> Unit,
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
                    text = "เครื่องมือเอกสารไทย",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "ตรายางราชการ · ลายน้ำ · ชั้นความลับ · QR Code · แทรกเนื้อหาจากไฟล์",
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
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThaiToolsTabPill(
                    label = "ตรายาง",
                    icon = Icons.Default.Approval,
                    selected = activeTab == ThaiDocToolsTab.STAMPS,
                    onClick = { activeTab = ThaiDocToolsTab.STAMPS },
                    modifier = Modifier.weight(1f),
                )
                ThaiToolsTabPill(
                    label = "ลายน้ำ/ลับ",
                    icon = Icons.Default.BrandingWatermark,
                    selected = activeTab == ThaiDocToolsTab.WATERMARK_MARKS,
                    onClick = { activeTab = ThaiDocToolsTab.WATERMARK_MARKS },
                    modifier = Modifier.weight(1f),
                )
                ThaiToolsTabPill(
                    label = "QR/ไฟล์",
                    icon = Icons.Default.QrCode2,
                    selected = activeTab == ThaiDocToolsTab.QR_AND_FILE,
                    onClick = { activeTab = ThaiDocToolsTab.QR_AND_FILE },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (activeTab) {
                ThaiDocToolsTab.STAMPS -> StampsTab(onInsertStamp = onInsertStamp)
                ThaiDocToolsTab.WATERMARK_MARKS -> WatermarkAndMarksTab(
                    onSetWatermark = onSetWatermark,
                    onRemoveWatermark = onRemoveWatermark,
                    onSetOfficialMarks = onSetOfficialMarks,
                )
                ThaiDocToolsTab.QR_AND_FILE -> QrAndFileTab(
                    onInsertQrCode = onInsertQrCode,
                    onInsertTextFromFile = onInsertTextFromFile,
                )
            }
        }
    }
}

@Composable
private fun ThaiToolsTabPill(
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
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StampsTab(
    onInsertStamp: (id: String, place: String, ink: String, unit: String) -> Unit,
) {
    val context = LocalContext.current
    var unitName by remember { mutableStateOf(DocumentStorage.getStampUnitName(context)) }
    var ink by remember { mutableStateOf("blue") }
    var placeMode by remember { mutableStateOf("auto") }

    OutlinedTextField(
        value = unitName,
        onValueChange = {
            unitName = it
            DocumentStorage.setStampUnitName(context, it)
        },
        label = { Text("ชื่อหน่วยงานบนตราประทับ (เว้นว่างได้)") },
        placeholder = { Text("เช่น สำนักงานอธิการบดี หรือ โรงเรียน...") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    // Ink color selector
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("สีหมึก:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        val inks = listOf(
            Triple("blue", "น้ำเงิน", Color(0xFF1D4ED8)),
            Triple("red", "แดง", Color(0xFFB91C1C)),
            Triple("black", "ดำ", Color(0xFF1F2937)),
        )
        for ((key, label, swatch) in inks) {
            val active = ink == key
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (active) swatch else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clickable { ink = key },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }

    // Placement selector
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("ตำแหน่งวางตราประทับ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val places = listOf(
                "auto" to "ตามแบบ",
                "topRight" to "ขวาบน",
                "bottomLeft" to "ซ้ายล่าง",
                "bottomRight" to "ขวาล่าง",
            )
            for ((key, label) in places) {
                val active = placeMode == key
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clickable { placeMode = key },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // 2-column grid of all 10 official stamps
    Text(
        text = "เลือกตราประทับราชการ (แตะเพื่อแทรกลงหน้าปัจจุบัน)",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
    )
    val rows = OFFICIAL_THAI_STAMPS.chunked(2)
    for (row in rows) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (stamp in row) {
                val effectivePlace = if (placeMode == "auto") stamp.defaultPlace else placeMode
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onInsertStamp(stamp.id, effectivePlace, ink, unitName.trim()) },
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                        Text(
                            text = stamp.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stamp.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (row.size < 2) {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun WatermarkAndMarksTab(
    onSetWatermark: (text: String, diagonal: Boolean, semitransparent: Boolean) -> Unit,
    onRemoveWatermark: () -> Unit,
    onSetOfficialMarks: (secrecy: String?, urgency: String?) -> Unit,
) {
    var watermarkText by remember { mutableStateOf("ร่าง") }
    var diagonal by remember { mutableStateOf(true) }
    var semitransparent by remember { mutableStateOf(true) }
    var selectedSecrecy by remember { mutableStateOf("") }
    var selectedUrgency by remember { mutableStateOf("") }

    // Section 1: Text Watermark
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "ลายน้ำข้อความ (Watermark)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        val presets = listOf("ร่าง", "สำเนา", "ลับ", "ตัวอย่าง", "ห้ามเผยแพร่")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (preset in presets) {
                val active = watermarkText == preset
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .height(32.dp)
                        .clickable { watermarkText = preset },
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = watermarkText,
            onValueChange = { watermarkText = it },
            label = { Text("ข้อความลายน้ำ") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("วางแนวทแยง (Diagonal)", style = MaterialTheme.typography.bodySmall)
            Switch(checked = diagonal, onCheckedChange = { diagonal = it })
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("กึ่งโปร่งใส (Semitransparent)", style = MaterialTheme.typography.bodySmall)
            Switch(checked = semitransparent, onCheckedChange = { semitransparent = it })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    val clean = watermarkText.trim()
                    if (clean.isNotEmpty()) {
                        onSetWatermark(clean, diagonal, semitransparent)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KhianKrubColors.BandNavy),
                modifier = Modifier.weight(1f),
            ) {
                Text("ใส่ลายน้ำ", color = Color.White, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onRemoveWatermark,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("ลบลายน้ำ")
            }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Section 2: Official Thai Secrecy & Urgency Marks
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFFB91C1C), modifier = Modifier.size(18.dp))
            Text(
                text = "ชั้นความลับและชั้นความเร็ว (หนังสือราชการ)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = "ประทับตัวอักษรสีแดงทุกหน้าตามระเบียบสำนักนายกรัฐมนตรีว่าด้วยงานสารบรรณ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text("ชั้นความลับ (กลางบน-กลางล่าง)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val secrecyLevels = listOf("" to "ไม่มี", "ลับ" to "ลับ", "ลับมาก" to "ลับมาก", "ลับที่สุด" to "ลับที่สุด")
            for ((key, label) in secrecyLevels) {
                val active = selectedSecrecy == key
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active && key.isNotEmpty()) Color(0xFFB91C1C)
                    else if (active) KhianKrubColors.BandNavy
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable {
                            selectedSecrecy = key
                            onSetOfficialMarks(key, null)
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Text("ชั้นความเร็ว (มุมซ้ายบน)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val urgencyLevels = listOf("" to "ไม่มี", "ด่วน" to "ด่วน", "ด่วนมาก" to "ด่วนมาก", "ด่วนที่สุด" to "ด่วนที่สุด")
            for ((key, label) in urgencyLevels) {
                val active = selectedUrgency == key
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active && key.isNotEmpty()) Color(0xFFB91C1C)
                    else if (active) KhianKrubColors.BandNavy
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable {
                            selectedUrgency = key
                            onSetOfficialMarks(null, key)
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QrAndFileTab(
    onInsertQrCode: (text: String, sizePt: Float, caption: Boolean) -> Unit,
    onInsertTextFromFile: () -> Unit,
) {
    var qrContent by remember { mutableStateOf("") }
    var qrSizePt by remember { mutableFloatStateOf(4.0f * PT_PER_CM) }
    var showCaption by remember { mutableStateOf(true) }

    // Section 1: QR Code
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "สร้างและแทรก QR Code",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        OutlinedTextField(
            value = qrContent,
            onValueChange = { qrContent = it },
            label = { Text("ลิงก์เว็บไซต์หรือข้อความ") },
            placeholder = { Text("https://example.com หรือข้อความใดก็ได้") },
            singleLine = false,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("ขนาด:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            val sizes = listOf(
                (2.5f * PT_PER_CM) to "2.5 ซม.",
                (4.0f * PT_PER_CM) to "4 ซม.",
                (6.0f * PT_PER_CM) to "6 ซม.",
            )
            for ((pt, label) in sizes) {
                val active = kotlin.math.abs(qrSizePt - pt) < 2f
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable { qrSizePt = pt },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("แสดงข้อความใต้ภาพ QR Code", style = MaterialTheme.typography.bodySmall)
            Switch(checked = showCaption, onCheckedChange = { showCaption = it })
        }

        Button(
            onClick = {
                val clean = qrContent.trim()
                if (clean.isNotEmpty()) {
                    onInsertQrCode(clean, qrSizePt, showCaption)
                }
            },
            enabled = qrContent.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = KhianKrubColors.BandNavy),
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
        ) {
            Icon(Icons.Default.QrCode2, contentDescription = null, tint = KhianKrubColors.BandGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("แทรก QR Code ลงเอกสาร", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Section 2: Insert Text from File
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "แทรกเนื้อหาจากไฟล์อื่น (Insert Text from File)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "นำเข้าข้อความและย่อหน้าจากไฟล์ .docx, .txt, .md, .rtf หรือ .odt มาต่อ ณ ตำแหน่งเคอร์เซอร์ปัจจุบัน",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = onInsertTextFromFile,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
        ) {
            Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("เลือกไฟล์เพื่อแทรกเนื้อหา…", fontWeight = FontWeight.SemiBold)
        }
    }
}
