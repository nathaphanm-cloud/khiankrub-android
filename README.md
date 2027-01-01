# เขียนครับ สำหรับ Android (KhianKrub for Android)

แอปพลิเคชันแก้ไขและอ่านเอกสาร `.docx` / `.odt` / `.doc` / `.rtf` / `.txt` / `.md` สำหรับ **Android 11 ขึ้นไป** (`minSdk = 30`, `targetSdk = 36`, เวอร์ชันปัจจุบัน `0.27.1-android.30`) พอร์ตและพัฒนาต่อยอดสำหรับ Android โดย **ผศ.ณัฐพันธ์ มีมุข** ([nathaphan.top](https://nathaphan.top)) จากซอร์สโค้ดและเอนจินเอกสารภาษาไทยของ **ผศ.ชานนท์ สระสุข (@chanonss)** ในโครงการต้นทาง [chanonss/kruboffice-desktop](https://github.com/chanonss/kruboffice-desktop) (`sources/khiankrub` v0.27.1) ด้วยสถาปัตยกรรม **Native Kotlin + Jetpack Compose + Rust Engine ผ่าน UniFFI**

---

## ดาวน์โหลดไฟล์ติดตั้ง APK (คลิกโหลดจากหน้าแรกได้เลย)

เผยแพร่ชุดล่าสุดที่ **[Release v0.27.1-android.30](https://github.com/nathaphanm-cloud/khiankrub-android/releases/tag/v0.27.1-android.30)** · อ่านประวัติการเปลี่ยนแปลงทั้งหมดใน **[CHANGELOG.md](CHANGELOG.md)** · อ่าน **[นโยบายความเป็นส่วนตัว](PRIVACY_POLICY.md)**:

| ไฟล์ APK | เหมาะสำหรับเครื่อง | ขนาด | ดาวน์โหลด |
| :--- | :--- | ---: | :--- |
| **`KhianKrub-0.27.1-v30-arm64-v8a.apk`** | **มือถือ / แท็บเล็ต Android 11+ ทั่วไป (แนะนำ)** เช่น Xiaomi, Samsung, Redmi Pad | ~43.6 MB | **[ดาวน์โหลด APK (arm64-v8a)](https://github.com/nathaphanm-cloud/khiankrub-android/releases/download/v0.27.1-android.30/KhianKrub-0.27.1-v30-arm64-v8a.apk)** |
| **`KhianKrub-0.27.1-android11-universal.apk`** | รวมทุกสถาปัตยกรรม (`arm64-v8a`, `armeabi-v7a`, `x86_64`) | ~110.4 MB | **[ดาวน์โหลด APK (Universal)](https://github.com/nathaphanm-cloud/khiankrub-android/releases/download/v0.27.1-android.30/KhianKrub-0.27.1-android11-universal.apk)** |
| **`KhianKrub-0.27.1-android11-armeabi-v7a.apk`** | เครื่อง ARM 32-bit | ~35.0 MB | **[ดาวน์โหลด APK (armeabi-v7a)](https://github.com/nathaphanm-cloud/khiankrub-android/releases/download/v0.27.1-android.30/KhianKrub-0.27.1-android11-armeabi-v7a.apk)** |
| **`KhianKrub-0.27.1-android11-x86_64.apk`** | Emulator / แท็บเล็ต x86_64 | ~47.9 MB | **[ดาวน์โหลด APK (x86_64)](https://github.com/nathaphanm-cloud/khiankrub-android/releases/download/v0.27.1-android.30/KhianKrub-0.27.1-android11-x86_64.apk)** |
| **`SHA256SUMS.txt`** | ไฟล์ตรวจสอบความถูกต้อง (SHA-256) | 528 B | **[ดาวน์โหลด SHA256SUMS.txt](https://github.com/nathaphanm-cloud/khiankrub-android/releases/download/v0.27.1-android.30/SHA256SUMS.txt)** |

> **หมายเหตุการลงนาม APK / AAB:** ไฟล์ `.apk` สำหรับติดตั้งตรงจาก GitHub Releases ลงนามด้วยคีย์เดิมที่ลงทะเบียนไว้ในระบบ Android Developer Verification เพื่อให้ติดตั้งอัปเดตทับเวอร์ชันก่อนหน้าได้ทันที ส่วนไฟล์ `.aab` สำหรับ Google Play Store สร้างผ่าน `./build-aab.sh` และลงนามด้วย Release Upload Keystore แยกต่างหาก
> **ทำไมไฟล์ `.apk` ถึงอยู่นอกรายการโฟลเดอร์:** GitHub จำกัดขนาดไฟล์ใน Git ปกติไม่เกิน 100 MB จึงเก็บไฟล์ `.apk` ไว้ใน **GitHub Releases** และวางลิงก์ดาวน์โหลดตรงไว้บนหน้าแรกนี้แทนครับ

## ความสามารถเด่น
- **แม่แบบเอกสารราชการไทยและศูนย์เครื่องมือเอกสารไทย (ใหม่ใน v0.27.1):**
  - สร้างเอกสารได้ใน 1 แตะจากแม่แบบมาตรฐานในตัว: **บันทึกข้อความ (ตราครุฑ)**, **หนังสือภายนอก (ตราครุฑ)** และ **รูปเล่มโครงงาน**
  - **ศูนย์เครื่องมือเอกสารไทย (`[ตรายาง/QR]`):** ตรายางราชการ 10 แบบในตัว (กรอกชื่อหน่วยงาน สีหมึก และมุมวางได้), ลายน้ำข้อความ, ประทับ **ชั้นความลับ** (`ลับ`/`ลับมาก`/`ลับที่สุด`) และ **ชั้นความเร็ว** (`ด่วน`/`ด่วนมาก`/`ด่วนที่สุด`), สร้าง **QR Code** และ **แทรกเนื้อหาจากไฟล์อื่น** (`.docx`/`.txt`/`.md`/`.rtf`/`.odt`)
  - **ค้นหาและแทนที่แบบเข้าใจคำไทย (`krub-thai-find` + ICU4X):** รองรับ `เฉพาะทั้งคำไทย`, `ตรงตัวพิมพ์ Aa` และ `คำยกเว้น` ไม่เผลอแทนที่กลางคำไทย พร้อมโหมด **พิมพ์เลขไทยสด (`๐–๙`)** บนคีย์บอร์ด
- **เรนเดอร์เอกสารแม่นยำและลื่นไหล + ปุ่มสไลด์เลื่อนหน้าเร็ว:** ใช้เอนจินจัดหน้าภาษาไทย `0.27.1` + Vello CPU renderer แบบ layout-diff strip patch และ triple-buffered swapchain พร้อมการรวมบล็อกสีไฮไลต์ให้เรียบเนียนเป็นแผ่นเดียว, **ปุ่มสไลด์ด้านข้างขวาแบบลากขึ้น–ลงได้** พร้อมป้ายเลขหน้าลอย (`หน้า X / Y`) และหน้าต่าง **ข้ามไปยังหน้า** (`หน้าแรก`/`หน้าสุดท้าย`/กรอกเลขหน้า/สไลเดอร์) สำหรับเอกสารหลายร้อยหน้า
- **แถบเครื่องมือกระชับไม่รก รวมหมวดงานเป็นหน้าต่างเดียวครบเครื่อง:**
  - **`[สไตล์]` / `[สี]` / `[ไฮไลต์]` (`FontStyleHighlightSheet`):** เลือกสีไฮไลต์มาตรฐาน Word ครบ 15 สี + ล้างไฮไลต์/shading, สีตัวอักษรพร้อมแถบสีสด, ฟอนต์/ขนาด (`A-`/`A+`), `B`/`I`/`U`/`S`/`x²`/`x₂`, แกลเลอรีสไตล์ (`ปกติ`, `หัวข้อ 1–3`, `ชื่อเรื่อง`, `คำคม`) และล้างรูปแบบ
  - **`[ย่อหน้า]` (`ParagraphToolsSheet`):** รวมหัวข้อย่อย 6 แบบ, เลขลำดับไทย/สากล 8 แบบ + หลายระดับ, เพิ่ม/ลดการเยื้อง (ชิดเข้า/ชิดออก), ย่อหน้าไทยสำเร็จรูป, จัดแนว 5 แบบ (รวม `กระจายแบบไทย`), ระยะห่างบรรทัด, ระยะห่างก่อน/หลังย่อหน้า และควบคุมการขึ้นหน้า
  - **`[ตาราง]` (`TableToolsSheet`):** กริดแทรกตาราง `6×6` (ปรับได้ถึง `30×12`), ตารางสำเร็จรูป, แปลงข้อความเป็นตาราง และเมื่ออยู่ในตารางเปิดเครื่องมือ 3 แท็บครบชุด (แทรก/ลบแถว–คอลัมน์, เลือกเซลล์/แถว/คอลัมน์/ตาราง, ผสาน/แยกเซลล์, จัดวาง 9 ทิศทาง, AutoFit, กระจายขนาดเท่ากัน, ทำซ้ำหัวตารางข้ามหน้า, สไตล์ตาราง 8 แบบ, สีพื้นหลังเซลล์ 12 สี และเส้นขอบ 10 แบบ)
- **เข้ากันได้ข้ามเครื่องมือเต็มรูปแบบ (MS Word 2021 / Google Docs / เขียนครับ):**
  - แยก run ภาษาไทยและภาษาอังกฤษที่ขอบเขตสคริปต์อัตโนมัติทุกครั้งที่บันทึก พร้อมใส่ `<w:cs/>`, `<w:lang w:val="th-TH" w:bidi="th-TH"/>` และซิงก์ `<w:bCs/>`/`<w:iCs/>`/`<w:szCs>` ตามสเปก Microsoft (`[MS-OI29500]` §17.3.2.20) ทำให้ MS Word 2021 ตรวจคำสะกดไทย–อังกฤษแยกภาษาได้ถูกต้อง ตัดคำไทยอัตโนมัติ และจัด `Thai Distributed` โดยไม่ฉีกสระ/วรรณยุกต์ออกจากพยัญชนะ
  - รองรับ `TH Sarabun PSK` / `TH Sarabun New` แบบ metric-compatible โดยไม่แก้ชื่อฟอนต์ต้นฉบับ, ล้าง `w:eastAsia` ที่ค้างจาก Google Docs, เติมเมทาดาทา `panose1`/`charset="DE"`/`sig` ใน `word/fontTable.xml` สำหรับฟอนต์ที่ฝัง และมีคำสั่ง **`ปรับรูปแบบไทยสำหรับ Word (กระจายไทย)`** ในเมนูเพิ่มเติม
- **แถบเดียวครบทั้งไม้บรรทัด แท็บ และหัว/ท้ายกระดาษ (เปิด/ปิดได้):**
  - ลากปรับเยื้องบรรทัดแรก/ซ้าย/ขวาบนไม้บรรทัดพร้อมเส้นไกด์แนวตั้ง, วาง/ลาก/ลบ Tab Stop 5 ชนิด (ซ้าย/กลาง/ขวา/ทศนิยม/เส้นกั้น), เส้นนำแท็บ (Leader) และปุ่ม `Tab` ด่วน (`ซม.` / `นิ้ว`)
  - **แก้ไขหัวกระดาษ / ท้ายกระดาษ และเลขหน้าได้ทันที:** แตะตรงข้อความ/เลขหน้าที่มีอยู่ หรือดับเบิลแทปที่ขอบบน/ล่างเพื่อเข้าแก้ไข พร้อมเส้นประแบ่งขอบเขตและป้ายภาษาไทย, แทรกเลขหน้า (บน/ล่าง/หน้า X จาก Y), เปลี่ยนรูปแบบตัวเลข (`1,2,3` / `๑,๒,๓` / `ก,ข,ค` / `i,ii,iii`), ตั้งเลขเริ่มต้น (`Start At`) หรือนับต่อจากส่วนก่อน, หน้าแรกต่างกัน, หน้าคู่–คี่ต่างกัน และซ่อนเลขหน้าเฉพาะหน้านี้
- **พิมพ์ไทยและคีย์บอร์ดสมบูรณ์:** ซิงก์ `BaseInputConnection` กับ Gboard / คีย์บอร์ดไทย และรองรับโหมด **คีย์บอร์ดภายนอก (`Ctrl+C/X/V/A/Z/Y/S/F`)** + **โหมดอ่านอย่างเดียว**
- **รองรับทั้งทัชสกรีนและเมาส์บนแท็บเล็ต:** ลากจุดคลุมดำข้ามหน้าด้วยนิ้ว, ซูมสองนิ้วแบบรักษาสัดส่วน, **คลิกซ้ายลากคลุมดำด้วยเมาส์** (ข้ามบรรทัด/ข้ามหน้า, ดับเบิลคลิกเลือกคำ, `Shift+คลิก`) และ **คลิกขวาเปิดเมนู ตัด/คัดลอก/วาง**
- **จัดการรูปภาพในเอกสาร:** แตะเลือกรูป, ลากมุม/ขอบเพื่อย่อ-ขยายพร้อมพรีวิวขนาด, ลากย้ายรูปอิสระ, หมุน 90° และปรับการจัดวางข้อความ (Inline / Square / Tight / Top & Bottom / Behind / In Front of Text)
- **บันทึก `.docx` และส่งออก `.pdf` พร้อมอัปเดต `MediaStore`:** แสดงขนาดไฟล์จริงทันทีในตัวเลือกไฟล์ของระบบและแอปอื่น (เช่น Gemini) รวมถึงรองรับเปิดเอกสารเข้ารหัสและกู้คืนร่างอัตโนมัติ

## ฟอนต์ที่ติดตั้งมาพร้อมแอป (`android/app/src/main/assets/fonts/`)

- **TH Sarabun New (v1.35)** — ฟอนต์มาตรฐานเอกสารราชการไทย (`Regular`, `Bold`, `Italic`, `BoldItalic`) ตั้งเป็นฟอนต์เริ่มต้นของเอกสารใหม่ (16 pt, กระจายแบบไทย / `thaiDistribute`)
- **ฟอนต์ไทยฟรีจาก Google Fonts (SIL OFL 1.1):**
  - `Sarabun`
  - `Prompt`
  - `Kanit`
  - `IBM Plex Sans Thai`
  - `Noto Sans Thai` และ `Noto Serif Thai`
- **ฟอนต์เอกสารสากลเทียบเท่าชุดสำนักงาน (SIL OFL 1.1):**
  - `Carlito` (เทียบเท่า Calibri), `Caladea` (เทียบเท่า Cambria), `Arimo` (เทียบเท่า Arial), `Tinos` (เทียบเท่า Times New Roman), `Cousine` (เทียบเท่า Courier New)
- **นำเข้าฟอนต์เพิ่มเองได้** ผ่านเมนูฟอนต์ในตัวแอป (`.ttf` / `.otf` / `.ttc`) และอ่านฟอนต์ระบบของ Android (`/system/fonts`, `/product/fonts`, `/system_ext/fonts`)

## โครงสร้างโปรเจกต์

- `engine/` — Rust workspace (`wordcraft-*` + bridge crate ใหม่ `crates/khiankrub-ffi` ด้วย `uniffi = "0.33"`)
- `android/` — โปรเจกต์ Android (Kotlin + Jetpack Compose + JNI libraries ใน `app/src/main/jniLibs/`)
- `licenses/` — เอกสารสัญญาอนุญาตทั้งหมดของแอปและฟอนต์ (`LICENSE`, `NOTICE`, `licenses/fonts/*`)
- `dist/` — ไฟล์ APK ที่ build พร้อมใช้งานและ `SHA256SUMS.txt`
- `CHANGELOG.md` — บันทึกประวัติการเปลี่ยนแปลงของแต่ละเวอร์ชัน ([อ่าน Changelog](CHANGELOG.md))
- `build-apk.sh` — สคริปต์สำหรับคอมไพล์และทดสอบใหม่ทั้งโปรเจกต์

## สัญญาอนุญาต (Licensing)

- โค้ด Android (Kotlin / Jetpack Compose) และ Rust UniFFI bridge (`engine/crates/khiankrub-ffi`) ใช้สัญญาอนุญาต **Apache License 2.0** ([LICENSE](LICENSE), [NOTICE](NOTICE))
- เอนจินเอกสารต้นน้ำ (`engine/crates/*`) จาก KhianKrub / kruboffice-desktop / WordCraft ใช้สัญญาอนุญาต **`MIT OR Apache-2.0`**
- ฟอนต์จาก Google Fonts ใช้สัญญาอนุญาต **SIL Open Font License 1.1** (`licenses/fonts/OFL-*.txt`, `licenses/fonts/LICENSE-Arimo.txt`, `licenses/fonts/LICENSE-Cousine.txt`)
- ฟอนต์ **TH Sarabun New v1.35** (SIPA / อ.ศุภกิจ เฉลิมลาภ) เผยแพร่เป็นไฟล์ข้อมูลฟอนต์แยกอิสระโดยไม่แก้ไขดัดแปลงภายใต้ **GPL-2.0-or-later with Embedded Document-Font Exception** (`licenses/fonts/LICENSE-THSarabunNew.txt`, `licenses/fonts/GPL-2.0.txt`)

## วิธีคอมไพล์ซ้ำด้วยตนเอง

```bash
./build-apk.sh
```

ต้องติดตั้ง Rust (`aarch64-linux-android`, `armv7-linux-androideabi`, `x86_64-linux-android`), `cargo-ndk`, JDK 17 และ Android SDK/NDK API 30+ (ค่าเริ่มต้นในสคริปต์อ้างอิง `$HOME/toolchains/jdk-17` และ `$HOME/toolchains/android-sdk`)
