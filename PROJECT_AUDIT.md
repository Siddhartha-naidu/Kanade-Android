# Project Audit: Kanade for Android

**Date:** 2026-11-22  
**Technical Foundation:** Velune Android Music Player (`https://github.com/nikhilvishwakarma00/Velune`)  
**Visual & Interaction Reference:** Kanade Windows (`https://github.com/Siddhartha-naidu/Kanade-Windows-Build` / local reference in `C:\Users\Siddhartha Naidu\Kanade`)  
**Target Identity:** **Kanade for Android**  

---

## 1. Executive Summary

This audit establishes the baseline for transforming the existing Velune Android music player repository into **Kanade for Android**.

As specified in `Kanade.md` and the project identity directive:
- **Product Identity:** The final application name is **Kanade**, using Kanade's official launcher icon, splash screen, About screen, and visual brand identity.
- **Engineering Foundation:** Velune's existing Kotlin, Jetpack Compose, Media3/ExoPlayer, Room, InnerTube, Ktor, and Hilt architecture serves strictly as the technical foundation. All working music capabilities (playback, background service, offline caching/downloads, synchronized lyrics, playlists, scrobbling, and Music Together) will be preserved without regression.
- **Visual Reference:** Kanade Windows (built with Rust, Tauri, Svelte 5) provides the aesthetic foundation: deep charcoal surfaces, signature warm orange accent (`#EA580C`), ambient album-art lighting, clean typography hierarchy, and a refined Now Playing experience adapted into native Android Jetpack Compose.
- **Preservation Boundary:** Package IDs (`com.nikhil.yt`), signing configurations, release settings, and database structures remain untouched unless explicitly approved.

---

## 2. Architecture Overview

```mermaid
graph TD
    subgraph UI_Layer ["UI Layer (Jetpack Compose + Material 3)"]
        NavHost["NavHost & NavigationBuilder"]
        HomeScreen["HomeScreen (Quick Picks, Carousels, Shelves)"]
        SearchScreen["SearchScreen (Online & Local Search)"]
        PlayerScreen["BottomSheetPlayer & MiniPlayer"]
        LyricsScreen["LyricsView (BetterLyrics, LRCLIB, KuGou)"]
        LibraryScreens["Library & Playlist Screens"]
        SettingsScreens["Settings & About Screens"]
    end

    subgraph State_Management ["State & ViewModels (Hilt DI)"]
        HomeVM["HomeViewModel"]
        PlayerConn["PlayerConnection"]
        SearchVM["OnlineSearchViewModel"]
        LibVM["LibraryViewModels"]
        LyricsVM["LyricsMenuViewModel"]
        DataStore["DataStore (Preferences)"]
    end

    subgraph Domain_Playback ["Playback & Media Services (AndroidX Media3)"]
        MusicService["MusicService (Foreground MediaSessionService)"]
        ExoPlayer["ExoPlayer Instance"]
        QueueMgr["Queue Management (YouTubeQueue, ListQueue)"]
        DownloadSvc["ExoDownloadService (DataSync)"]
        Downloader["DownloadUtil"]
    end

    subgraph Data_Layer ["Data & Network Layer"]
        RoomDB[("Room Database: MusicDatabase")]
        InnerTube["InnerTube API (YouTube Music Streaming)"]
        LyricsEngines["Lyrics Providers (LRCLIB, KuGou, BetterLyrics)"]
        Scrobbler["Integrations (Last.fm, Discord KizzyRPC)"]
        Together["Music Together (Ktor CIO Server & Client)"]
    end

    UI_Layer --> State_Management
    State_Management --> Domain_Playback
    State_Management --> Data_Layer
    Domain_Playback --> Data_Layer
```

---

## 3. Module & Package Map

### 3.1 Project Modules (`settings.gradle.kts`)
- `:app` — Main Android application: Compose UI, ViewModels, Media3 services, Room database, DataStore settings, and integrations.
- `:innertube` — YouTube Music API client (search, browse, album, artist, streaming URL extraction, format deciphering, NewPipeExtractor bridge).
- `:betterlyrics` — Synchronized lyrics provider with syllable-level timing and Romanization support.
- `:kugou` — KuGou music lyrics engine (Traditional and Simplified Chinese support).
- `:lrclib` — LRCLIB open-source synchronized lyrics API client.
- `:lastfm` — Last.fm scrobbler and Now Playing reporter.
- `:kizzy` — Discord RPC (Rich Presence) via WebSocket Gateway.
- `:simpmusic` — Secondary music metadata and recommendation extraction utilities.
- `:canvas` — Spotify/YouTube Canvas animation playback cache and video background playback.

### 3.2 App Package Structure (`app/src/main/kotlin/com/nikhil/yt/`)
- `com.nikhil.yt.App` — Application class (Hilt initialization, image loader cache configuration, locale setup).
- `com.nikhil.yt.MainActivity` — Single activity hosting Compose `NavHost`, edge-to-edge window insets, bottom navigation, and mini-player.
- `com.nikhil.yt.playback` — `MusicService`, `ExoDownloadService`, `PlayerConnection`, queue models, equalizer models, sleep timer.
- `com.nikhil.yt.db` — `MusicDatabase`, `DatabaseDao`, Room entities (Song, Album, Artist, Playlist, Event, Format, Lyrics, LocalItem).
- `com.nikhil.yt.ui.screens` — Home, Search, Library, Playlists, Artist, Album, History, Stats, Charts, Settings.
- `com.nikhil.yt.ui.player` — `BottomSheetPlayer`, `MiniPlayer`, `LyricsScreen`, `Queue`, `Thumbnail`, `PlayerComponents`.
- `com.nikhil.yt.ui.theme` — Material 3 Expressive theme, color extractors (`PlayerColorExtractor`), typography, seed palettes.
- `com.nikhil.yt.ui.component` — Reusable Compose components (`FluidSlidingNavigationBar`, `ChipsRow`, `BottomSheet`, `HideOnScrollFAB`).
- `com.nikhil.yt.together` — Music Together synchronized group listening session (Ktor CIO server and WebSocket client).

---

## 4. Existing Feature Inventory

| Feature | Existing Implementation | Status | Must Preserve? | Audit Notes |
| :--- | :--- | :--- | :--- | :--- |
| **Streaming Playback** | Media3 ExoPlayer + InnerTube stream URL deciphering | Working | **Yes** | Core playback engine. Handles adaptive HLS/DASH/MP4 audio. |
| **Background Playback** | `MusicService` (`MediaLibraryService`, `foregroundServiceType="mediaPlayback"`) | Working | **Yes** | Handles foreground notification, Bluetooth, and lockscreen controls. |
| **MediaSession Integration** | AndroidX `MediaSession`, `MediaSessionCallback`, `MediaButtonReceiver` | Working | **Yes** | Standard Android system controls and automotive compatibility. |
| **Home Feed** | `HomeScreen` + `HomeViewModel` (Quick Picks, Forgotten Favorites, Explore shelves) | Working | **Yes** | Direct equivalent to Kanade Windows Home Dashboard. |
| **Search (Online)** | `OnlineSearchScreen` + `OnlineSearchViewModel` (debounced query, suggestions, filters) | Working | **Yes** | Dual-mode search across songs, videos, albums, artists, and playlists. |
| **Search (Local Library)** | `LocalSearchScreen` + Room FTS queries | Working | **Yes** | Searches local database items instantly. |
| **Now Playing Screen** | `BottomSheetPlayer` (expandable bottom sheet with gesture controls) | Working | **Yes** | Primary surface for Kanade visual redesign (album-art glow, seeker, controls). |
| **Mini-Player** | `MiniPlayer` / `GlassMiniPlayer` | Working | **Yes** | Persistent bar above bottom navigation. |
| **Lyrics & Synchronization** | `LyricsScreen` + `betterlyrics`, `lrclib`, `kugou` | Working | **Yes** | Real-time scrolling lyrics, timestamp click-to-seek, and Romanization. |
| **Queue Management** | `Queue.kt` with Reorderable list (`compose-reorderable`) | Working | **Yes** | Supports YouTube queue, auto-recommendation radio, local mix queue. |
| **Library & Local Music** | `LibraryScreen` (Songs, Artists, Albums, Playlists) + Room DB | Working | **Yes** | Full local SQLite storage for user collections and playback history. |
| **Playlist Management** | Local playlists, YouTube playlist sync, auto-playlists, cache playlists | Working | **Yes** | Creation, drag-and-drop reordering, and cover image support. |
| **Downloads / Offline** | `DownloadUtil` + `ExoDownloadService` (`dataSync`) | Working | **Yes** | Background track downloads with embedded tags and artwork. |
| **Listening Analytics** | `StatsScreen`, `HistoryScreen`, `YearInMusicScreen` | Working | **Yes** | Detailed listening breakdown, top tracks, and history tracking. |
| **Equalizer & Audio FX** | System EQ intent + `EqualizerModels` | Working | **Yes** | Queries system audio effect control panel. |
| **Scrobbling & Integrations** | Last.fm API client + Discord Kizzy RPC | Working | **Yes** | Background scrobbling and Discord Rich Presence. |
| **Music Together** | Ktor embedded CIO server & WebSocket client | Working | **Yes** | Synchronized multi-device listening session. |
| **Settings & Preferences** | AndroidX DataStore (`PreferenceStore`) | Working | **Yes** | Appearance, Audio, Storage, Content, Privacy, and Backup/Restore. |

---

## 5. Technical Baseline & Dependency Versions

### 5.1 Build Configuration
- **Application ID / Namespace:** `com.nikhil.yt` (must remain unchanged per constraints)
- **Compile SDK:** 36
- **Target SDK:** 36
- **Min SDK:** 26 (Android 8.0 Oreo)
- **JVM Toolchain:** Java 21
- **Kotlin:** 2.3.10
- **Android Gradle Plugin (AGP):** 9.1.1
- **Compose Compiler:** Jetpack Compose 1.10.4 / Material 3 1.5.0-alpha09
- **KSP:** 2.3.6

### 5.2 Key Dependencies (`gradle/libs.versions.toml`)
- **Media3 / ExoPlayer:** `1.9.2` (`media3-exoplayer`, `media3-session`, `media3-okhttp`, `media3-ui`, `media3-exoplayer-hls`)
- **Room Database:** `2.8.4` (`room-runtime`, `room-ktx`, `room-compiler`)
- **Hilt Dependency Injection:** `2.59.2` (`hilt-android`, `hilt-compiler`, `hilt-navigation-compose 1.3.0`)
- **Image Loading:** Coil `3.4.0` (`coil-compose`, `coil-network-okhttp`)
- **Color Extraction:** AndroidX Palette `1.0.0` + `com.github.Kyant0:m3color:2025.4` + `io.github.kyant0:backdrop:1.0.6`
- **Networking:** Ktor `3.4.1` (Client & CIO Server), OkHttp
- **UI Utilities:** `squigglyslider:1.0.0`, `compose-shimmer:1.3.3`, `compose-reorderable:3.0.0`
- **DataStore:** `1.2.0`

### 5.3 Host Environment Baseline
- **OS:** Windows 10/11
- **JDK Status:** No `JAVA_HOME` or system `java.exe` in default PATH in the current terminal environment; build verification will require pointing Gradle to a compatible JDK 21 installation or Android Studio embedded JBR.
- **Android SDK:** Not set in environment variable `ANDROID_HOME`; standard Android SDK locations (`%LOCALAPPDATA%\Android\Sdk`) can be configured.

---

## 6. Kanade Windows Design Reference Analysis

From inspection of the reference repository `C:\Users\Siddhartha Naidu\Kanade`:

### 6.1 Color Palette & Visual Language
- **Brand Accent:** Signature warm orange / amber (`#EA580C` primary, `#F97316` hover, `#FB923C` bright accent).
- **Background & Surfaces:**
  - Base Background: Deep charcoal / slate-black (`#0A0A0C` to `#0F0F12`), avoiding harsh flat `#000000` everywhere.
  - Surface Container / Cards: Subtle elevated dark tone (`#16161B` / `#1C1C24`) with thin borders (`#27272E` / 1dp border at 10-15% opacity).
  - High Contrast Surfaces: Floating mini-player and dialogs use layered dark glass or solid elevated containers with gentle corner radii (16dp to 24dp).
- **Ambient Album-Art Lighting:**
  - Kanade's signature visual: soft blurred color halo extracted from cover art rendered behind the player and cards.
  - Svelte implementation (`artcolor.ts` / `artcolor.check.ts`) uses perceived brightness (HSP) and saturation filtering (S: 0.45-0.85, dark target brightness 0.65) to avoid muddy or low-contrast backgrounds.
  - Android adaptation: Leverage AndroidX Palette + Compose `Modifier.blur()` / RenderEffect with low-power fallbacks.

### 6.2 Pre-existing Kanade Android Icons & Brand Assets
In `C:\Users\Siddhartha Naidu\Kanade\src-tauri\icons\android`, production-ready Android launcher icons already exist:
- `mipmap-mdpi/ic_launcher.png`, `ic_launcher_round.png`, `ic_launcher_foreground.png`
- `mipmap-hdpi/ic_launcher.png`, `ic_launcher_round.png`, `ic_launcher_foreground.png`
- `mipmap-xhdpi/ic_launcher.png`, `ic_launcher_round.png`, `ic_launcher_foreground.png`
- `mipmap-xxhdpi/ic_launcher.png`, `ic_launcher_round.png`, `ic_launcher_foreground.png`
- `mipmap-xxxhdpi/ic_launcher.png`, `ic_launcher_round.png`, `ic_launcher_foreground.png`
- `mipmap-anydpi-v26/ic_launcher.xml`
- High-res master icon: `C:\Users\Siddhartha Naidu\Kanade\app-icon.png` (1024x1024) and `docs/kanade_icon.png`.

---

## 7. Required Branding & Identity Changes

| Asset / Location | Current Value | Required Kanade Value | Notes |
| :--- | :--- | :--- | :--- |
| **App Name** (`app_name.xml`) | `Velune` | `Kanade` | User-visible launcher title. |
| **Launcher Icons** (`app/src/main/res/mipmap-*`) | Velune branding | Kanade official mipmap icons | Copy from `Kanade\src-tauri\icons\android`. |
| **Notification Icon** (`AndroidManifest.xml`) | `ic_velune_concept` | Kanade monochrome notification icon | Ensures system playback notifications show Kanade logo. |
| **Splash Screen Theme** (`styles.xml`) | Generic plain white background | Dark-first Kanade splash theme with Kanade branding | Seamless dark startup matching Kanade's aesthetic. |
| **About Screen** (`AboutScreen.kt`) | "VELUNE", links to Velune repository | "KANADE", Kanade branding, "The music player built for people who want to own their listening experience", GitHub link to `Kanade-Windows-Build`, credits to Velune/InnerTune foundation. | Full identity alignment while preserving GPL-3.0 compliance. |
| **Default Accent Color** (`Theme.kt`) | `#ED5564` (Soft Pink/Red) | `#EA580C` (Kanade Warm Orange) | Instantly gives the app Kanade's recognizable brand color. |
| **Branded In-App Strings** (`strings.xml`) | "Velune Canvas", "Velune Music Together", "Star Velune!", etc. | "Kanade Canvas", "Kanade Music Together", "Star Kanade!", etc. | Consistent app-wide terminology. |
| **Settings Screen Titles** | `VeluneSettingsScreen`, `VeluneAccountSettingsScreen` | `KanadeSettingsScreen`, `KanadeAccountSettingsScreen` | Code and title cleanup. |

---

## 8. Protected Features (Do Not Touch Without Approval)

1. **Package ID & Application ID:** `com.nikhil.yt` in `app/build.gradle.kts` and `AndroidManifest.xml`.
2. **Keystore & Signing Config:** `signingConfigs.release` and release keystore settings.
3. **Room Database Schema:** Table definitions, migrations, DAOs, and data structures.
4. **ExoPlayer & Media3 Service Architecture:** `MusicService`, `MediaLibrarySessionCallback`, `ExoDownloadService`.
5. **InnerTube & NewPipeExtractor Network Layer:** Streaming URL extraction, player deciphering, format parsing.
6. **Music Together Protocol:** Ktor CIO server and WebSocket message payload formats.

---

## 9. Phased Implementation Plan

```mermaid
flowchart TD
    P0["Phase 0: Repository Audit & Design Spec<br><b>(COMPLETE)</b>"] --> P1["Phase 1: Kanade Branding & Design System"]
    P1 --> P2["Phase 2: App Shell, Navigation & Mini-Player"]
    P2 --> P3["Phase 3: Home & Search Experience"]
    P3 --> P4["Phase 4: Now Playing & Ambient Lighting"]
    P4 --> P5["Phase 5: Library, Playlists & Queue"]
    P5 --> P6["Phase 6: Synchronized Lyrics & Settings"]
    P6 --> P7["Phase 7: System Integration & Playback Verification"]
    P7 --> P8["Phase 8: Polish, Responsive Testing & Final Documentation"]
```

- **Phase 1: Kanade Branding & Design System**
  - Install Kanade launcher icons across all mipmap densities.
  - Update `app_name.xml` to "Kanade" and branded strings in `strings.xml`.
  - Introduce Kanade theme tokens: Warm Orange (`#EA580C`) default primary, deep charcoal surface elevations, dark-first default theme.
  - Transform `AboutScreen.kt` with Kanade logo, description, links, and foundation credits.
  - Update splash screen styling to dark-first Kanade branding.

- **Phase 2: App Shell, Navigation & Mini-Player**
  - Refine `FluidSlidingNavigationBar` with Kanade accent and active indicators.
  - Polish `MiniPlayer` with album art glow, refined rounded geometry, and smooth expansion to Now Playing.
  - Verify edge-to-edge system bar insets and navigation persistence.

- **Phase 3: Home & Search Experience**
  - Style Home screen shelves: Quick Picks, Forgotten Favorites, and dynamic music categories with Kanade's card styling.
  - Refine Search screen with Kanade search bar styling, clear actions, and category chips.

- **Phase 4: Now Playing & Ambient Lighting**
  - Enhance `BottomSheetPlayer` with Kanade's signature ambient background glow derived from album artwork.
  - Apply Kanade rounded corners, sleek typography, seek bar styling, and playback controls.

- **Phase 5: Library, Playlists & Queue**
  - Refine Library lists, grid layouts, and playlists with consistent surface cards and artwork fallbacks.
  - Polish the drag-and-drop Queue UI.

- **Phase 6: Synchronized Lyrics & Settings**
  - Refine `LyricsScreen` with full-screen theater styling inspired by Kanade's synced lyrics view.
  - Clean up Settings categories, toggles, and remove any leftover Velune branding in preferences.

- **Phase 7: System Integration & Playback Hardening**
  - Verify foreground service playback, media notification, lockscreen controls, and Bluetooth routing.

- **Phase 8: Polish, Testing & Final Documentation**
  - Verify responsive layouts across screen sizes, accessibility semantics, and write `IMPLEMENTATION_LOG.md`.

---

## 10. Risks & Mitigations

1. **Blur Performance on Low-End Devices:**
   - *Risk:* Excessive Compose runtime blur on older Android versions can drop frame rates.
   - *Mitigation:* Respect existing `DisableBlurKey` preference, use hardware-accelerated RenderEffect on Android 12+ (API 31+), and fall back to radial gradient tinting on older/low-power devices.
2. **Palette Extraction Overhead:**
   - *Risk:* Re-decoding bitmaps on the main thread causes stutter during song transitions.
   - *Mitigation:* Cache extracted palettes by artwork URL/key, perform extraction on `Dispatchers.Default`, and reuse cached swatches.
3. **Preserving License & Foundation Credits:**
   - *Risk:* Modifying branding must not infringe upstream licensing.
   - *Mitigation:* Preserve GPL-3.0 license headers, copyright notices, and clearly acknowledge Velune and InnerTune in the About screen and README.
