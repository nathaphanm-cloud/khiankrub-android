# นโยบายความเป็นส่วนตัว — เขียนครับ สำหรับ Android (Privacy Policy — KhianKrub for Android)

**วันที่มีผลบังคับใช้ (Effective Date):** 29 ธันวาคม 2569 (December 29, 2026)  
**ชื่อแอปพลิเคชัน (Application):** เขียนครับ สำหรับ Android (KhianKrub for Android)  
**รหัสแพ็กเกจ (Package ID):** `app.khiankrub.android`  
**โครงการต้นทาง (Repository):** https://github.com/nathaphanm-cloud/khiankrub-android

---

## ภาษาไทย

### 1. สรุปหลักการสำคัญ
**เขียนครับ สำหรับ Android** เป็นโปรแกรมสร้าง อ่าน และแก้ไขเอกสารภาษาไทยแบบทำงานออฟไลน์ทั้งหมดบนอุปกรณ์ของผู้ใช้ แอปพลิเคชัน **ไม่เก็บรวบรวม ไม่ส่งออก ไม่ขาย และไม่แบ่งปันข้อมูลส่วนบุคคลหรือเนื้อหาเอกสารใด ๆ ของผู้ใช้ไปยังเซิร์ฟเวอร์ภายนอก**

### 2. ข้อมูลที่แอปพลิเคชันไม่เก็บรวบรวม
เขียนครับ สำหรับ Android **ไม่ได้ขอสิทธิ์การเชื่อมต่ออินเทอร์เน็ต (`INTERNET`)** ในไฟล์ตั้งค่าระบบของ Android และไม่มีการติดตั้งระบบโฆษณา ระบบวิเคราะห์พฤติกรรมผู้ใช้ (Analytics) หรือระบบติดตามข้อมูล (Tracking SDK) ใด ๆ ดังนั้นจึงไม่มีการเก็บข้อมูลดังต่อไปนี้
- ข้อมูลส่วนบุคคล (เช่น ชื่อ อีเมล หมายเลขโทรศัพท์ หรือบัญชีผู้ใช้)
- เนื้อหาเอกสาร ข้อความ หรือรูปภาพภายในไฟล์ที่ผู้ใช้เปิดและแก้ไข
- ข้อมูลตำแหน่งที่ตั้ง (Location) รายชื่อผู้ติดต่อ หรือข้อมูลจากแอปพลิเคชันอื่น
- ข้อมูลการใช้งาน ตัวระบุอุปกรณ์ (Device ID / Advertising ID) หรือบันทึกข้อผิดพลาดที่ส่งออกภายนอก

### 3. การเข้าถึงไฟล์และพื้นที่จัดเก็บข้อมูลบนอุปกรณ์
- แอปพลิเคชันใช้ระบบเลือกไฟล์มาตรฐานของ Android (**Storage Access Framework — SAF**) เพื่อเปิด บันทึก และส่งออกเอกสาร (`.docx`, `.doc`, `.odt`, `.rtf`, `.txt`, `.md`, `.pdf`) หรือเลือกรูปภาพมาแทรกในเอกสารเฉพาะไฟล์ที่ผู้ใช้เป็นผู้เลือกด้วยตนเองเท่านั้น
- ไฟล์ฉบับร่างสำรองฉุกเฉิน (Auto-recovery draft) และรายการเอกสารที่เปิดล่าสุดจะถูกจัดเก็บไว้ภายในพื้นที่ส่วนตัวของแอปพลิเคชันบนอุปกรณ์ของผู้ใช้เท่านั้น และสามารถล้างหรือลบออกได้จากการลบข้อมูลแอปพลิเคชันหรือถอนการติดตั้งแอปพลิเคชัน

### 4. การส่งต่อข้อมูลให้บุคคลภายนอก
เนื่องจากแอปพลิเคชันไม่มีการเก็บรวบรวมข้อมูลและไม่มีการเชื่อมต่อเครือข่าย จึงไม่มีการส่งต่อหรือเปิดเผยข้อมูลของผู้ใช้ให้แก่บุคคลภายนอก เว้นแต่กรณีที่ผู้ใช้สั่งแชร์หรือส่งออกไฟล์เอกสารด้วยตนเองผ่านเครื่องมือของระบบปฏิบัติการ Android

### 5. ความเป็นส่วนตัวของเด็ก
แอปพลิเคชันไม่เก็บรวบรวมข้อมูลส่วนบุคคลจากผู้ใช้ทุกช่วงวัย รวมถึงเด็กอายุต่ำกว่า 13 ปี

### 6. การเปลี่ยนแปลงนโยบายความเป็นส่วนตัว
หากมีการปรับปรุงนโยบายความเป็นส่วนตัวในอนาคต จะมีการประกาศฉบับปรับปรุงพร้อมระบุวันที่มีผลบังคับใช้ไว้ที่หน้านี้

### 7. ช่องทางติดต่อผู้พัฒนา
หากมีข้อสงสัยหรือข้อเสนอแนะเกี่ยวกับนโยบายความเป็นส่วนตัว สามารถติดต่อผู้พัฒนาผ่านหน้า GitHub Issues ของโครงการได้ที่  
https://github.com/nathaphanm-cloud/khiankrub-android/issues

---

## English

### 1. Overview
**KhianKrub for Android** (`app.khiankrub.android`) is a 100% offline Thai word processor and document editor. The application **does not collect, transmit, sell, or share any personal information or document contents** with the developer or any third party.

### 2. Data We Do Not Collect
KhianKrub for Android **does not request the Android `INTERNET` permission** and integrates no advertisements, analytics services, crash-reporting trackers, or third-party tracking SDKs. Specifically, the app does not collect:
- Personal identifiers (name, email address, phone number, or account credentials)
- Document contents, text, formatting, or images opened or edited by the user
- Location data, contacts, or cross-app activity
- Device identifiers, advertising IDs, or remote telemetry

### 3. Local File Access and On-Device Storage
- The app accesses files solely through Android's standard **Storage Access Framework (SAF)** and system photo picker when explicitly initiated by the user to open, save, or export documents (`.docx`, `.doc`, `.odt`, `.rtf`, `.txt`, `.md`, `.pdf`) or insert images.
- Local recent-document metadata and auto-recovery drafts are stored strictly inside the app's private on-device storage and are never uploaded anywhere. Users can delete all local app data at any time via Android Settings or by uninstalling the app.

### 4. Third-Party Sharing
Because the application operates completely offline and collects no data, no user data is shared with third parties unless the user explicitly exports or shares a file through Android's system share/save dialogs.

### 5. Children's Privacy
KhianKrub for Android does not collect personal information from anyone, including children under the age of 13.

### 6. Policy Updates
Any updates to this Privacy Policy will be published on this page with an updated effective date.

### 7. Contact
For questions regarding this Privacy Policy, please contact the developer via the project's GitHub Issues page:  
https://github.com/nathaphanm-cloud/khiankrub-android/issues
