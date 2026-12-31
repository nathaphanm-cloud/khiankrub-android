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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BorderAll
import androidx.compose.material.icons.filled.CallMerge
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FormatColorReset
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.khiankrub_ffi.TableState
import java.util.Locale

internal enum class TableHubTab {
    INSERT,
    ROWS_CELLS,
    LAYOUT_SIZE,
    DESIGN_BORDERS,
}

internal data class TableStylePreset(
    val id: String,
    val thaiLabel: String,
    val headerBg: Color,
    val bandBg: Color,
    val borderColor: Color,
)

internal val TABLE_STYLE_PRESETS: List<TableStylePreset> = listOf(
    TableStylePreset("TableGrid", "กรอบมาตรฐาน", Color(0xFFF9FAFB), Color.White, Color(0xFF4B5563)),
    TableStylePreset("PlainTable1", "เรียบสลับเทา", Color(0xFFE5E7EB), Color(0xFFF3F4F6), Color(0xFFBFBFBF)),
    TableStylePreset("GridTable1Light", "เส้นกรอบบาง", Color(0xFFF9FAFB), Color.White, Color(0xFF999999)),
    TableStylePreset("GridTable4AccentBlue", "หัวสีน้ำเงิน", Color(0xFF156082), Color(0xFFC1E4F5), Color(0xFF84C3DF)),
    TableStylePreset("GridTable4AccentGreen", "หัวสีเขียว", Color(0xFF196B24), Color(0xFFC1F0C8), Color(0xFF8DD798)),
    TableStylePreset("GridTable4AccentOrange", "หัวสีส้ม", Color(0xFFE97132), Color(0xFFFBE2D5), Color(0xFFF2B694)),
    TableStylePreset("GridTable4AccentPurple", "หัวสีม่วง", Color(0xFF712E8D), Color(0xFFE5D2EE), Color(0xFFC69ED9)),
    TableStylePreset("ListTable3AccentBlue", "รายการน้ำเงิน", Color(0xFF156082), Color.White, Color(0xFF156082)),
)

internal val TABLE_CELL_SHADING_SWATCHES: List<Pair<String, Pair<String, Color>>> = listOf(
    "F3F4F6" to ("เทาอ่อน" to Color(0xFFF3F4F6)),
    "E5E7EB" to ("เทา" to Color(0xFFE5E7EB)),
    "DBEAFE" to ("ฟ้าอ่อน" to Color(0xFFDBEAFE)),
    "1E3A8A" to ("กรมท่า" to Color(0xFF1E3A8A)),
    "DCFCE7" to ("เขียวอ่อน" to Color(0xFFDCFCE7)),
    "166534" to ("เขียวเข้ม" to Color(0xFF166534)),
    "FEF9C3" to ("เหลืองอ่อน" to Color(0xFFFEF9C3)),
    "FFEDD5" to ("ส้มอ่อน" to Color(0xFFFFEDD5)),
    "FEE2E2" to ("แดงอ่อน" to Color(0xFFFEE2E2)),
    "F3E8FF" to ("ม่วงอ่อน" to Color(0xFFF3E8FF)),
    "FCE7F3" to ("ชมพูอ่อน" to Color(0xFFFCE7F3)),
    "FEF3C7" to ("ครีมทอง" to Color(0xFFFEF3C7)),
)

/**
 * Unified Table Hub bottom sheet (`ตาราง`).
 * - Outside a table: opens directly to the visual Insert Table grid, quick tables & convert text to table.
 * - Inside a table: opens contextually to 3 tabs (`แถว & เซลล์` | `จัดวาง & ขนาด` | `ดีไซน์ & เส้นขอบ`)
 *   plus a 1-tap switcher to insert a nested table.
 */
@Composable
internal fun TableToolsSheet(
    table: TableState,
    paraAlign: String,
    hasSelection: Boolean,
    useCm: Boolean,
    onInsertTable: (rows: Int, cols: Int, styleId: String) -> Unit,
    onInsertQuickTable: (kind: String) -> Unit,
    onConvertTextToTable: (separator: String) -> Unit,
    onInsertRowAbove: () -> Unit,
    onInsertRowBelow: () -> Unit,
    onInsertColLeft: () -> Unit,
    onInsertColRight: () -> Unit,
    onDeleteRow: () -> Unit,
    onDeleteCol: () -> Unit,
    onDeleteTable: () -> Unit,
    onSelectCell: () -> Unit,
    onSelectRow: () -> Unit,
    onSelectCol: () -> Unit,
    onSelectTable: () -> Unit,
    onMergeCells: () -> Unit,
    onSplitCell: (columns: Int) -> Unit,
    onSplitTable: () -> Unit,
    onCellAlign: (value: String) -> Unit,
    onTextDirection: (value: String) -> Unit,
    onTableAlign: (align: String) -> Unit,
    onAutoFit: (mode: String) -> Unit,
    onDistributeCols: () -> Unit,
    onDistributeRows: () -> Unit,
    onSetColumnWidthPt: (widthPt: Float) -> Unit,
    onSetCellMargins: (topPt: Float, leftPt: Float, bottomPt: Float, rightPt: Float) -> Unit,
    onToggleRepeatHeader: (Boolean) -> Unit,
    onSortTable: (descending: Boolean) -> Unit,
    onConvertTableToText: () -> Unit,
    onApplyTableStyle: (styleId: String) -> Unit,
    onToggleLookOption: (key: String, value: Boolean) -> Unit,
    onSetCellShading: (hexOrNull: String?) -> Unit,
    onApplyBorders: (kind: String, widthPt: Float, scope: String) -> Unit,
    onClose: () -> Unit,
) {
    var activeTab by remember(table.inTable) {
        mutableStateOf(if (table.inTable) TableHubTab.ROWS_CELLS else TableHubTab.INSERT)
    }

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
                    text = if (table.inTable) "เครื่องมือตาราง" else "แทรกตาราง",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                val subtitle = if (table.inTable) {
                    val selPart = if (table.selectedCells > 1u) " · เลือก ${table.selectedCells} เซลล์" else ""
                    "แถว ${table.rowIndex + 1u}/${table.rowCount} · คอลัมน์ ${table.colIndex + 1u}/${table.colCount}$selPart"
                } else {
                    "แตะเลือกขนาดตารางหรือใช้ตารางสำเร็จรูป"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (table.inTable) {
                    TextButton(
                        onClick = {
                            activeTab = if (activeTab == TableHubTab.INSERT) TableHubTab.ROWS_CELLS else TableHubTab.INSERT
                        },
                    ) {
                        Text(
                            text = if (activeTab == TableHubTab.INSERT) "กลับแก้ไข" else "+ ตารางซ้อน",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "ปิด", modifier = Modifier.size(18.dp))
                }
            }
        }

        if (table.inTable && activeTab != TableHubTab.INSERT) {
            Spacer(Modifier.height(8.dp))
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
                    TableTabPill(
                        label = "แถว & เซลล์",
                        icon = Icons.Default.TableChart,
                        selected = activeTab == TableHubTab.ROWS_CELLS,
                        onClick = { activeTab = TableHubTab.ROWS_CELLS },
                        modifier = Modifier.weight(1f),
                    )
                    TableTabPill(
                        label = "จัดวาง & ขนาด",
                        icon = Icons.Default.ViewColumn,
                        selected = activeTab == TableHubTab.LAYOUT_SIZE,
                        onClick = { activeTab = TableHubTab.LAYOUT_SIZE },
                        modifier = Modifier.weight(1f),
                    )
                    TableTabPill(
                        label = "ดีไซน์ & ขอบ",
                        icon = Icons.Default.Palette,
                        selected = activeTab == TableHubTab.DESIGN_BORDERS,
                        onClick = { activeTab = TableHubTab.DESIGN_BORDERS },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 390.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (activeTab) {
                TableHubTab.INSERT -> InsertTableSection(
                    hasSelection = hasSelection,
                    isNested = table.inTable,
                    onInsertTable = onInsertTable,
                    onInsertQuickTable = onInsertQuickTable,
                    onConvertTextToTable = onConvertTextToTable,
                )

                TableHubTab.ROWS_CELLS -> TableRowsCellsTab(
                    table = table,
                    onInsertRowAbove = onInsertRowAbove,
                    onInsertRowBelow = onInsertRowBelow,
                    onInsertColLeft = onInsertColLeft,
                    onInsertColRight = onInsertColRight,
                    onSelectCell = onSelectCell,
                    onSelectRow = onSelectRow,
                    onSelectCol = onSelectCol,
                    onSelectTable = onSelectTable,
                    onMergeCells = onMergeCells,
                    onSplitCell = onSplitCell,
                    onSplitTable = onSplitTable,
                    onDeleteRow = onDeleteRow,
                    onDeleteCol = onDeleteCol,
                    onDeleteTable = onDeleteTable,
                )

                TableHubTab.LAYOUT_SIZE -> TableLayoutSizeTab(
                    table = table,
                    paraAlign = paraAlign,
                    useCm = useCm,
                    onCellAlign = onCellAlign,
                    onTextDirection = onTextDirection,
                    onTableAlign = onTableAlign,
                    onAutoFit = onAutoFit,
                    onDistributeCols = onDistributeCols,
                    onDistributeRows = onDistributeRows,
                    onSetColumnWidthPt = onSetColumnWidthPt,
                    onSetCellMargins = onSetCellMargins,
                    onToggleRepeatHeader = onToggleRepeatHeader,
                    onSortTable = onSortTable,
                    onConvertTableToText = onConvertTableToText,
                )

                TableHubTab.DESIGN_BORDERS -> TableDesignBordersTab(
                    table = table,
                    onApplyTableStyle = onApplyTableStyle,
                    onToggleLookOption = onToggleLookOption,
                    onSetCellShading = onSetCellShading,
                    onApplyBorders = onApplyBorders,
                )
            }
        }
    }
}

@Composable
private fun TableTabPill(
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
private fun InsertTableSection(
    hasSelection: Boolean,
    isNested: Boolean,
    onInsertTable: (rows: Int, cols: Int, styleId: String) -> Unit,
    onInsertQuickTable: (kind: String) -> Unit,
    onConvertTextToTable: (separator: String) -> Unit,
) {
    var rows by remember { mutableIntStateOf(3) }
    var cols by remember { mutableIntStateOf(3) }
    var chosenStyle by remember { mutableStateOf("TableGrid") }
    val accent = MaterialTheme.colorScheme.primary

    // Visual 6x6 interactive tap grid
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (isNested) "แทรกตารางซ้อนในเซลล์" else "เลือกขนาดตาราง (แตะที่ช่องตาราง)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "$rows แถว × $cols คอลัมน์",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                for (r in 1..6) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        for (c in 1..6) {
                            val active = r <= rows && c <= cols
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (active) KhianKrubColors.BandNavy.copy(alpha = if (r == 1) 0.92f else 0.28f)
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(4.dp),
                                    )
                                    .clickable {
                                        rows = r
                                        cols = c
                                    },
                            )
                        }
                    }
                }
            }
        }

        // Fine steppers for custom rows / columns (up to 30 x 12)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DimStepper("แถว", rows, 1, 30, Modifier.weight(1f)) { rows = it }
            DimStepper("คอลัมน์", cols, 1, 12, Modifier.weight(1f)) { cols = it }
        }

        // Initial style strip
        Text("สไตล์เริ่มต้น", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (preset in TABLE_STYLE_PRESETS.take(6)) {
                val sel = chosenStyle == preset.id
                TableStyleMiniCard(
                    preset = preset,
                    selected = sel,
                    onClick = { chosenStyle = preset.id },
                    modifier = Modifier.width(86.dp),
                )
            }
        }

        Button(
            onClick = { onInsertTable(rows, cols, chosenStyle) },
            colors = ButtonDefaults.buttonColors(containerColor = KhianKrubColors.BandNavy),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
        ) {
            Icon(Icons.Default.GridOn, contentDescription = null, tint = KhianKrubColors.BandGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "แทรกตาราง $rows × $cols",
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }

    if (!isNested) {
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ตารางสำเร็จรูป (Quick Tables)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TableActionChip("ตารางข้อมูล", Modifier.weight(1f)) { onInsertQuickTable("tabular") }
                TableActionChip("เมทริกซ์", Modifier.weight(1f)) { onInsertQuickTable("matrix") }
                TableActionChip("ปฏิทิน", Modifier.weight(1f)) { onInsertQuickTable("calendar") }
            }
            if (hasSelection) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedButton(
                        onClick = { onConvertTextToTable("tab") },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("แปลงข้อความเป็นตาราง (Tab)", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onConvertTextToTable("comma") },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("แปลงเป็นตาราง (จุลภาค ,)", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun DimStepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    modifier: Modifier = Modifier,
    onChange: (Int) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onChange((value - 1).coerceAtLeast(min)) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Remove, contentDescription = "ลด", modifier = Modifier.size(16.dp))
                    }
                }
                Text("$value", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onChange((value + 1).coerceAtMost(max)) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Add, contentDescription = "เพิ่ม", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TableRowsCellsTab(
    table: TableState,
    onInsertRowAbove: () -> Unit,
    onInsertRowBelow: () -> Unit,
    onInsertColLeft: () -> Unit,
    onInsertColRight: () -> Unit,
    onSelectCell: () -> Unit,
    onSelectRow: () -> Unit,
    onSelectCol: () -> Unit,
    onSelectTable: () -> Unit,
    onMergeCells: () -> Unit,
    onSplitCell: (Int) -> Unit,
    onSplitTable: () -> Unit,
    onDeleteRow: () -> Unit,
    onDeleteCol: () -> Unit,
    onDeleteTable: () -> Unit,
) {
    // Insert rows / columns 2x2
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("แทรกแถว / คอลัมน์", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("↑ แทรกแถวด้านบน", Modifier.weight(1f), onClick = onInsertRowAbove)
            TableActionChip("↓ แทรกแถวด้านล่าง", Modifier.weight(1f), onClick = onInsertRowBelow)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("← แทรกคอลัมน์ซ้าย", Modifier.weight(1f), onClick = onInsertColLeft)
            TableActionChip("→ แทรกคอลัมน์ขวา", Modifier.weight(1f), onClick = onInsertColRight)
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Quick selection
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("เลือกอย่างรวดเร็ว (ใช้ก่อนผสาน/ระบายสี/ตีเส้น)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("เซลล์นี้", Modifier.weight(1f), onClick = onSelectCell)
            TableActionChip("ทั้งแถว", Modifier.weight(1f), onClick = onSelectRow)
            TableActionChip("ทั้งคอลัมน์", Modifier.weight(1f), onClick = onSelectCol)
            TableActionChip("ทั้งตาราง", Modifier.weight(1f), onClick = onSelectTable)
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Merge & Split
    val canMerge = table.selectedCells >= 2u
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("ผสานและแยกเซลล์ (Merge / Split)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (canMerge) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clickable(enabled = canMerge, onClick = onMergeCells),
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    Icons.Default.CallMerge,
                    contentDescription = null,
                    tint = if (canMerge) KhianKrubColors.BandGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (canMerge) "ผสานเซลล์ที่เลือก (${table.selectedCells} เซลล์)" else "ผสานเซลล์ (เลือก ≥2 เซลล์ หรือกด เลือกแถว/คอลัมน์ ก่อน)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (canMerge) FontWeight.Bold else FontWeight.Normal,
                    color = if (canMerge) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("แยกเซลล์เป็น 2", Modifier.weight(1f), icon = Icons.Default.CallSplit) { onSplitCell(2) }
            TableActionChip("แยกเซลล์เป็น 3", Modifier.weight(1f), icon = Icons.Default.CallSplit) { onSplitCell(3) }
            TableActionChip("แยกตาราง", Modifier.weight(1f), onClick = onSplitTable)
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Delete actions
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("ลบส่วนของตาราง", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DeleteTableChip("ลบแถว", Modifier.weight(1f), onDeleteRow)
            DeleteTableChip("ลบคอลัมน์", Modifier.weight(1f), onDeleteCol)
            DeleteTableChip("ลบทั้งตาราง", Modifier.weight(1f), onDeleteTable)
        }
    }
}

@Composable
private fun TableLayoutSizeTab(
    table: TableState,
    paraAlign: String,
    useCm: Boolean,
    onCellAlign: (String) -> Unit,
    onTextDirection: (String) -> Unit,
    onTableAlign: (String) -> Unit,
    onAutoFit: (String) -> Unit,
    onDistributeCols: () -> Unit,
    onDistributeRows: () -> Unit,
    onSetColumnWidthPt: (Float) -> Unit,
    onSetCellMargins: (topPt: Float, leftPt: Float, bottomPt: Float, rightPt: Float) -> Unit,
    onToggleRepeatHeader: (Boolean) -> Unit,
    onSortTable: (Boolean) -> Unit,
    onConvertTableToText: () -> Unit,
) {
    // 3x3 Cell Alignment Grid
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("จัดตำแหน่งข้อความในเซลล์ (9 ทิศทาง)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        val hNorm = when (paraAlign) {
            "center" -> "center"
            "right" -> "right"
            else -> "left"
        }
        val rows = listOf(
            listOf(Triple("topLeft", "บนซ้าย", "top" to "left"), Triple("topCenter", "บนกลาง", "top" to "center"), Triple("topRight", "บนขวา", "top" to "right")),
            listOf(Triple("centerLeft", "กลางซ้าย", "center" to "left"), Triple("center", "กึ่งกลาง", "center" to "center"), Triple("centerRight", "กลางขวา", "center" to "right")),
            listOf(Triple("bottomLeft", "ล่างซ้าย", "bottom" to "left"), Triple("bottomCenter", "ล่างกลาง", "bottom" to "center"), Triple("bottomRight", "ล่างขวา", "bottom" to "right")),
        )
        for (r in rows) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for ((cmdVal, label, vh) in r) {
                    val active = table.cellValign == vh.first && hNorm == vh.second
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clickable { onCellAlign(cmdVal) },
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
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Table alignment on page & text direction
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("ตำแหน่งตารางบนหน้ากระดาษ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableToggleChip("ชิดซ้าย", table.tableAlign == "left", Modifier.weight(1f)) { onTableAlign("left") }
            TableToggleChip("กึ่งกลาง", table.tableAlign == "center", Modifier.weight(1f)) { onTableAlign("center") }
            TableToggleChip("ชิดขวา", table.tableAlign == "right", Modifier.weight(1f)) { onTableAlign("right") }
        }
        Text("ทิศทางข้อความในเซลล์", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableToggleChip("แนวนอนปกติ", table.textDirection == "horizontal", Modifier.weight(1f)) { onTextDirection("horizontal") }
            TableToggleChip("แนวตั้งลง ↓", table.textDirection == "down", Modifier.weight(1f)) { onTextDirection("down") }
            TableToggleChip("แนวตั้งขึ้น ↑", table.textDirection == "up", Modifier.weight(1f)) { onTextDirection("up") }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // AutoFit, Distribute, Column width stepper
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("ขนาดเซลล์และจัดพอดี (AutoFit)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("พอดีเนื้อหา", Modifier.weight(1f)) { onAutoFit("contents") }
            TableActionChip("พอดีหน้ากระดาษ", Modifier.weight(1f)) { onAutoFit("window") }
            TableActionChip("กว้างคงที่", Modifier.weight(1f)) { onAutoFit("fixed") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("กระจายคอลัมน์เท่ากัน", Modifier.weight(1f), onClick = onDistributeCols)
            TableActionChip("กระจายแถวเท่ากัน", Modifier.weight(1f), onClick = onDistributeRows)
        }

        // Current column width stepper
        val unitScale = if (useCm) PT_PER_CM else PT_PER_INCH
        val stepPt = if (useCm) 0.5f * PT_PER_CM else 0.25f * PT_PER_INCH
        val unitLabel = if (useCm) "ซม." else "นิ้ว"
        val curW = table.colWidthPt.coerceAtLeast(18f)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("ความกว้างคอลัมน์นี้", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .size(30.dp)
                            .clickable { onSetColumnWidthPt((curW - stepPt).coerceAtLeast(18f)) },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Remove, contentDescription = "แคบลง", modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(
                        text = String.format(Locale.US, "%.2f %s", curW / unitScale, unitLabel),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .size(30.dp)
                            .clickable { onSetColumnWidthPt((curW + stepPt).coerceAtMost(720f)) },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "กว้างขึ้น", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Cell Margins (padding inside cells)
        Text("ระยะขอบภายในเซลล์ (Cell Margins)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("แคบ (2 pt)", Modifier.weight(1f)) { onSetCellMargins(2f, 2f, 2f, 2f) }
            TableActionChip("มาตรฐาน Word", Modifier.weight(1f)) { onSetCellMargins(0f, 5.4f, 0f, 5.4f) }
            TableActionChip("โปร่ง (4/8 pt)", Modifier.weight(1f)) { onSetCellMargins(4f, 8f, 4f, 8f) }
            TableActionChip("กว้าง (6/10 pt)", Modifier.weight(1f)) { onSetCellMargins(6f, 10f, 6f, 10f) }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Repeat header row & data utilities
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("ทำซ้ำแถวหัวตารางเมื่อขึ้นหน้าใหม่", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Text("Repeat Header Rows", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = table.repeatHeaderRow, onCheckedChange = onToggleRepeatHeader)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { onSortTable(false) }, modifier = Modifier.weight(1f)) {
                Text("เรียง ก→ฮ", style = MaterialTheme.typography.labelSmall)
            }
            OutlinedButton(onClick = { onSortTable(true) }, modifier = Modifier.weight(1f)) {
                Text("เรียง ฮ→ก", style = MaterialTheme.typography.labelSmall)
            }
            OutlinedButton(onClick = onConvertTableToText, modifier = Modifier.weight(1f)) {
                Text("แปลงเป็นข้อความ", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
}

@Composable
private fun TableDesignBordersTab(
    table: TableState,
    onApplyTableStyle: (String) -> Unit,
    onToggleLookOption: (key: String, value: Boolean) -> Unit,
    onSetCellShading: (String?) -> Unit,
    onApplyBorders: (kind: String, widthPt: Float, scope: String) -> Unit,
) {
    var borderScope by remember { mutableStateOf("table") }
    var borderWidth by remember { mutableFloatStateOf(0.5f) }

    // Built-in Table Styles gallery
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("สไตล์ตารางสำเร็จรูป (Table Styles)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        val rows = TABLE_STYLE_PRESETS.chunked(4)
        for (row in rows) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (preset in row) {
                    TableStyleMiniCard(
                        preset = preset,
                        selected = table.styleId.equals(preset.id, ignoreCase = true),
                        onClick = { onApplyTableStyle(preset.id) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    // Table look options (compact toggle pills)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("ตัวเลือกสไตล์ตาราง", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableToggleChip("แถวหัวตาราง", table.headerRow, Modifier.weight(1f)) {
                onToggleLookOption("headerRow", !table.headerRow)
            }
            TableToggleChip("แถบสลับสี", table.bandedRows, Modifier.weight(1f)) {
                onToggleLookOption("bandedRows", !table.bandedRows)
            }
            TableToggleChip("คอลัมน์แรก", table.firstColumn, Modifier.weight(1f)) {
                onToggleLookOption("firstColumn", !table.firstColumn)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableToggleChip("แถวผลรวม", table.totalRow, Modifier.weight(1f)) {
                onToggleLookOption("totalRow", !table.totalRow)
            }
            TableToggleChip("คอลัมน์สลับสี", table.bandedColumns, Modifier.weight(1f)) {
                onToggleLookOption("bandedColumns", !table.bandedColumns)
            }
            TableToggleChip("คอลัมน์สุดท้าย", table.lastColumn, Modifier.weight(1f)) {
                onToggleLookOption("lastColumn", !table.lastColumn)
            }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Cell Shading
    val curShading = table.cellShadingHex?.trim()?.removePrefix("#")?.uppercase()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("สีพื้นหลังเซลล์ (Shading)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = { onSetCellShading(null) }) {
                Icon(Icons.Default.FormatColorReset, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("ไม่มีสี", style = MaterialTheme.typography.labelSmall)
            }
        }
        val swatchRows = TABLE_CELL_SHADING_SWATCHES.chunked(6)
        for (row in swatchRows) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for ((hex, info) in row) {
                    val (label, color) = info
                    val selected = curShading == hex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSetCellShading(hex) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(color)
                                .border(
                                    width = if (selected) 2.2.dp else 1.dp,
                                    color = if (selected) KhianKrubColors.BandNavy else Color.Black.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(7.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = label,
                                    tint = contrastIconColor(color),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

    // Borders with scope & line weight
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Default.BorderAll, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Text("เส้นขอบตาราง (Borders)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SmallScopePill("ทั้งตาราง", borderScope == "table") { borderScope = "table" }
                SmallScopePill("เฉพาะเซลล์", borderScope == "selection") { borderScope = "selection" }
            }
        }

        // Line width selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("ความหนาเส้น:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            for (w in listOf(0.5f, 1.0f, 1.5f, 2.25f)) {
                SmallScopePill("$w pt", borderWidth == w) { borderWidth = w }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("เส้นขอบทั้งหมด", Modifier.weight(1f)) { onApplyBorders("all", borderWidth, borderScope) }
            TableActionChip("กรอบนอก", Modifier.weight(1f)) { onApplyBorders("outside", borderWidth, borderScope) }
            TableActionChip("เส้นด้านใน", Modifier.weight(1f)) { onApplyBorders("inside", borderWidth, borderScope) }
            TableActionChip("ไม่มีเส้น", Modifier.weight(1f)) { onApplyBorders("none", borderWidth, borderScope) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("เส้นบน", Modifier.weight(1f)) { onApplyBorders("top", borderWidth, borderScope) }
            TableActionChip("เส้นล่าง", Modifier.weight(1f)) { onApplyBorders("bottom", borderWidth, borderScope) }
            TableActionChip("เส้นซ้าย", Modifier.weight(1f)) { onApplyBorders("left", borderWidth, borderScope) }
            TableActionChip("เส้นขวา", Modifier.weight(1f)) { onApplyBorders("right", borderWidth, borderScope) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TableActionChip("เส้นแนวนอนด้านใน", Modifier.weight(1f)) { onApplyBorders("insideH", borderWidth, borderScope) }
            TableActionChip("เส้นแนวตั้งด้านใน", Modifier.weight(1f)) { onApplyBorders("insideV", borderWidth, borderScope) }
        }
    }
}

@Composable
private fun TableStyleMiniCard(
    preset: TableStylePreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
        ),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // 3-row mini preview icon of the table style
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .border(0.8.dp, preset.borderColor, RoundedCornerShape(4.dp)),
            ) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f).background(preset.headerBg))
                Box(modifier = Modifier.fillMaxWidth().weight(1f).background(preset.bandBg))
                Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color.White))
            }
            Text(
                text = preset.thaiLabel,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TableActionChip(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = modifier
            .height(36.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
            }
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

@Composable
private fun TableToggleChip(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
            .height(34.dp)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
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
private fun DeleteTableChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val err = MaterialTheme.colorScheme.error
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = err.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, err.copy(alpha = 0.35f)),
        modifier = modifier
            .height(36.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = err, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = err,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SmallScopePill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (selected) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier
            .height(26.dp)
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
