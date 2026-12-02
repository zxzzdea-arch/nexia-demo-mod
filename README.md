# Nexia Demo Menu — Forge 1.20.1 custom main menu

สร้างจาก **Nexia UI CUSTOM** (Powered by NEXIA STUDIO) · Mod ID: `nexia_demo` · Minecraft 1.20.1 · Forge 47.x · Java 17 · ฝั่ง Client เท่านั้น (เซิร์ฟไม่ต้องลง)

## วิธี build

### แนะนำ — GitHub (ไม่ต้องลงอะไร)
1. สร้าง repo ใหม่ที่ https://github.com/new
2. กด “uploading an existing file” → ลากไฟล์ทั้งหมดในโฟลเดอร์นี้ (รวม `.github`) → Commit
3. แท็บ Actions รอ ✓ → หน้า repo → Releases → ดาวน์โหลด jar

ถ้าแท็บ Actions ว่าง: Actions → set up a workflow yourself → วางเนื้อหาไฟล์ `.github/workflows/build.yml` → Commit

### ทางอื่น

### ทาง A — IntelliJ IDEA (ง่ายสุด)
1. ติดตั้ง JDK 17 (เช่น Eclipse Temurin 17)
2. เปิดโฟลเดอร์นี้ด้วย IntelliJ IDEA → รอ Gradle sync (ครั้งแรกนาน 5–15 นาที)
3. แท็บ Gradle → Tasks → build → **build**
4. ไฟล์มอดอยู่ที่ `build/libs/nexia_demo-1.0.0.jar` → ใส่โฟลเดอร์ `mods`

### ทาง B — มี Gradle ในเครื่อง
```
gradle wrapper --gradle-version 8.1.1   # สร้าง gradlew ครั้งเดียว
./gradlew build                         # Windows: gradlew.bat build
```

> หรือคัดลอก `gradlew`, `gradlew.bat`, โฟลเดอร์ `gradle/` จาก Forge MDK 1.20.1 มาวางก็ได้

ทดสอบในเกมก่อน build: `./gradlew runClient`

## แก้ค่าโดยไม่ต้อง build ใหม่
คัดลอก `src/main/resources/assets/nexia_demo/menu/layout.json` ไปไว้ที่
`.minecraft/config/nexia_demo/layout.json` แล้วแก้ได้เลย เช่น IP เซิร์ฟเวอร์ ตำแหน่ง ข้อความฟอนต์เกม
(รูปยังมาจากใน jar — ถ้าเปลี่ยนรูป/ฟอนต์ ให้แก้ใน Nexia UI CUSTOM แล้วส่งออกใหม่)

## โครงสร้าง
- `CustomMenuScreen.java` — วาดเมนู, hover, แอนิเมชัน, คลิกปุ่ม
- `ClientEvents.java` — แทนที่หน้า Title Screen ของเกม
- `MenuMusic.java` — เพลงเมนู + ปุ่มเปิด/ปิด (จำค่าใน config/nexia_demo-music.txt)
- `MenuLayout.java` — อ่าน layout.json
- `assets/nexia_demo/textures/gui/menu/` — รูปทุกชิ้น (ข้อความถูกแปลงเป็นรูปเพื่อให้ฟอนต์ตรงเป๊ะ)
- `editor-project.json` — เปิดกลับเข้า Nexia UI CUSTOM เพื่อแก้ต่อได้

การกระทำของปุ่มที่รองรับ: connect (เข้าเซิร์ฟ IP), singleplayer, multiplayer, mods, options, language, url, toggle_music, quit

---
Nexia UI CUSTOM · Powered by NEXIA STUDIO · https://nexiaui.nexiateam.site
