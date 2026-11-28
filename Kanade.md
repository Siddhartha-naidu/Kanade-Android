# Kanade-Android Music Player

## Complete Project Blueprint and Antigravity Build Instructions

> **Project goal:** Transform the existing Velune Android music-player
> project into a polished, native Android experience inspired by
> Kanade's visual design language, while retaining Velune's Android
> architecture and working music functionality.
>
> **Core principle:** Kanade is the visual and interaction reference.
> Velune is the Android engineering foundation. The result must be a
> native Android app---not a desktop UI copied onto a phone.

------------------------------------------------------------------------

## 1. Product vision

Build a premium-feeling Android music player branded as **Kanade** with:

-   A cohesive, dark-first interface.
-   Album-art-driven ambient lighting and blurred colour gradients.
-   A distinctive home screen and search experience.
-   An immersive Now Playing screen.
-   Smooth, restrained animations and transitions.
-   A polished mini-player and bottom navigation.
-   Complete library, playlist, queue, lyrics, download, and settings
    experiences.
-   Reliable background playback, media controls, and Android lifecycle
    behaviour.

The interface should feel atmospheric, responsive, modern, and
music-focused. Avoid visual clutter, excessive glow, random gradients,
and animation that harms readability or performance.

### Product identity & branding

-   **Visible App Identity:** Rebrand the user-facing application name (`app_name` in `strings.xml`), launcher icon, splash screen, About screen, and UI branding to **Kanade**.
-   **Technical Package Identity:** Preserve the existing Velune `applicationId`, Gradle namespace, signing configuration, and Git remotes during initial development so the build, Media3 services, and Room database do not break. Ask the repository owner explicitly before altering `applicationId` or package paths.
-   **Open-Source Attribution:** Both Velune (`nikhilvishwakarma00/Velune`) and its upstream foundations are licensed under **GPL-3.0**. In the **About / Open-Source Licenses** screen, explicitly credit **Velune** (by Nikhil Vishwakarma) as the Android engineering foundation and preserve all required GPL-3.0 copyright and license notices.

### Design reference and implementation boundary

-   Reference repository:
    `https://github.com/Siddhartha-naidu/Kanade-Windows-Build`
-   Android foundation: `https://github.com/nikhilvishwakarma00/Velune`

Study the Kanade repository for visible design patterns, layout
hierarchy, visual effects, interaction ideas, and product behaviour.
Study Velune for Android implementation, playback, networking,
persistence, lyrics, and existing features.

Do not copy desktop-only implementation code into Android. Recreate
suitable visual patterns with Jetpack Compose and Android-native APIs.
Respect the licenses and attribution requirements of both projects and
every dependency. Before reusing code or assets, inspect their licenses
and provenance. Preserve required copyright and license notices.
------------------------------------------------------------------------

## 2. Non-negotiable engineering rules

Antigravity must follow these rules throughout the project:

1.  **Inspect before editing.** Read the complete repository structure,
    README, Gradle files, version catalog, manifest, navigation, theme,
    playback service, database, network layer, and existing screens
    before changing code.
2.  **Do not rebuild working features unnecessarily.** Keep Velune's
    existing playback and data layers unless inspection reveals a
    concrete defect.
3.  **Do not replace real functionality with mock data.** Fake songs,
    fake search results, fake lyrics, fake downloads, and placeholder
    buttons are not acceptable in production flows.
4.  **Do not silently remove features.** Create a feature inventory and
    preserve existing working functionality.
5.  **Do not invent APIs.** Confirm the current implementation and API
    contracts before changing networking or InnerTube behaviour.
6.  **Do not commit secrets.** No API keys, tokens, signing credentials,
    private endpoints, or personal data in source control.
7.  **Do not weaken Android security.** Keep network security,
    permissions, exported components, storage access, and
    foreground-service declarations correct.
8.  **Keep the app buildable.** Make small changes, compile frequently,
    and fix errors before moving to the next phase.
9.  **Test on multiple screen sizes.** Support small phones, large
    phones, portrait, landscape where practical, system font scaling,
    and edge-to-edge insets.
10. **Respect accessibility.** Add content descriptions, adequate touch
    targets, readable contrast, semantic labels, and reduced-motion
    consideration.
11. **Use stable dependencies.** Prefer versions already used by the
    repository. Upgrade only when needed, and explain why.
12. **No destructive Git operations.** Never force-push, reset, delete
    branches, overwrite user work, or change remotes without explicit
    permission.
13. **Keep a change log.** At the end of each phase, report files
    changed, features completed, tests run, known issues, and next
    steps.
14. **Never claim success without evidence.** Report actual build/test
    output and distinguish tested behaviour from unverified behaviour.

------------------------------------------------------------------------

## 3. Repository reconnaissance --- do this first

Before implementation, inspect the checked-out project and produce
`PROJECT_AUDIT.md`.

### 3.1 Inspect the project

Identify:

-   Root project structure and modules.
-   `settings.gradle` / `settings.gradle.kts`.
-   Root and module `build.gradle` files.
-   `gradle/libs.versions.toml`, if present.
-   `AndroidManifest.xml`.
-   Application ID, namespace, min SDK, target SDK, compile SDK.
-   Kotlin, Compose, Android Gradle Plugin, Gradle, Java/JDK versions.
-   Existing navigation framework and route definitions.
-   Existing theme, typography, colour system, icons, and reusable
    components.
-   ViewModels, repositories, use cases, dependency injection, and state
    management.
-   Media3 / ExoPlayer setup and playback service.
-   Audio focus, notification, media session, headset/Bluetooth
    handling.
-   InnerTube / YouTube Music network layer.
-   Search, home feed, artist, album, playlist, and track models.
-   Room entities, DAOs, migrations, and database version.
-   Download/offline cache implementation and storage strategy.
-   Lyrics providers and synchronisation implementation.
-   Settings and DataStore/preferences.
-   Tests, CI, build variants, signing setup, and release workflow.

### 3.2 Build baseline

Before editing:

-   Run the repository's documented Gradle build.
-   Run existing unit tests and lint/check tasks where configured.
-   Record current failures separately from failures introduced later.
-   Install and launch the existing app if an emulator/device is
    available.
-   Capture screenshots of the current major screens if possible.

Do not "fix" unrelated baseline failures without documenting them and
confirming that the fix is in scope.

### 3.3 Create a feature inventory

Create a table in `PROJECT_AUDIT.md`:

  Feature                    Existing implementation   Status                       Must preserve?   Notes
  -------------------------- ------------------------- ---------------------------- ---------------- -------
  Streaming playback         Inspect                   Working / Partial / Broken   Yes              
  Background playback        Inspect                                                Yes              
  Search                     Inspect                                                Yes              
  Home feed                  Inspect                                                Yes              
  Library                    Inspect                                                Yes              
  Playlists                  Inspect                                                Yes              
  Queue                      Inspect                                                Yes              
  Downloads/offline          Inspect                                                Yes              
  Lyrics                     Inspect                                                Yes              
  Artist/album pages         Inspect                                                Yes              
  Equalizer/audio effects    Inspect                                                Yes              
  Crossfade/gapless          Inspect                                                Yes              
  Discord/scrobbling/stats   Inspect                                                If present       
  Settings                   Inspect                                                Yes              

Only mark a feature as working after verifying its code path and, where
possible, exercising it in the app.

### 3.4 Audit deliverable

`PROJECT_AUDIT.md` must contain:

-   Current architecture diagram (Mermaid is acceptable).
-   Module and package map.
-   Existing feature inventory.
-   Current build/test baseline.
-   Existing dependencies and versions.
-   Risks and compatibility constraints.
-   Proposed files/components to modify.
-   Features that must not be touched.

**Stop and report the audit before major refactoring.** Do not proceed
with a speculative rewrite.

------------------------------------------------------------------------

## 4. Target technical architecture

Use the existing Velune stack as the baseline. Match actual repository
versions and patterns rather than blindly introducing a second
architecture.

  -----------------------------------------------------------------------
  Layer                   Preferred technology    Responsibility
  ----------------------- ----------------------- -----------------------
  Language                Kotlin                  Main application
                                                  language

  UI                      Jetpack Compose         Native Android UI

  Design system           Material 3, customised  Components, themes,
                                                  accessibility

  Playback                AndroidX Media3 /       Audio playback and
                          ExoPlayer               media session

  Architecture            Existing MVVM /         UI state and business
                          repository pattern      logic

  Async                   Kotlin Coroutines +     Background work and
                          Flow                    observable state

  Dependency injection    Hilt, if already        Dependency graph
                          integrated              

  Local database          Room                    Library, history,
                                                  playlists, cached
                                                  metadata

  Preferences             DataStore or existing   Settings and user
                          solution                preferences

  Networking              Existing Ktor /         Music catalogue and
                          Retrofit setup          provider requests

  Images                  Existing image loader   Artwork loading and
                          (e.g. Coil if already   caching
                          used)                   

  Background tasks        Existing service /      Playback and deferrable
                          WorkManager where       work
                          appropriate             

  Testing                 JUnit, coroutine test   Correctness and
                          tools, Compose UI tests regression prevention
  -----------------------------------------------------------------------

### Architecture principles

-   Composables render state and emit user actions. They should not
    contain network or database logic.
-   ViewModels expose immutable UI state using `StateFlow` or the
    repository's established state approach.
-   Repositories coordinate data sources.
-   Playback commands go through the existing playback
    abstraction/service, not directly from arbitrary UI components to
    ExoPlayer.
-   Keep Android framework dependencies out of domain logic where the
    existing architecture allows it.
-   Use stable keys for lazy lists.
-   Avoid unnecessary recomposition and expensive work on the main
    thread.
-   Use lifecycle-aware collection (`collectAsStateWithLifecycle` where
    compatible).
-   Model loading, empty, success, and error states explicitly.
-   Avoid global mutable state and duplicate sources of truth.

### Suggested logical package layout

Adapt to the current project. Do not move every file just to match this
example.

``` text
app/src/main/java/<existing-package>/
├── app/
│   ├── MainActivity.kt
│   └── App.kt
├── core/
│   ├── design/
│   │   ├── theme/
│   │   ├── color/
│   │   ├── typography/
│   │   └── component/
│   ├── navigation/
│   ├── media/
│   ├── model/
│   └── util/
├── data/
│   ├── local/
│   ├── remote/
│   ├── repository/
│   └── mapper/
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
├── feature/
│   ├── home/
│   ├── search/
│   ├── player/
│   ├── library/
│   ├── playlist/
│   ├── queue/
│   ├── lyrics/
│   ├── artist/
│   ├── album/
│   └── settings/
└── service/
    └── playback/
```

------------------------------------------------------------------------

## 5. Kanade-inspired design system

Build a reusable design system before redesigning individual screens.

### 5.1 Visual direction

Use a dark-first, atmospheric music-player aesthetic:

-   Deep charcoal / near-black surfaces rather than flat pure black
    everywhere.
-   Carefully layered surface elevations.
-   Album artwork as a source of accent colour.
-   Soft blurred ambient lighting behind artwork and selected surfaces.
-   Restrained gradients and subtle borders.
-   Clear typography hierarchy.
-   Large artwork and generous spacing on the player screen.
-   Consistent corner radii and icon weights.
-   Smooth, intentional transitions.

Do not invent a different visual language on every screen. All screens
must share the same tokens and components.

### 5.2 Theme tokens

Create central theme tokens for:

-   Background and surface colours.
-   Primary, secondary, and muted text.
-   Accent colour.
-   Divider and outline.
-   Card and sheet shapes.
-   Spacing scale.
-   Corner radii.
-   Elevation and shadow.
-   Typography styles.
-   Animation durations and easing.

Support at least:

-   Dark theme.
-   Light theme if the existing app supports it or it can be added
    without compromising the primary design.
-   Dynamic accent derived from artwork, with a safe fallback when
    artwork is missing.
-   User-selectable accent/theme options if practical.

Do not scatter hard-coded hex colours throughout Composables.

### 5.3 Dynamic album-art lighting

This is a signature visual feature.

Expected behaviour:

1.  Read the currently displayed artwork.
2.  Derive a small palette of representative colours using an
    appropriate image-palette approach.
3.  Filter out near-black, near-white, low-saturation, and visually
    noisy colours where necessary.
4.  Choose a dominant or complementary accent with sufficient contrast.
5.  Render a large, softly blurred gradient/glow behind the artwork or
    player content.
6.  Animate between previous and next track palettes instead of abruptly
    switching.
7.  Fall back to a neutral theme when artwork is unavailable or palette
    extraction fails.
8.  Cache palette results by artwork identity to avoid repeated
    extraction.
9.  Keep extraction off the main thread.
10. Ensure the effect does not reduce text or control contrast.

Implementation guidance:

-   Use Compose drawing/graphics layers and a blur approach supported by
    the project's minimum Android version.
-   Check API-level compatibility for blur effects.
-   Provide a low-cost fallback for devices where blur is expensive or
    unavailable.
-   Avoid repeatedly decoding full-resolution images just to extract a
    few colours.
-   Avoid animating large full-screen layers at an unnecessarily high
    cost.
-   Add a setting to disable or reduce visual effects if appropriate.

### 5.4 Reusable visual components

Create reusable components such as:

-   `AmbientArtworkBackground`
-   `ArtworkCard`
-   `CircularArtwork`
-   `TrackRow`
-   `AlbumCard`
-   `ArtistCard`
-   `PlaylistCard`
-   `SectionHeader`
-   `SearchField`
-   `MiniPlayer`
-   `PlaybackControls`
-   `ProgressSlider`
-   `QueueItem`
-   `LyricsLine`
-   `GlassSurface` (only if it is readable and performant)
-   `LoadingSkeleton`
-   `EmptyState`
-   `ErrorState`
-   `ConfirmationDialog`
-   `AppBottomBar`

Names are suggestions. Follow existing naming conventions where
possible.

------------------------------------------------------------------------

## 6. Screen-by-screen requirements

Implement each screen with loading, empty, error, and populated states.
Keep navigation and playback state consistent.

### 6.1 Main app shell

Requirements:

-   Edge-to-edge layout with correct status/navigation bar insets.
-   Persistent bottom navigation where appropriate.
-   Mini-player shown when a track is active or paused, according to
    existing product behaviour.
-   Mini-player must not cover screen content.
-   Smooth transition from mini-player to full player.
-   Preserve navigation state when switching top-level tabs.
-   Back handling should behave naturally.
-   Avoid duplicate player instances.

Suggested primary destinations:

1.  Home
2.  Search
3.  Library
4.  Playlists / Explore (choose based on existing Velune navigation and
    features)

Do not remove existing destinations just to match this list.

### 6.2 Home screen

Create a polished, music-first home screen.

Include, where supported by the current data layer:

-   Greeting or compact app header.
-   Search shortcut.
-   Recently played.
-   Quick access to saved playlists or library.
-   Recommended / mood / mix sections if real data exists.
-   Recently added or frequently played.
-   Horizontal artwork carousels with consistent dimensions.
-   Clear section headings and useful spacing.
-   Pull-to-refresh only if the underlying data source supports refresh.

Rules:

-   Do not fabricate recommendations.
-   Hide unsupported sections or show a purposeful empty state.
-   Use stable lazy-list keys.
-   Load artwork asynchronously with placeholders and error fallbacks.

### 6.3 Search screen

Search is a priority screen and should feel deliberate.

Include:

-   Prominent search field.
-   Clear button.
-   Keyboard search action.
-   Debounced query handling if compatible with existing repository
    behaviour.
-   Recent searches stored using the existing persistence approach, with
    a clear-history action.
-   Search suggestions only if supported by the actual service.
-   Tabs or filters for Songs, Albums, Artists, and Playlists if the
    backend returns those categories.
-   Loading, no-results, offline/error, and populated states.
-   Search result rows with artwork, title, artist/description, and
    overflow actions.
-   Preserve query and results sensibly when navigating to a result and
    back.

Behaviour:

-   Cancel or ignore stale requests so old results do not replace newer
    query results.
-   Avoid sending a request for every keystroke without debounce.
-   Handle blank queries.
-   Handle network errors and rate limits gracefully.
-   Do not expose internal request details to the user.
-   Keep the keyboard from obscuring important controls.

### 6.4 Now Playing screen

This is the main visual showcase.

Include:

-   Large square artwork with rounded corners.
-   Dynamic ambient lighting based on artwork.
-   Track title and artist with appropriate truncation.
-   Like/favourite action if supported.
-   Previous, play/pause, next.
-   Seek bar with elapsed and total time.
-   Shuffle and repeat states.
-   Queue access.
-   Lyrics access.
-   More-actions menu.
-   Optional audio visualisation only if it is efficient and backed by
    real audio data.
-   Smooth artwork and colour transitions when tracks change.

Interactions:

-   Tapping artwork or mini-player opens the full player.
-   Controls invoke the existing playback service.
-   Seek operations update the actual player.
-   Shuffle/repeat reflect real playback state.
-   Artwork loading failure must not break the screen.
-   The screen should adapt to shorter displays and landscape layouts.

### 6.5 Mini-player

Include:

-   Small artwork.
-   Track title and artist.
-   Playback progress.
-   Play/pause.
-   Next track if space and existing behaviour allow.
-   Tap-to-expand.
-   Optional dismiss/close action only if consistent with current
    playback behaviour.

Requirements:

-   Observe the single playback source of truth.
-   Update progress without causing unnecessary recompositions.
-   Respect bottom navigation and system insets.
-   Remain usable with long track names and small screens.

### 6.6 Library

Include supported library categories:

-   Songs
-   Albums
-   Artists
-   Playlists
-   Downloads / offline items
-   Recently played or history

Provide:

-   Sorting and filtering.
-   Search within library if feasible.
-   Empty states with useful next actions.
-   Artwork fallbacks.
-   Multi-select only if it can be implemented safely and consistently.
-   Correct distinction between downloaded, cached, and merely available
    online tracks.

### 6.7 Album and artist details

Album screen:

-   Hero artwork.
-   Album title and artist.
-   Release metadata if available.
-   Play and shuffle actions.
-   Track list.
-   Overflow actions.

Artist screen:

-   Artist identity and artwork if available.
-   Top tracks.
-   Albums/releases.
-   Related content only when real data exists.

Do not invent biography, release dates, or catalogue information.

### 6.8 Playlists

Include:

-   Playlist artwork or generated collage if supported.
-   Name and description.
-   Track count.
-   Play/shuffle.
-   Track list.
-   Add/remove/reorder where supported.
-   Create, rename, and delete with confirmation.
-   Correct sync and persistence behaviour.

Do not present a playlist edit as successful until the repository
confirms the change was persisted.

### 6.9 Queue

Include:

-   Current track.
-   Up-next list.
-   Reorder by drag-and-drop.
-   Remove item.
-   Clear queue with confirmation.
-   Play selected item.
-   Scroll to current item.
-   Keep UI synchronized with Media3/player queue state.

Do not create a separate UI-only queue that diverges from the actual
player.

### 6.10 Lyrics

Include:

-   Lyrics loading state.
-   Synchronized line highlighting if timestamps exist.
-   Smooth scroll to the current line.
-   Tap a timestamped line to seek if supported.
-   Translation/provider information if existing functionality exposes
    it.
-   Graceful state for instrumental tracks, missing lyrics, and provider
    failures.

Preserve Velune's existing lyrics providers and attribution. Do not
scrape or add providers without checking their terms and implementation.

### 6.11 Settings

Group settings clearly:

-   Appearance: theme, accent, dynamic artwork lighting, animation
    intensity.
-   Playback: audio quality/options that are actually supported,
    gapless, crossfade, silence skipping, loudness normalisation,
    tempo/pitch if available.
-   Downloads: quality, location/storage behaviour, Wi-Fi preferences if
    supported.
-   Library: scan/sync options if supported.
-   Lyrics: provider and display options if supported.
-   Privacy/about: open-source licences, privacy information, version,
    acknowledgements.

Only display controls for features that are implemented. A setting must
change real behaviour and persist across app restarts.

------------------------------------------------------------------------

## 7. Playback and Android system integration

Playback is a critical feature. Preserve and verify the existing
Media3/ExoPlayer implementation.

Check:

-   One authoritative player instance.
-   MediaSession integration.
-   MediaSessionService or the existing foreground playback service.
-   Notification controls and artwork.
-   Lock-screen controls.
-   Bluetooth/headset media buttons.
-   Audio focus and noisy-audio handling (e.g. unplugging headphones).
-   Pause/resume behaviour when calls or other apps interrupt audio.
-   Background playback under Android's current foreground-service
    rules.
-   Correct service declarations and permissions for the target SDK.
-   Queue persistence/restoration if currently supported.
-   Network interruptions and stream failures.
-   Audio decoder and format errors.
-   Repeat and shuffle.
-   Seek behaviour and progress reporting.
-   Playback state restoration after process recreation where supported.

Do not change service types, manifest permissions, or notification
behaviour without checking current Android requirements and the
project's target SDK.

### Playback acceptance checks

1.  Start a track from Home.
2.  Open another tab; audio continues.
3.  Open the full player; correct track and progress appear.
4.  Pause/resume from the UI.
5.  Pause/resume from the notification.
6.  Lock the phone; playback controls remain available.
7.  Connect/disconnect a Bluetooth audio device.
8.  Skip tracks and verify artwork/title update together.
9.  Seek and verify actual playback position.
10. Force-stop is not a normal playback test; separately test process
    death and service lifecycle behaviour where appropriate.

------------------------------------------------------------------------

## 8. Data, networking, downloads, and privacy

### Data layer

Preserve existing repository interfaces and models where possible. Map
remote responses into stable domain/UI models rather than leaking
transport DTOs into Composables.

Handle:

-   Null or missing artwork.
-   Missing artist/album metadata.
-   Unavailable or region-restricted tracks.
-   Expired stream URLs.
-   Network timeouts.
-   Rate limits.
-   Partial responses.
-   Offline mode.
-   Duplicate items and stable IDs.

### Downloads and offline library

Inspect the current implementation before changing it.

Verify:

-   Download progress and cancellation.
-   Correct file naming and extension.
-   Metadata/artwork handling.
-   Storage permission model appropriate to Android version.
-   Duplicate download handling.
-   Partial-file cleanup.
-   Download failure recovery.
-   Offline playback source selection.
-   Clear distinction between stream cache and user-requested downloads.

Never claim a track is downloaded until the file is complete and its
metadata/database state is consistent.

### Privacy and legal considerations

-   Explain what data is stored locally and what network requests are
    made.
-   Do not add analytics or telemetry without explicit product approval
    and clear disclosure.
-   Do not log private user data, search histories, tokens, or full
    request headers.
-   Review the terms and policies of any music service/provider used.
-   Do not bypass access controls, DRM, paywalls, or platform
    restrictions.
-   Preserve third-party notices and licenses.
-   Add an open-source notices/about screen if required by included
    dependencies.

------------------------------------------------------------------------

## 9. Motion and interaction design

Use motion to communicate hierarchy and state---not as decoration
everywhere.

Recommended motion:

-   Mini-player expands into Now Playing with a coherent shared visual
    transition where feasible.
-   Artwork changes with a subtle crossfade/scale.
-   Ambient colours animate smoothly between tracks.
-   Bottom navigation selection has a restrained indicator animation.
-   Search field and results transition without layout jumps.
-   Bottom sheets use consistent motion.
-   Loading skeletons are subtle and stop when data arrives.
-   Queue drag interactions provide clear feedback.

Guidelines:

-   Prefer Compose animation APIs already compatible with the project's
    Compose version.
-   Keep durations consistent.
-   Avoid excessive spring bounce.
-   Respect system animator settings / reduced motion where practical.
-   Never animate layout in a way that makes controls hard to tap.
-   Do not run continuous animations when the screen is not visible
    unless necessary.

------------------------------------------------------------------------

## 10. Performance and quality requirements

The redesign must not make the app slower or less reliable.

Check:

-   Smooth scrolling in long lists.
-   No main-thread image processing.
-   Artwork caching.
-   Palette caching.
-   Stable keys in LazyColumn/LazyRow.
-   No unnecessary state hoisting or recomposition.
-   No duplicate network requests.
-   Cancellation of obsolete search requests.
-   No memory leaks from playback listeners or lifecycle observers.
-   Correct disposal/registration of listeners.
-   Reasonable memory usage on low/mid-range devices.
-   Battery impact of animations and progress updates.
-   App startup time.
-   Cold/warm start behaviour.

Use profiling when possible. Do not optimise blindly; identify
measurable bottlenecks.

------------------------------------------------------------------------

## 11. Accessibility and responsive design

Requirements:

-   Touch targets should generally be at least 48dp.
-   Meaningful content descriptions for artwork and icon-only actions.
-   Decorative glows/backgrounds should not be announced as content.
-   Text contrast must remain readable over artwork-derived backgrounds.
-   Do not encode playback state using colour alone.
-   Support system font scaling without clipping critical controls.
-   Use scrollable layouts on short screens.
-   Test small and large Android phones.
-   Ensure landscape mode does not break player controls.
-   Provide clear focus and semantics for Compose UI tests and
    accessibility services.

------------------------------------------------------------------------

## 12. Implementation roadmap --- execute in phases

Do not attempt a giant rewrite in one pass. Complete and verify each
phase before moving on.

### Phase 0 --- Audit and baseline

Deliverables: - `PROJECT_AUDIT.md` - Feature inventory. - Architecture
and module map. - Baseline build/test results. - Kanade visual-reference
notes. - Risk list.

Exit criteria: - Existing project builds or baseline failures are
documented. - Existing playback and major features are mapped. -
Proposed implementation plan is approved before broad refactoring.

### Phase 1 --- Design system

Implement: - Colour tokens. - Typography. - Spacing and shape tokens. -
Theme setup. - Reusable cards, rows, buttons, loading, empty, and error
components. - Artwork loading/fallback component.

Exit criteria: - Components preview correctly. - Existing screens still
compile. - Dark theme is coherent. - Accessibility contrast and touch
targets are checked.

### Phase 2 --- App shell and navigation

Implement: - Main app shell. - Navigation state. - Bottom navigation. -
Mini-player placement. - Insets and back handling.

Exit criteria: - Navigation works across all existing destinations. -
Mini-player does not obscure content. - Playback is not restarted when
navigating.

### Phase 3 --- Home and search

Implement: - Home sections using real data. - Search UI and existing
search repository. - Debounce/cancellation. - Search history if
supported. - Loading, empty, and error states.

Exit criteria: - Search returns real results. - Selecting a result opens
the correct detail/player flow. - Returning from a result preserves
sensible search state.

### Phase 4 --- Now Playing and ambient lighting

Implement: - Full player screen. - Artwork transitions. - Dynamic
palette extraction and ambient background. - Playback controls. - Seek
bar. - Queue and lyrics entry points.

Exit criteria: - All controls operate the real player. - Track changes
update artwork and metadata correctly. - Effects have a fallback and do
not cause jank. - Small-screen layout is usable.

### Phase 5 --- Library, album, artist, playlists, queue

Implement and verify each feature against the existing data layer.

Exit criteria: - No fake content. - Mutations persist. - Queue UI
matches the player queue. - Existing features remain available.

### Phase 6 --- Lyrics and settings

Implement: - Synchronized lyrics experience. - Settings categories. -
Real preference persistence. - Effect toggles and playback settings
wired to actual behaviour.

Exit criteria: - Settings survive app restart. - Unsupported settings
are not shown as functional. - Lyrics handle missing/provider-failure
states.

### Phase 7 --- Playback/system integration hardening

Test: - Background playback. - Media notification. - Lock screen. -
Bluetooth/headset controls. - Audio focus. - Service lifecycle. -
Network failure and recovery.

Exit criteria: - Core playback acceptance checks pass on a real device
or emulator where supported.

### Phase 8 --- Visual polish and regression

Complete: - Screen-by-screen visual review. - Responsive layouts. -
Accessibility review. - Performance review. - Unit and UI tests. - Build
and lint checks. - Final README and screenshots if available.

Exit criteria: - No known critical regressions. - Build/test results are
reported accurately. - Remaining limitations are documented.

------------------------------------------------------------------------

## 13. Testing plan

### Unit tests

Test, where applicable:

-   ViewModel state transitions.
-   Search debounce and stale-request cancellation.
-   Repository mapping and error handling.
-   Palette selection/fallback logic.
-   Settings persistence.
-   Playlist operations.
-   Queue transformations.
-   Download state transitions.
-   Playback state mapping.

### Compose UI tests

Test:

-   Navigation between primary destinations.
-   Search field input and clear.
-   Loading/empty/error states.
-   Track row action.
-   Mini-player opens full player.
-   Play/pause control state.
-   Settings toggle persistence.
-   Lyrics empty state.
-   Accessibility semantics for important controls.

### Manual device tests

Test at minimum:

-   Fresh install.
-   Existing data upgrade.
-   Small phone display.
-   Typical phone display.
-   Large font scale.
-   Dark/light theme if supported.
-   Offline/no network.
-   Slow network.
-   Missing artwork.
-   Long track/artist names.
-   Background playback.
-   Notification and lock-screen controls.
-   App process recreation.

Record device model, Android version, build variant, and exact steps for
reproducible bugs.

------------------------------------------------------------------------

## 14. Definition of done

A screen is not complete merely because it looks good in a preview.

A feature is done only when:

-   It uses real app data and existing domain behaviour.
-   Its main interaction works.
-   Loading, empty, and error states exist.
-   It is accessible and responsive.
-   It does not break playback or navigation.
-   It has relevant tests or a documented manual verification.
-   It builds successfully.
-   No placeholder action is presented as functional.

The project is ready for release only when:

-   All critical existing features are preserved or intentionally
    documented as changed.
-   Core playback acceptance checks pass.
-   No known crash or data-loss issue remains.
-   Release build succeeds.
-   App identity and signing configuration remain correct.
-   Required licenses and notices are included.
-   Privacy and permissions are reviewed.

------------------------------------------------------------------------

## 15. Required Antigravity working method

Antigravity should work as an engineering agent, not as a one-shot code
generator.

For every phase:

1.  State the objective and inspect relevant files.
2.  Explain the planned changes briefly.
3.  Make a focused set of changes.
4.  Run the narrowest relevant tests/build.
5.  Fix introduced errors.
6.  Review the diff for accidental deletions, unrelated formatting,
    secrets, and regressions.
7.  Update `IMPLEMENTATION_LOG.md`.
8.  Report:
    -   Files changed.
    -   Behaviour implemented.
    -   Commands run.
    -   Actual build/test result.
    -   Known limitations.
    -   Next phase.

If a command fails, include the relevant error and diagnose it. Do not
hide failures or claim a command passed when it did not.

If a task depends on an external service, credentials, unavailable API,
device, or emulator, stop at the boundary, explain what is missing, and
provide a safe next step. Do not invent successful results.

### Stop-and-ask conditions

Ask the project owner before:

-   Changing package/application ID.
-   Changing app name or branding.
-   Replacing the playback engine.
-   Removing an existing feature.
-   Changing signing or release configuration.
-   Adding analytics/telemetry.
-   Introducing a new music provider or data source.
-   Making destructive database migrations.
-   Changing Git remotes, branches, or repository ownership.
-   Reusing assets/code where licensing is unclear.

------------------------------------------------------------------------

## 16. Initial master prompt for Antigravity

Paste the following into Antigravity after opening the existing Velune
Android repository:

```text
You are the senior Android engineer responsible for transforming this existing
Velune Android music-player project into Kanade for Android—a native Android
app whose visual design, branding, and interaction language are inspired by the
Kanade Windows music player.

Reference repositories:
- Kanade visual/product reference:
  [https://github.com/Siddhartha-naidu/Kanade-Windows-Build](https://github.com/Siddhartha-naidu/Kanade-Windows-Build)
- Existing Android foundation:
  [https://github.com/nikhilvishwakarma00/Velune](https://github.com/nikhilvishwakarma00/Velune)

Read the complete project blueprint in this Markdown file before making changes.

IMPORTANT PRODUCT & IDENTITY DIRECTION:
- Final visible application name: Kanade (update strings.xml, launcher icon,
  splash screen, About screen, and user-facing UI branding to Kanade).
- Kanade is the visual, branding, and interaction reference.
- Velune is the Android technical foundation. Keep Velune's underlying
  applicationId, Gradle namespace, signing configuration, and working backend
  intact unless explicitly approved otherwise.
- Preserve GPL-3.0 license compliance and credit Velune (by Nikhil
  Vishwakarma) as the Android technical foundation in the About screen.
- The result must be a native Android app built with the existing Kotlin,
  Jetpack Compose, Media3/ExoPlayer, Room, networking, and dependency-injection
  setup already present in the repository.
- Recreate appropriate Kanade-like visual patterns for Android. Do not copy
  desktop layouts literally.

FIRST TASK — AUDIT ONLY:
1. Inspect the repository structure and all important Gradle/configuration files.
2. Inspect the manifest, navigation, theme, screens, ViewModels, repositories,
   database, networking, playback service, lyrics, downloads, and settings.
3. Build the project and run existing tests. Record baseline failures.
4. Create PROJECT_AUDIT.md with architecture, module map, feature inventory,
   dependency versions, build baseline, risks, required branding updates, and
   proposed changes.
5. Inspect the Kanade reference for visual patterns and document the Android-
   suitable design observations.
6. Do not perform a broad rewrite or change files during this audit.
7. Report the audit and wait for approval before major refactoring.

AFTER AUDIT APPROVAL:
Implement the project in the phases in the blueprint:
1. Design system, Kanade branding tokens/assets, and reusable components.
2. App shell, navigation, and mini-player.
3. Home and search.
4. Now Playing and dynamic album-art ambient lighting.
5. Library, albums, artists, playlists, and queue.
6. Lyrics and settings (including About screen with Velune/GPL-3.0 credits).
7. Playback/system integration hardening.
8. Accessibility, responsive layouts, performance, testing, and polish.

QUALITY RULES:
- Never replace real functionality with mock data.
- Never leave fake buttons or nonfunctional settings.
- Never remove a working feature without approval.
- Do not invent APIs or assume a provider works.
- Keep the app compiling after each phase.
- Use the project's current compatible dependency versions unless an upgrade
  is necessary and justified.
- Keep business logic out of Composables.
- Use lifecycle-aware state collection and stable lazy-list keys.
- Handle loading, empty, error, and offline states.
- Make artwork-derived colours readable and cache palette extraction.
- Provide fallbacks for expensive blur/lighting effects.
- Keep playback controlled by one authoritative player/service.
- Respect Android permissions, foreground-service rules, accessibility,
  privacy, and all applicable open-source licenses.
- Do not expose secrets or add telemetry without approval.
- Do not perform destructive Git operations or change repository settings.

WORKING METHOD:
For each phase, inspect, plan, implement, build/test, review the diff, and
update IMPLEMENTATION_LOG.md. Report exact files changed, commands executed,
actual results, known limitations, and the next step. Do not claim success
without test/build evidence.

Start with the audit. Do not start redesigning screens until the audit is
complete and the existing architecture and feature behaviour are understood.
```

------------------------------------------------------------------------

## 17. Final project deliverables

The finished repository should include:

-   `PROJECT_AUDIT.md` --- original architecture and feature audit.
-   `IMPLEMENTATION_LOG.md` --- phase-by-phase work log.
-   Updated native Android UI and design system.
-   Preserved and tested playback/data functionality.
-   Relevant unit and Compose UI tests.
-   Updated README with setup/build instructions.
-   Required open-source notices and attributions.
-   Screenshots of the completed major screens, captured from the actual
    app.
-   A final known-issues list and verified build/test report.

------------------------------------------------------------------------

## 18. Final instruction

The objective is not simply to make Velune look darker or add a few
glowing cards. The objective is to deliver a coherent Android
music-player experience in which every screen, interaction, animation,
and playback control feels like part of one carefully designed product.

**Build the experience in layers. Protect the working engine. Verify
every feature. Make the visual quality exceptional without sacrificing
Android reliability.**
