// Copyright 2026 KhianKrub Android Contributors
// Licensed under the Apache License, Version 2.0

package app.khiankrub.android.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private const val PRIVACY_POLICY_URL =
    "https://github.com/nathaphanm-cloud/khiankrub-android/blob/main/PRIVACY_POLICY.md"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val noticeText = remember(context) {
        runCatching { context.assets.open("notices/NOTICE.txt").bufferedReader().use { it.readText() } }
            .getOrDefault("Apache License 2.0")
    }
    val thsnLicense = remember(context) {
        runCatching { context.assets.open("notices/LICENSE-THSarabunNew.txt").bufferedReader().use { it.readText() } }
            .getOrDefault("")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("เกี่ยวกับ & ความเป็นส่วนตัว", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "กลับ", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = KhianKrubColors.BandNavy),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "เขียนครับ สำหรับ Android (KhianKrub Android)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "ซอร์สโค้ดของแอป Android และตัวเชื่อมต่อ Rust FFI ใช้สัญญาอนุญาต Apache License 2.0 พัฒนาต่อยอดจากแกนหลักของ KhianKrub (chanonss/kruboffice-desktop) และ WordCraft (storytold/wordcraft) ซึ่งเผยแพร่ภายใต้ MIT OR Apache-2.0",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "นโยบายความเป็นส่วนตัว (Privacy Policy)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = KhianKrubColors.BandNavy,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "• ทำงานออฟไลน์ทั้งหมดบนอุปกรณ์ ไม่ขอสิทธิ์เชื่อมต่ออินเทอร์เน็ต (INTERNET) ไม่มีโฆษณา และไม่มีระบบติดตามผู้ใช้\n" +
                            "• ไม่เก็บรวบรวม ไม่ส่งออก และไม่แบ่งปันข้อมูลส่วนบุคคลหรือเนื้อหาเอกสารไปยังเซิร์ฟเวอร์ภายนอก\n" +
                            "• เข้าถึงเฉพาะไฟล์และรูปภาพที่ผู้ใช้เลือกด้วยตนเองผ่านระบบ Storage Access Framework (SAF) ของ Android เท่านั้น",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL))
                                context.startActivity(intent)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text("เปิดอ่านนโยบายความเป็นส่วนตัวฉบับเต็ม")
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = PRIVACY_POLICY_URL,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("NOTICE & ฟอนต์ที่รวมอยู่ในแอป", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(text = noticeText, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (thsnLicense.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("TH Sarabun New License", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Text(text = thsnLicense, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
