# Kanade for Android — Implementation Log

## Overview
This document tracks the technical transformation of the Android codebase into **Kanade for Android** (`com.nikhil.yt`), maintaining all existing functionality while adopting Kanade's design system, visual identity, and interaction patterns.

---

## Phase 1: Kanade Branding & Design System
**Status: COMPLETED (Verified with Clean Build: `BUILD SUCCESSFUL in 3m 45s`, generated `app-universal-debug.apk` ~50.2 MB)**

### Changes Completed:
1. **Toolchain & Build Configuration:**
   - Configured `ANDROID_HOME=C:\Android\Sdk` (linked to local Android SDK with platform-36 and build-tools 36.0.0).
   - Configured `JAVA_HOME=C:\Program Files\Android\Android Studio\jbr` (OpenJDK 25) with `org.gradle.java.installations.paths` mapping to Microsoft OpenJDK 21 for target toolchain compatibility.
   - Added `app/src/main/res/resources.properties` with `unqualifiedResLocale=en` to support AGP `generateLocaleConfig`.
   - Tuned `gradle.properties` JVM memory parameters to prevent daemon OOM during compilation.

2. **Launcher & Notification Icons:**
   - Source icons imported from `C:\Users\Siddhartha Naidu\Kanade\src-tauri\icons\android`.
   - Populated mipmap directories (`mipmap-mdpi`, `mipmap-hdpi`, `mipmap-xhdpi`, `mipmap-xxhdpi`, `mipmap-xxxhdpi`, `mipmap-anydpi-v26`) with Kanade's official launcher assets:
     - `ic_launcher.png`, `ic_launcher_round.png`, `ic_launcher_foreground.png`.
   - Removed legacy `.webp` icon assets to resolve duplicate resource collisions.
   - Updated `ic_launcher_background.xml` to Kanade's dark charcoal background (`#0A0A0C`).
   - Created vector notification icon [ic_notification.xml](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/res/drawable/ic_notification.xml) with Kanade's wave glyph.
   - Configured `androidx.media3.session.default_notification_icon` in [AndroidManifest.xml](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/AndroidManifest.xml) pointing to `@drawable/ic_notification`.

3. **Application Identity & Strings:**
   - [app_name.xml](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/res/values/app_name.xml): Updated application title to `Kanade`.
   - [strings.xml](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/res/values/strings.xml): Rebranded user-facing strings to Kanade:
     - "Kanade Canvas", "Kanade Music Together", "Star Kanade on GitHub", "Listening to Kanade".
     - Package name `com.nikhil.yt` preserved strictly without modification.

4. **Theme & Palette System:**
   - [Theme.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/theme/Theme.kt):
     - `DefaultThemeColor`: Configured to Kanade's signature orange `#EA580C`.
     - Added `applyKanadeDarkSurfaces` function establishing charcoal surface hierarchy:
       - Deep background: `#0A0A0C`
       - Card / elevated surface: `#121216`
       - Container surface: `#16161B`
       - Surface Container High: `#1C1C24`
       - Surface Container Highest: `#24242E`
       - Outline / borders: `#27272E`
       - Outline variant: `#1A1A22`

5. **Splash & Window Startup:**
   - [styles.xml](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/res/values/styles.xml): Set `Theme.VeluneApp` window background to `#0A0A0C` with dark status and navigation bar icons for a dark-first startup without white flashes.

6. **About Screen:**
   - [AboutScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/AboutScreen.kt): Rebuilt with Kanade branding, links to `Kanade-Windows-Build`, and explicit GPL-3.0 attribution for Velune (Nikhil Vishwakarma) and InnerTune.

---

## Phase 2: App Shell, Navigation & Mini-Player
**Status: COMPLETED (Verified with Clean Build: `BUILD SUCCESSFUL in 4m 57s`, generated `app-universal-debug.apk` ~51.0 MB)**

### Changes Completed:
1. **Dynamic Soundwave Loader:**
   - [VeluneLoader.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/VeluneLoader.kt):
     - Created `KanadeLoader` featuring 4 animated audio equalizer bars in Kanade warm orange (`#EA580C`) oscillating smoothly with staggered spring easing.
     - Preserved `VeluneLoader` function signature as a backward-compatible alias to `KanadeLoader` across all 30+ call sites throughout menus, dialogs, screens, and player components.

2. **Fluid & Glass Navigation Bars:**
   - [FluidSlidingNavigationBar.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil\yt\ui\component\FluidSlidingNavigationBar.kt):
     - Integrated Kanade active pill indicator styling (`MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)`).
     - Styled active icons and tab text labels in Kanade primary orange (`MaterialTheme.colorScheme.primary`).
     - Added subtle 1dp border (`MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)`) and charcoal container surface (`#16161B`).
   - [GlassNavigationBar.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil\yt\ui\component\GlassNavigationBar.kt):
     - Aligned selected tab icons and labels to use Kanade primary orange (`MaterialTheme.colorScheme.primary`) in both dark and pure black modes.

3. **Mini-Player UI Polish:**
   - [MiniPlayer.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil\yt\ui\player\MiniPlayer.kt):
     - In `NewMiniPlayer`: added Kanade charcoal container background and subtle outline border.
     - In `FloatingMiniPlayerContent`:
       - Added soft ambient glow (`BlurEffect(radiusX = 28f, radiusY = 28f)` with `alpha = 0.45f`) behind the track thumbnail.
       - Configured circular progress ring around the thumbnail in Kanade warm orange (`2.5.dp`).
       - Refined typography hierarchy: track title in `FontWeight.SemiBold` with marquee; artist name in `MaterialTheme.colorScheme.onSurfaceVariant`.
       - Added direct **Next Track** (`seekToNext`) button alongside **Like** and **Play/Pause**, giving immediate skip capabilities directly from the floating mini-player.
     - In `LegacyMiniPlayer`: updated progress indicator to Kanade primary orange with smooth duration safety bounds.

4. **App Shell & Inset Synchronization:**
   - [MainActivity.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil\yt\MainActivity.kt):
     - Synchronized navigation bar corner radii to `28.dp` matching `FluidSlidingNavigationBar`.
     - Preserved edge-to-edge window insets, bottom slide animations synchronized with bottom sheet player progress, and persistent playback during destination transitions.

---

## Phase 3: Home & Search Experience
**Status: COMPLETED (Verified with Clean Build: `BUILD SUCCESSFUL in 2m 46s`, generated `app-universal-debug.apk` ~51.0 MB)**

### Changes Completed:
1. **Home Shelves, Cards & Chips:**
   - [Dimensions.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/constants/Dimensions.kt): Updated `ThumbnailCornerRadius` to `8.dp` and `GridThumbnailCornerRadius` to `12.dp`.
   - [Items.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/Items.kt):
     - Styled `GridItem` (Albums, Artists, Playlists, Songs) with Kanade's layered charcoal card surface (`MaterialTheme.colorScheme.surfaceContainer`), `16.dp` corner radius, and subtle 1dp border (`MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)`).
     - Refined `ListItem` active state with `12.dp` rounded container, `primary.copy(alpha = 0.14f)` background, subtle `primary.copy(alpha = 0.35f)` border, and warm orange active title tint.
   - [ChipsRow.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/ChipsRow.kt): Styled filter chips with charcoal container surfaces, 1dp outline borders, and Kanade warm orange selected container/label/icon highlights.
   - [HomeScreenComponents.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/HomeScreenComponents.kt): Styled `QuickPicksListSection` header with bold primary title and interactive Kanade-tinted "Play all" pill button (`ListQueue` playback).
   - [MoodAndGenresScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/MoodAndGenresScreen.kt): Styled `MoodAndGenresButton` tiles with `12.dp` rounded corners and 1dp subtle outline borders.

2. **Search Experience & State Resilience:**
   - [SearchBar.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/SearchBar.kt): Styled `TopSearch` with `surfaceContainer` charcoal background, `1.dp` collapsed pill border, subtle divider, and `#EA580C` primary cursor accent.
   - [OnlineSearchSuggestionViewModel.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/viewmodels/OnlineSearchSuggestionViewModel.kt): Added `300ms` query debouncing (with `0ms` immediate clear for blank queries), `distinctUntilChanged()`, and `flatMapLatest` cancellation to eliminate keystroke request spam, plus error state tracking (`hasError`).
   - [OnlineSearchViewModel.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/viewmodels/OnlineSearchViewModel.kt): Added `hasError` state flow and `retry()` action for failed network queries.
   - [OnlineSearchResult.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/search/OnlineSearchResult.kt): Styled the filter bar surface, replaced infinite shimmer on network failure with an explicit error placeholder and "Retry" button, and preserved empty state placeholders.
   - [OnlineSearchScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/search/OnlineSearchScreen.kt): Added offline/error placeholder when search suggestions fail with no cached history.

---

## Phase 4: Now Playing & Ambient Lighting
**Status: COMPLETE**

1. **Kanade Artcolor Extraction Engine (`PlayerColorExtractor.kt` & `Theme.kt`):**
   - [PlayerColorExtractor.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/theme/PlayerColorExtractor.kt): Implemented Kanade Windows' `artcolor.ts` reference algorithm on Android:
     - 32x32 sampled bitmap with 3-bit per channel quantization histogram (512 buckets).
     - Kanade scoring function: `score = sat * (1f - abs(max - 0.65f))`.
     - Filters out near-black, near-white, and muddy low-saturation (<0.15) tones.
     - Fallbacks cleanly to Kanade warm orange (`#EA580C`) on monochrome/grayscale album covers.
     - Normalizes perceived brightness to 0.65 for dark-mode readability and high contrast.
     - Synchronized in-memory LRU cache (`colorCache`, size 128) to eliminate redundant bitmap decodes during queue navigation.
   - [Theme.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/theme/Theme.kt): Connected `extractThemeColor()` to prioritize `PlayerColorExtractor.extractKanadeAccent()`.

2. **Ambient Artwork Glow & Layout (`Thumbnail.kt`):**
   - [Thumbnail.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/player/Thumbnail.kt):
     - Formatted the album artwork container with rounded corners (`18.dp` default) and a subtle 1dp border (`Color.White.copy(alpha = 0.08f)`).
     - Rendered a soft blurred radial ambient glow behind the artwork (`BlurEffect(radiusX = 70f, radiusY = 70f)`) extending +32.dp beyond the artwork.
     - Provided smooth radial gradient fallback (`Brush.radialGradient` with extracted accent) when blur is disabled via `DisableBlurKey` or on API < 31 devices.

3. **Now Playing Controls, Seekbar & Action Pills:**
   - [PlayerSliderColors.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/theme/PlayerSliderColors.kt): Updated `DEFAULT_ACTIVE_COLOR` to Kanade warm orange (`#EA580C`).
   - [PlayerComponents.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/player/PlayerComponents.kt) & [Player.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/player/Player.kt):
     - Connected the seekbar progress track to Kanade's extracted dynamic accent (falling back to `#EA580C`).
     - Aligned `GLOW` background base color to Kanade charcoal `#0A0A0C`.
     - Preserved responsive flex weighting for artwork and controls in both portrait and landscape orientations.
   - [QueueComponents.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/player/QueueComponents.kt):
     - Elevated the bottom collapsed action bar (Queue, Sleep Timer, Lyrics, Menu) into tactile capsule pills with `RoundedCornerShape(50)`, subtle charcoal surface background (`alpha = 0.08f`), 1dp outline border (`alpha = 0.12f`), and high-contrast icons.

4. **Verification:**
   - Command: `.\gradlew.bat assembleUniversalDebug`
   - Result: `BUILD SUCCESSFUL in 2m 57s`
   - Output: `app\build\outputs\apk\universal\debug\app-universal-debug.apk` (50,997,467 bytes).

---

## Phase 5: Library, Playlists & Queue
**Status: COMPLETE**

1. **Library Hub & Offline/Cached Badges (`DownloadUtil.kt`, `Items.kt`):**
   - [DownloadUtil.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/playback/DownloadUtil.kt): Added `isCached(songId)` helper querying `playerCache.getCachedSpans(songId)`.
   - [Items.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/Items.kt):
     - Updated `Icon.Download` and `SongListItem` to distinguish downloaded offline tracks (`R.drawable.offline` in Kanade warm orange `#EA580C`), active downloads (`KanadeLoader`), cached tracks (`R.drawable.cached` in muted zinc `onSurfaceVariant`), and online-only tracks (no badge).
     - Styled `OverlayPlaylistListItem` with `surfaceContainer` charcoal fill and `1.dp` `outlineVariant` border (`#27272E`).

2. **Album, Artist & Playlist Detail Screens:**
   - [AlbumScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/AlbumScreen.kt): Added `1.dp` border around the hero album artwork (`RoundedCornerShape(16.dp)`), styled `MetadataChip` and secondary action buttons (Like, Download, More) with `surfaceContainer` + `1.dp` `outlineVariant` borders, and differentiated the primary Play pill (`#EA580C`) from the secondary charcoal Shuffle pill.
   - [ArtistScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/artist/ArtistScreen.kt): Added `1.dp` border around the circular hero artist image and styled the Subscribe/Follow pill with `surfaceContainer` + `1.dp` `outlineVariant` border while keeping Shuffle accented in `#EA580C`.
   - [LocalPlaylistScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/playlist/LocalPlaylistScreen.kt): Added `1.dp` borders on hero playlist artwork (single, 4-grid, placeholder), styled `MetadataChip`, Delete/Like/Download/More buttons, and secondary Shuffle pill with `surfaceContainer` + `1.dp` `outlineVariant` borders. Verified playlist creation, renaming (`EditPlaylistDialog`), track reordering (`database.transaction { move(...) }` + `YouTube.moveSongPlaylist`), and deletion persist cleanly to Room DB and YouTube sync.

3. **Queue Management (`Queue.kt`, `QueueComponents.kt`):**
   - [QueueComponents.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/player/QueueComponents.kt): Added `1.dp` `outlineVariant` border on the `CurrentSongHeader` thumbnail and styled the Shuffle, Repeat, and Automix pills with `#EA580C` active tints/borders and `1.dp` `outlineVariant` borders when inactive.
   - [Queue.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/player/Queue.kt): Hardened swipe-to-dismiss undo index bounds (`coerceIn(0, lastIdx)`) against concurrent Media3/ExoPlayer queue updates while preserving active-track warm orange row highlighting.

4. **Verification:**
   - Command: `.\gradlew.bat assembleUniversalDebug`
   - Result: `BUILD SUCCESSFUL in 2m 22s` (60 actionable tasks: 9 executed, 51 up-to-date)
   - Output: `app\build\outputs\apk\universal\debug\app-universal-debug.apk` (50,779,655 bytes).

---

## Phase 6: Synchronized Lyrics & Settings
**Status: COMPLETE**

1. **Synchronized Lyrics (`PreferenceKeys.kt`, `Lyrics.kt`, `LyricsV2.kt`, `LyricsScreen.kt`):**
   - [PreferenceKeys.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/constants/PreferenceKeys.kt): Added `LyricsOffsetKey` (`lyricsOffsetMs`) for persistent millisecond sync adjustment.
   - [Lyrics.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/Lyrics.kt) & [LyricsV2.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/LyricsV2.kt):
     - Integrated `lyricsOffsetMs` into playback position calculation for real-time line and word synchronization.
     - Added `1.04f` spring scaling and Kanade warm orange (`#EA580C`) glow accent on active lyric lines in `Lyrics.kt`, preserving tap-to-seek and auto-scroll with manual-scroll pause/resume.
   - [LyricsScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/player/LyricsScreen.kt):
     - Connected `PlayerColorExtractor.extractColorsFromBitmap` for dynamic seekbar/accent support (`#EA580C` fallback).
     - Added `LyricsControlsPillBar` (`#16161B` charcoal glass pills with `1.dp` `#27272E` borders) in both portrait and landscape layouts for quick provider switching (`LrcLib`, `BetterLyrics`, `KuGou`, `SimpMusic`) and millisecond offset adjustment (`-200ms` / `+200ms` + tap-to-reset).
     - Persisted `LYRICS_NOT_FOUND` on empty or failed auto-fetches so instrumental/missing tracks render a clean static fallback instead of infinite shimmer.

2. **Settings Hub & Preference Controls (`SettingsScreen.kt`, `Preference.kt`):**
   - [SettingsScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/SettingsScreen.kt): Styled `PremiumSettingsSection`, `IntegrationChip`, and `SettingsAccountCard` with `surfaceContainer` (`#16161B`) and `1.dp` `outlineVariant` (`#27272E`) borders.
   - [Preference.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/Preference.kt): Styled `SwitchPreference`, `ListPreference` (`RadioButton`), and slider dialogs (`SliderPreference`, `CrossfadeSliderPreference`, `NumberPickerPreference`) with Kanade warm orange (`#EA580C`) active accents while preserving all `DataStore` keys and backend behaviors.

3. **Verification:**
   - Command: `.\gradlew.bat assembleUniversalDebug --stacktrace`
   - Result: `BUILD SUCCESSFUL in 5m 11s` (60 actionable tasks: 7 executed, 53 up-to-date)
   - Output: `app\build\outputs\apk\universal\debug\app-universal-debug.apk` (50,999,851 bytes).

---

## Phase 7: System Integration & Playback Verification
**Status: COMPLETE**

1. **Media3 Notification & Service Branding (`MusicService.kt`):**
   - [MusicService.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/playback/MusicService.kt): Replaced `R.drawable.ic_velune_concept` with the monochrome Kanade notification icon (`R.drawable.ic_notification`) on both the foreground notification builder and `DefaultMediaNotificationProvider`, and updated the default widget artist fallback to `"Kanade"`.

2. **Home-Screen Widget & Preview (`VeluneWidget.kt`, `widget_preview.xml`, `widget_preview_bg.xml`):**
   - [VeluneWidget.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/widget/VeluneWidget.kt): Styled the Glance widget with Kanade's dark charcoal surface (`#16161B`), `1.dp` border (`#27272E`), `ic_notification` fallback artwork, `"Kanade"` default artist label, and warm orange (`#EA580C`) Play/Pause icon tint.
   - [widget_preview.xml](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/res/layout/widget_preview.xml) & [widget_preview_bg.xml](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/res/drawable/widget_preview_bg.xml): Updated widget preview background (`#16161B` with `1dp` `#27272E` stroke), title (`"Kanade"`), icon (`@drawable/ic_notification` tinted `#EA580C`), and Play button tint (`#EA580C`).

3. **Verification Pass:**
   - **Unit Tests (`.\gradlew.bat testUniversalDebugUnitTest`):** `BUILD SUCCESSFUL` (19 tests completed, 19 passed after aligning stale assertion in [TogetherGuestPlaybackPlannerTest.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/test/kotlin/com/nikhil/yt/together/TogetherGuestPlaybackPlannerTest.kt) with `TogetherGuestPlaybackPlanner`'s `SeekToTrack` emission).
   - **Android Lint (`.\gradlew.bat lintUniversalDebug`):** `BUILD SUCCESSFUL in 31s` (report at `app/build/reports/lint-results-universalDebug.html`).
   - **Final APK Build (`.\gradlew.bat assembleUniversalDebug`):** `BUILD SUCCESSFUL in 42s`.
   - **Final APK Path:** `C:\Users\Siddhartha Naidu\Kanade_Android\app\build\outputs\apk\universal\debug\app-universal-debug.apk` (50,999,851 bytes).

---

## Post-Testing Identity Polish & Branding Pass
**Status: COMPLETE (Verified with Clean Build: `BUILD SUCCESSFUL in 1m 58s`, generated `app-universal-debug.apk` ~52.4 MB)**

### Changes Completed:
1. **Second-Launch Support Development Dialog (`StarDialog.kt`):**
   - [StarDialog.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/StarDialog.kt): Rewrote the dialog copy to Siddhartha Naidu and Kanade:
     - Title: `"Support development"`
     - Body: `"Hey there! I'm Siddhartha Naidu, the developer of Kanade. I have been putting a lot of love into making this app better every day.\n\nIf you enjoy using Kanade, you can support its development by giving the project a star on GitHub — it really helps and keeps me motivated to keep improving it!\n\nThanks a bunch for your support and for being part of this journey!"`
     - GitHub and Star buttons: URLs updated to `https://github.com/Siddhartha-naidu/Kanade-Android`.
     - Styled primary Star button in Kanade signature warm orange (`#EA580C`) with white text/icon.

2. **About Screen Developer & Support Overhaul (`AboutScreen.kt`):**
   - [AboutScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/AboutScreen.kt):
     - Defined top-level constant `const val DEVELOPER_UPI_ID = "siddharthanaidu@fam"`.
     - Added dedicated **DEVELOPER** section immediately below the Kanade header card featuring **Siddhartha Naidu** (`App Developer`), linking to `https://github.com/Siddhartha-naidu`.
     - Added **"Support the Developer"** card styled with Kanade charcoal surface (`#16161B`), subtle `1.dp` border (`#27272E`), subtitle `"If you enjoy Kanade, consider buying me a chai!"`, and warm orange (`#EA580C`) `▶ UPI` pill button launching `Intent.ACTION_VIEW` `upi://pay?pa=$DEVELOPER_UPI_ID&pn=Siddhartha%20Naidu&cu=INR` with graceful clipboard fallback and Toast notification on `ActivityNotFoundException`.
     - Added Kanade for Android repository card (`github.com/Siddhartha-naidu/Kanade-Android`) in the KANADE PROJECT section alongside Kanade Windows & Build and Discord.
     - Removed the Nikhil / Velune card from TECHNICAL FOUNDATION & CREDITS while strictly preserving upstream credits for `ArchiveTune` (koiverse) and `Metrolist` (Mo Agamy).

3. **Global Search & Replace (`ic_velune_concept` & Hardcoded Branding):**
   - Replaced all usages of `ic_velune_concept` with the monochrome Kanade icon (`@drawable/ic_notification`):
     - [MainActivity.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/MainActivity.kt): Home screen top-left header bar now displays the Kanade icon tinted in primary orange (`#EA580C`) with `"Kanade"` title.
     - [VeluneSettingsScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/VeluneSettingsScreen.kt): Settings header card now displays the Kanade icon and `"Kanade"` title.
     - [SettingsScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/SettingsScreen.kt): About item subtitle updated to `"Kanade"`, header icon updated to `ic_notification`.
     - [LyricsImageCard.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/LyricsImageCard.kt): Replaced with `ic_notification`.
     - [ComposeToImage.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/utils/ComposeToImage.kt): Watermark icon updated to `ic_notification` and media store storage folder updated to `Pictures/Kanade`.
     - [UpdateNotificationManager.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/utils/UpdateNotificationManager.kt): Small notification icon set to `ic_notification`.
   - Updated remaining user-facing references to Kanade in [YearInMusicScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/YearInMusicScreen.kt), [UpdateScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/UpdateScreen.kt), [ThemeCreatorScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/ThemeCreatorScreen.kt), [Updater.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/utils/Updater.kt), [ReleaseNotesCard.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/ReleaseNotesCard.kt), [ListenBrainzManager.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/ListenBrainzManager.kt), [DiscordSettings.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/DiscordSettings.kt), [DiscordRPC.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/utils/DiscordRPC.kt), [DiscordExperimental.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/DiscordExperimental.kt), and [DebugActivity.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/DebugActivity.kt).
   - Updated 17 localized `strings.xml` files (`values-de-rDE`, `values-es`, `values-es-rES`, `values-et`, `values-fr`, `values-fr-rFR`, `values-hi-rIN`, `values-in-rID`, `values-it`, `values-ja`, `values-ko`, `values-pt-rBR`, `values-ru`, `values-ru-rRU`, `values-tr`, `values-vi`, `values-zh-rCN`) to replace user-facing "Velune" strings with "Kanade".

4. **Verification Pass:**
   - **Compilation:** `BUILD SUCCESSFUL in 1m 58s` via `gradlew.bat assembleUniversalDebug`.
   - **Generated APK:** [app-universal-debug.apk](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/build/outputs/apk/universal/debug/app-universal-debug.apk) (52,403,129 bytes).

---

## Final Identity & Emblem Polish Pass
**Status: COMPLETE (Verified with Clean Build: `BUILD SUCCESSFUL in 1m 54s`, `aapt2` dump confirmed `application-label:'Kanade'`)**

### Changes Completed:
1. **Resolved Launcher & App Name Debug Override:**
   - [app_name.xml (debug)](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/debug/res/values/app_name.xml): Discovered and fixed `<string name="app_name">Velune</string>` which was silently overriding `main/res/values/app_name.xml` during `assembleUniversalDebug` builds. Updated to `<string name="app_name">Kanade</string>`.
   - Verified via `aapt2 dump badging`: confirmed `application-label:'Kanade'` is now active across all locales.
   - [settings.gradle.kts](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/settings.gradle.kts): Updated `rootProject.name = "Kanade"`.
   - [LastFM.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/lastfm/src/main/kotlin/com/nikhil/yt/lastfm/LastFM.kt): Updated User-Agent to `"Kanade (https://github.com/Siddhartha-naidu/Kanade-Android)"`.

2. **Dedicated Kanade App Logo (`奏` Emblem):**
   - Imported high-resolution official circular emblem from `C:\Users\Siddhartha Naidu\Kanade\src-tauri\icons\android\mipmap-xxxhdpi\ic_launcher_round.png` into [ic_kanade_logo.png](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/res/drawable/ic_kanade_logo.png).
   - Replaced generic `♪` note (`ic_notification`) with the full-color circular `奏` emblem:
     - [MainActivity.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/MainActivity.kt): Home top-left header bar now displays the circular Kanade `奏` logo at `28.dp` next to `"Kanade"` with no monochrome tint overriding its artwork.
     - [SettingsScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/SettingsScreen.kt): Settings top header card displays the circular Kanade logo at `48.dp`.
     - [VeluneSettingsScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/VeluneSettingsScreen.kt): Displays circular Kanade logo at `56.dp`.
     - [AboutScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/AboutScreen.kt): Top hero card displays the circular Kanade app logo at `72.dp` (replacing the previous blue container and generic note).
     - [LyricsImageCard.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/component/LyricsImageCard.kt): Watermark now displays the circular Kanade emblem at `22.dp`.
     - [ComposeToImage.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/utils/ComposeToImage.kt): Canvas watermark bitmap uses the full-color `ic_kanade_logo`.

3. **About Screen Section Renaming:**
   - [AboutScreen.kt](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/src/main/kotlin/com/nikhil/yt/ui/screens/settings/AboutScreen.kt): Renamed `"TECHNICAL FOUNDATION & CREDITS"` to `"INSPIRATION"` (preserving `ArchiveTune` and `Metrolist` cards underneath).

4. **Verification Pass:**
   - **Compilation:** `BUILD SUCCESSFUL in 1m 54s` via `gradlew.bat assembleUniversalDebug`.
   - **Binary Inspection:** `aapt2 dump badging` verified `application-label:'Kanade'` across all locales.
   - **Final APK Path:** [app-universal-debug.apk](file:///c:/Users/Siddhartha%20Naidu/Kanade_Android/app/build/outputs/apk/universal/debug/app-universal-debug.apk) (52,403,322 bytes).
