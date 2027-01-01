// Copyright 2026 KhianKrub Android Contributors
// Licensed under the Apache License, Version 2.0

package app.khiankrub.android.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.pm.PackageInfoCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.khiankrub.android.R

private const val NATHAPHAN_WEB_URL = "https://nathaphan.top"
private const val NATHAPHAN_GITHUB_URL = "https://github.com/nathaphanm-cloud/khiankrub-android"
private const val NATHAPHAN_EMAIL = "nathaphan.m@rmutsb.ac.th"
private const val KRUBOFFICE_WEB_URL = "https://kruboffice.app"
private const val KHIANKRUB_WEB_URL = "https://khiankrub.app"
private const val CHANON_GITHUB_URL = "https://github.com/chanonss/kruboffice-desktop"
private const val PRIVACY_POLICY_URL =
    "https://github.com/nathaphanm-cloud/khiankrub-android/blob/main/PRIVACY_POLICY.md"

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val (versionName, versionCode) = remember(context) {
        runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            val name = info.versionName ?: "0.27.1-android.30"
            val code = PackageInfoCompat.getLongVersionCode(info)
            name to code
        }.getOrDefault("0.27.1-android.30" to 30L)
    }
    val packageId = remember(context) { context.packageName }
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
                title = { Text("เกี่ยวกับ เครดิต & ความเป็นส่วนตัว", color = Color.White) },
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
            // 1. App Overview & Clear Program Version Information
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.mipmap.ic_launcher),
                            contentDescription = "KhianKrub Icon",
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "เขียนครับ สำหรับ Android",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = KhianKrubColors.BandNavy,
                            )
                            Text(
                                text = "KhianKrub for Android",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Surface(
                        color = KhianKrubColors.BandNavy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "เวอร์ชันโปรแกรม (Version)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            Text(
                                text = "v$versionName (Build $versionCode)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = KhianKrubColors.BandGold,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    VersionInfoRow("เวอร์ชันแอป (App)", "v$versionName (Build $versionCode)")
                    VersionInfoRow("เอนจินเอกสารต้นน้ำ", "KhianKrub Engine 0.27.1 (KrubOffice 0.14.1)")
                    VersionInfoRow("รหัสแพ็กเกจ (Package)", packageId)
                    VersionInfoRow("ระบบที่รองรับ", "Android 11–16 (API 30–36 · 16 KB Ready)")

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "โปรแกรมสร้าง อ่าน และแก้ไขไฟล์เอกสาร Word (.docx) ภาษาไทยแบบออฟไลน์บน Android โดยคงรูปแบบฟอนต์ ระยะบรรทัด ไม้บรรทัด และการจัดกระจายแบบไทยให้สอดคล้องกับ Microsoft Word บนคอมพิวเตอร์",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 2. Developer & Credits (Android Port + Upstream Creator)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ผู้พัฒนาและเครดิตโครงการ (About & Credits)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = KhianKrubColors.BandNavy,
                    )

                    Spacer(Modifier.height(10.dp))

                    // Android Port Developer — from nathaphan.top
                    Text(
                        text = "ผู้พัฒนาและพอร์ตเวอร์ชัน Android",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = KhianKrubColors.BandNavy,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "ผศ.ณัฐพันธ์ มีมุข (Asst. Prof. Nathaphan Meemuk)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "อาจารย์ประจำคณะบริหารธุรกิจและเทคโนโลยีสารสนเทศ มหาวิทยาลัยเทคโนโลยีราชมงคลสุวรรณภูมิ (RMUTSB) และนักศึกษาปริญญาเอก สาขาวิชาระบบสารสนเทศเพื่อการจัดการ (MIS) มหาวิทยาลัยเทคโนโลยีพระจอมเกล้าพระนครเหนือ (KMUTNB)\n" +
                            "ความเชี่ยวชาญ: ระบบสารสนเทศเพื่อการจัดการ (MIS), Data Analytics, Cloud Computing และ IoT\n" +
                            "ติดต่อ: $NATHAPHAN_EMAIL",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(
                            onClick = { openExternalUrl(context, NATHAPHAN_WEB_URL) },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("nathaphan.top")
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(context, NATHAPHAN_GITHUB_URL) },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("GitHub (Android)")
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))

                    // Upstream Original Creator — Asst. Prof. Chanon Sarasuk
                    Text(
                        text = "ผู้สร้างและพัฒนาต้นฉบับ เขียนครับ / KrubOffice",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = KhianKrubColors.BandNavy,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "ผศ.ชานนท์ สระสุข (Asst. Prof. Chanon Sarasuk)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "มหาวิทยาลัยเทคโนโลยีราชมงคลกรุงเทพ (Rajamangala University of Technology Krungthep)\n" +
                            "ผู้ริเริ่มและพัฒนาชุดโปรแกรมสำนักงานภาษาไทยโอเพนซอร์ส KrubOffice (เขียนครับ • คิดครับ • พูดครับ) โดยพัฒนาต่อยอดแกนเอนจินเอกสาร WordCraft (ArtCraft Team) ให้รองรับภาษาไทยอย่างสมบูรณ์",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(
                            onClick = { openExternalUrl(context, KRUBOFFICE_WEB_URL) },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("kruboffice.app")
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(context, KHIANKRUB_WEB_URL) },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("khiankrub.app")
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(context, CHANON_GITHUB_URL) },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("GitHub (ต้นฉบับ)")
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "ซอร์สโค้ดส่วน Android และตัวเชื่อมต่อ Rust FFI เผยแพร่ภายใต้สัญญาอนุญาต Apache License 2.0 เอนจินเอกสารหลักจาก KhianKrub / WordCraft เผยแพร่ภายใต้ MIT OR Apache-2.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 3. Privacy Policy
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
                        onClick = { openExternalUrl(context, PRIVACY_POLICY_URL) },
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

            // 4. Open-source NOTICE & Fonts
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

@Composable
private fun VersionInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
