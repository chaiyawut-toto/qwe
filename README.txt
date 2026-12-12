Capoeira Combat (Fabric, Minecraft Java 26.3)

BUILD (ได้ไฟล์ .jar):
  วิธี A (ในเครื่อง): ติดตั้ง JDK 25 + Gradle 9.6.0 แล้วรัน  build.bat (Windows) หรือ ./build.sh
                      ไฟล์จะอยู่ที่ build/libs/capoeira-combat-1.0.0.jar  (ไม่ใช่ไฟล์ -sources)
  วิธี B (ไม่ต้องลงอะไร): อัปโหลดโฟลเดอร์นี้ขึ้น GitHub -> แท็บ Actions -> build -> โหลด artifact

INSTALL: ใส่ .jar ในโฟลเดอร์ mods พร้อม Fabric Loader 0.19.5+ และ Fabric API 0.160.5+26.3

PLAY: craft "Berimbau" (ไม้ 4 เส้น + เชือก 2) หรือหาในแท็บ Combat
  คลิกขวาต่อเนื่องภายใน ~2.5 วิ = คอมโบ:
   1 Ginga (สเต็ปข้าง/หลบ) -> 2 Meia-lua de compasso -> 3 Armada (หมุนรอบตัว)
   -> 4 Rasteira (กวาดขา ทำช้า) -> 5 Martelo (ท่าจบ แรงสุด)
  Shift + คลิกขวา = Au (กระโดดล้อเกวียนถอยหลัง หลบ)

--- แอนิเมชัน ---
ต้องติดตั้งมอด "Player Animation Library" (PAL) เวอร์ชัน 1.3.0+ ที่รองรับ 26.3 ในโฟลเดอร์ mods ด้วย
(ดาวน์โหลดจาก Modrinth/CurseForge ชื่อ Player Animation Library) — ห้าม bundle รวมใน jar ของเรา
ไฟล์ท่าทาง: src/main/resources/assets/capoeira/player_animations/capoeira.animation.json
(เปิดแก้ใน Blockbench ได้ ถ้าท่าบิดเพี้ยนให้สลับเครื่องหมายองศา)
