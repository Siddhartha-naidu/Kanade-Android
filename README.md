```text
██╗  ██╗ █████╗ ███╗   ██╗ █████╗ ██████╗ ███████╗
██║ ██╔╝██╔══██╗████╗  ██║██╔══██╗██╔══██╗██╔════╝
█████╔╝ ███████║██╔██╗ ██║███████║██║  ██║█████╗  
██╔═██╗ ██╔══██║██║╚██╗██║██╔══██║██║  ██║██╔══╝  
██║  ██╗██║  ██║██║ ╚████║██║  ██║██████╔╝███████╗
╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═══╝╚═╝  ╚═╝╚═════╝ ╚══════╝
```

<p align="center">
  <img src="app/src/main/res/drawable/ic_kanade_logo.png" alt="Kanade logo" width="120" />
</p>

<h1 align="center">Kanade for Android</h1>

<h3 align="center">The music player built for people who want to own their listening experience.</h3>

<p align="center">
  Stream from YouTube Music. Download tracks for offline playback. Manage your local and synced library.<br/>
  No subscriptions. No advertisements. Zero telemetry. 100% private.
</p>

<p align="center">
  <a href="https://github.com/Siddhartha-naidu/Kanade-Android/releases"><img src="https://img.shields.io/badge/Download%20APK-ea580c?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" /></a>
  <a href="https://discord.gg/AKTgUTmfr"><img src="https://img.shields.io/badge/Discord-Join%20Community-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Discord" /></a>
</p>

<p align="center">
  <a href="https://developer.android.com/"><img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android" /></a>
  <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" /></a>
  <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" /></a>
  <a href="https://m3.material.io/"><img src="https://img.shields.io/badge/Material%203-16161B?style=flat-square&logo=materialdesign&logoColor=ea580c" alt="Material 3" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-ea580c?style=flat-square" alt="License GPL-3.0" /></a>
  <a href="https://github.com/Siddhartha-naidu/Kanade-Android/releases"><img src="https://img.shields.io/github/v/release/Siddhartha-naidu/Kanade-Android?style=flat-square&color=ea580c&label=Release" alt="GitHub Release" /></a>
  <a href="https://github.com/Siddhartha-naidu/Kanade-Android/stargazers"><img src="https://img.shields.io/github/stars/Siddhartha-naidu/Kanade-Android?style=flat-square&color=ea580c" alt="GitHub Stars" /></a>
</p>

<p align="center">
  <strong><a href="#screenshots">Screenshots</a></strong> •
  <strong><a href="#key-features">Key Features</a></strong> •
  <strong><a href="#kanade-ecosystem">Kanade Ecosystem</a></strong> •
  <strong><a href="#build-from-source">Build from Source</a></strong> •
  <strong><a href="#support-the-developer">Support</a></strong> •
  <strong><a href="#inspiration--license">Inspiration &amp; License</a></strong>
</p>

---

## Why Kanade for Android?

**Kanade for Android** brings Kanade's dark-first visual identity and dynamic ambient playback experience to Android. Built natively with Kotlin, Jetpack Compose, and Media3/ExoPlayer, it combines ad-free YouTube Music streaming, offline downloads, synchronized multi-provider lyrics, and full library control without subscriptions or tracking.

---



## Screenshots

<p align="center">
  <table>
    <tr>
      <td align="center"><strong>Home</strong></td>
      <td align="center"><strong>Now Playing</strong></td>
      <td align="center"><strong>Synced Lyrics</strong></td>
      <td align="center"><strong>About</strong></td>
    </tr>
    <tr>
      <td align="center"><img src="docs/screenshots/Home.jpg" alt="Home" width="190" /></td>
      <td align="center"><img src="docs/screenshots/Now_Playing.jpg" alt="Now Playing" width="190" /></td>
      <td align="center"><img src="docs/screenshots/Lyrics.jpg" alt="Synced Lyrics" width="190" /></td>
      <td align="center"><img src="docs/screenshots/About.jpg" alt="About" width="190" /></td>
    </tr>
  </table>
</p>

---

## Key Features

### Dynamic Album-Art Ambient Lighting
- Native Kotlin port of Kanade's 3-bit histogram `artcolor` palette engine (`PlayerColorExtractor`).
- Off-main-thread color extraction with LRU palette caching for smooth, flicker-free track transitions.
- Soft radial ambient glow behind rounded-square album artwork with graceful gradient fallbacks when blur is disabled or on low-power devices.

### Dark-First Charcoal & Warm Orange UI
- Layered dark charcoal surface hierarchy (`#0A0A0C` deep background, `#121216` elevated cards, `#16161B` containers) paired with subtle `1.dp` (`#27272E`) borders.
- High-contrast typography and Kanade's signature warm orange (`#EA580C`) accent across navigation indicators, primary actions, progress rings, and equalizer loaders.

### Ad-Free Streaming & Offline Playback
- Direct YouTube Music catalog streaming, personalized shelves, and debounced search.
- Background playback powered by **Media3 / ExoPlayer** with gapless playback, crossfade, silence skipping, EBU R128 loudness normalization, and playback speed/pitch controls.
- Full offline downloads and smart disk caching with clear visual badges distinguishing downloaded, cached, and online-only tracks.

### Real-Time Synchronized Lyrics
- Multi-provider lyrics resolution powered by **LrcLib**, **BetterLyrics**, **KuGou**, and **SimpMusic** with interactive provider switching pills.
- Live millisecond sync offset adjustment (`-200ms` / `+200ms`), tap-to-seek on any synced line, smooth spring auto-scroll, and clean instrumental/empty fallbacks.
- Export and share styled lyric image cards watermarked with the Kanade emblem.

### Full Library, Queue & System Integration
- Local **Room** database for playlists, albums, artists, and history alongside optional YouTube Music account sync.
- Persistent queue management with drag reordering and undo support.
- **Listen Together** synchronized playback sessions, **Discord Rich Presence**, **Last.fm** & **ListenBrainz** scrobbling, **Android Auto** support, and a Kanade-styled **Glance** home-screen widget.

---

## What's New in v1.2

- **Downloads Saved to Internal Storage (`Music/Kanade/`):** Downloaded songs are now exported directly to your phone's shared internal storage (`Music/Kanade/`) using Android's `MediaStore` API with proper metadata (`Title`, `Artist`, `Album`) and safe filenames—making them visible in your File Manager and playable in any music player.
- **Offline Playback from Shared Storage:** Added Room database (`v29`) `localUri` tracking so Kanade plays downloaded tracks seamlessly offline from `Music/Kanade/` and automatically cleans up exported files when a download is removed.
- **Manual "Check for Updates" in About:** Added an on-demand **Check for Updates** button in the **About** screen that checks GitHub Releases for newer versions. Zero forced pop-ups or startup nags—users on older versions can continue using the app freely.
- **Fixes & Improvements:** Bumped app version to `v1.2` and resolved Gradle/Hilt `kotlin-stdlib` transitive dependency conflicts for cleaner, more reliable builds.

---

## Kanade Ecosystem

Kanade is built as a cohesive cross-platform listening experience by **[Siddhartha Naidu](https://github.com/Siddhartha-naidu)**:

| Platform | Repository | Stack |
|---|---|---|
| **Android** | [Kanade-Android](https://github.com/Siddhartha-naidu/Kanade-Android) | Kotlin • Jetpack Compose • Material 3 • Media3 |
| **Windows & Desktop** | [Kanade-Windows-Build](https://github.com/Siddhartha-naidu/Kanade-Windows-Build) | Rust • Tauri v2 • Svelte 5 • libmpv |

Join the community on **[Discord](https://discord.gg/AKTgUTmfr)** to follow updates, share feedback, or request features.

---

## Build from Source

### Prerequisites
- **JDK 21** (Android Studio JBR or Microsoft/Adoptium OpenJDK 21)
- **Android SDK** (Compile SDK 36 / Platform 36, Build-Tools 36.0.0)
- **Gradle** (via included `gradlew` / `gradlew.bat` wrapper)

### Steps (Windows PowerShell)

1. **Clone the repository**:
   ```powershell
   git clone https://github.com/Siddhartha-naidu/Kanade-Android.git
   cd Kanade-Android
   ```

2. **Configure environment variables**:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
   $env:ANDROID_HOME = "C:\Android\Sdk"
   $env:Path = "$env:JAVA_HOME\bin;$env:Path"
   ```

3. **Build the Universal Debug APK**:
   ```powershell
   .\gradlew.bat assembleUniversalDebug
   ```
   The compiled APK will be generated at:
   `app\build\outputs\apk\universal\debug\app-universal-debug.apk`

---

## Support the Developer

If you enjoy using Kanade, consider supporting ongoing development:

- **Star on GitHub**: Give **[Kanade-Android](https://github.com/Siddhartha-naidu/Kanade-Android)** a star on GitHub — it really helps!
- **UPI (India)**: `siddharthanaidu@fam` — *"If you enjoy Kanade, consider buying me a chai!"*

---

## Inspiration & License

### Inspiration
- **[ArchiveTune](https://github.com/koiverse/ArchiveTune)** by `koiverse`
- **[Metrolist](https://github.com/mostafaalagamy)** by `Mo Agamy`

### Legal & License
Kanade for Android is an independent open-source client and is not affiliated with YouTube or Google. Please support artists through official platforms.

Licensed under the **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)**.
