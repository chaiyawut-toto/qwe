#!/bin/sh
# ต้องมี JDK 25 และ Gradle 9.6.0 ติดตั้งไว้
gradle build
echo "ไฟล์ .jar อยู่ที่ build/libs/"
