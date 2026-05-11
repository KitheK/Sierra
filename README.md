# Sierra Hiking App 🏔️

**Sierra** is an Android app for people who hike, run, and explore the outdoors. It combines interactive maps, curated and discoverable routes, activity recording, and a social community layer so you can plan trips, log activities, and connect with other explorers — all in one place.
>  **[ Sierra app demo ](https://drive.google.com/file/d/1FHsYZOYHw-GWAAX2CFp5hWni6GBf1viO/view)**
---

## 📲 Download & Test the App

> **[⬇️ Download Sierra APK](https://github.com/GlowyBlack/sierra/raw/main/app/build/outputs/apk/debug/app-debug.apk)**
To install on your Android device:

1. Download the APK from the link above
2. On your device go to **Settings → Security → Enable "Install from Unknown Sources"**
3. Open the downloaded APK and follow the installation prompts
4. Launch **Sierra** and start exploring!

> ⚠️ Requires Android 7.0 (API 24) or higher
---

## ✨ Features

- 🗺️ **Interactive Map** — Mapbox-powered maps for browsing and recording outdoor routes
- 🔍 **Route Discovery** — Search, filter, and browse trails by distance, difficulty, elevation, and location
- 📍 **Activity Recording** — Real-time GPS tracking with distance, duration, speed, and elevation data
- 💾 **Save Routes** — Bookmark and save your favourite trails for quick access
- 🏘️ **Community Feed** — Browse posts, engage with content, and discover what others are doing nearby
- 👤 **User Profile** — View your stats, achievements, weekly activity, and saved routes
- 🌙 **Light & Dark Mode** — Material 3 theming with automatic day/night support
- 🔔 **Notifications** — Safety updates, trail alerts, and activity reminders
- 📸 **Activity Photos** — Capture and attach photos to your recorded activities
- 📅 **Events & Groups** — Browse upcoming hikes, join groups, and connect with the community
- 🛡️ **Safety Alerts** — Trail condition warnings and wildlife alerts
- ⚙️ **Settings** — Customize privacy, tracking preferences, and appearance

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| UI | AndroidX, View Binding, Navigation Component |
| Architecture | MVVM with Repository pattern |
| Maps | Mapbox Maps SDK |
| Local Database | Room |
| Image Loading | Glide |
| Analytics | Firebase |
| Theming | Material 3 DayNight |

---

## 📋 Requirements

- Android 7.0+ (API 24)
- Target SDK 34
- Android Studio (for building from source)

---

## 🔧 Building from Source

1. Clone the repository
```bash
git clone https://github.com/KitheK/sierra.git
```
2. Open the project in **Android Studio**
3. Set up your **Mapbox** access token and **Firebase** `google-services.json` (see repository docs)
4. **Sync Project with Gradle Files**
5. Run the `app` configuration on a device or emulator

---
