# TaskManager (Android)

## 📥 تحميل التطبيق مباشرة (Download APK)

**[اضغط هنا لتحميل TaskManager-v1.0.0.apk (18 MB)](https://github.com/Ahmedelrayes/TaskManager-Android/raw/main/release/TaskManager-v1.0.0.apk)**

تطبيق أندرويد مفتوح المصدر لمراقبة موارد الجهاز وإدارة العمليات — جميع المميزات مفتوحة ومجانية بالكامل بدون أي إعلانات أو قفل Pro.

Open-source native Android Task Manager built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Shizuku** — all monitoring features 100% unlocked.

## Features / المميزات

- **Resources (`CPU`, `RAM`, `GPU`, `NET`, `BAT`)** — All 5 tabs unlocked with live animated Bezier charts and radial arc gauges:
  - **CPU**: Real-time usage %, per-core frequencies, thermal zones, SoC/ABI/governor/uptime, top CPU apps.
  - **RAM**: Used/available/total memory, `Active / Cached / Buffers / Swap & ZRAM` breakdown, one-tap background RAM cleanup.
  - **GPU**: Real OpenGL ES renderer, vendor, version & extensions count (via offscreen `EGL14`), refresh rate (Hz), resolution & DPI.
  - **NET** *(100% unlocked)*: Live Download/Upload speed dual chart, connection type, link speed, signal (dBm), IP/DNS, session & boot totals, **per-app Wi-Fi/Mobile usage** (last 24h).
  - **BAT**: Charge level, charging source, **temperature (°C)** with live trend chart, voltage (mV), current (mA) trend chart, power (W), health, technology & estimated capacity.
- **Processes**:
  - Pill search bar, quick filters (`All / Active / User / System / Frozen`), sorting (`RAM / CPU / NET / Name`), system apps toggle.
  - One-tap kill button + rich **App Detail Bottom Sheet** with **Force Stop**, **Freeze / Unfreeze**, **Clear Cache**, **App Info**, and **Launch**.
- **Shizuku & Shizuku-Next Support**:
  - Rootless force-stop (`am force-stop`), freeze/unfreeze (`pm disable-user` / `pm enable`), cache clearing, and deeper `ps` process telemetry.
  - Full graceful fallback when Shizuku isn't active.
- **Floating Overlay**:
  - Draggable mini performance pill over other apps (`CPU% • RAM • ↓Speed • Temp°C`) with customizable metrics and background opacity.
- **Bilingual UI & Themes**:
  - Instant **English / العربية (Full RTL)** switching.
  - **Dark Violet**, **AMOLED Pure Black**, **Light**, **System**, **Material You** (Android 12+), and 5 accent presets (`Violet`, `Cyan`, `Emerald`, `Amber`, `Rose`).
- **Smart Alerts**:
  - Configurable CPU %, RAM %, and battery temperature °C threshold notifications + in-app alerts sheet.

## Requirements

- Android 8.0+ (`minSdk 26`, `targetSdk 35`)
- Optional: [Shizuku](https://shizuku.rikka.app/) / Shizuku-Next for force-stop, freeze/unfreeze, and cache clearing
- Optional: Usage Access permission for accurate per-app network & activity stats
- Optional: Display over other apps permission for the Floating Overlay

## Build

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`
