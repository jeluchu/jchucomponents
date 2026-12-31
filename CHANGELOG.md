# Changelog

## 3.0.0-beta12 - 2026-12-31

### Added

- `jchucomponents-ui`: a generic modal sheet in Compose Multiplatform.
  - `JchuSheetLayout`: fixed header and footer around a list that fades out under a gradient at both ends.
  - `JchuModalSheet`: a `ModalBottomSheet` with a title and that layout.
  - `JchuOptionsSheet` and `JchuSheetOption`: a list of choices with icons, groups, selection and disabled items, to
    use instead of a dropdown menu.
- `jchucomponents-ui`: `JchuFullScreenSheet`, a sheet over the whole window with an optional shape for its top.
- `jchucomponents-ui`: player controls that work with any engine: `JchuPlayerButton`, `JchuPlayerSlider`,
  `JchuPlayerTopBar`, `JchuPlayerTransport`, `JchuPlayerTransportGroup`, `JchuPlayerToggleButton` and
  `JchuPlayerOptionRow`.
- `jchucomponents-network`: `flowCollector` takes an optional `onError`.
- `jchucomponents-ui`: pieces that every app had copied.
  - `JchuScreenScaffold`: a customizable base for the scaffold of each app. `JchuScaffoldLayout` covers the insets, the
    side padding, the maximum width and the keyboard; with its defaults it lays out as a Material `Scaffold`.
  - `JchuDetailsScaffold`: the same for a screen that loads one thing, with its loading, failure and content.
  - `JchuThemeMode`, `JchuThemeModeController` and `LocalJchuThemeModeController` to follow the system or force light or
    dark, and `lerpColorScheme` to animate the change.
  - `JchuBackHandler`: the back button and gestures of every platform.
  - `JchuSystemActions`: open a web, the mail, the phone, the settings or the store, share text or a file, save a
    file where the user chooses, and copy.
  - `JchuBarGradient` and `JchuEmptyState`.
- `jchucomponents-ui`: skeletons for the content that is loading.
  - `Modifier.jchuSkeleton(visible)`: covers the real layout with its same size and fades out to reveal it.
  - Four styles, `Shimmer`, `Pulse`, `Wave` and `Still`, in step across the whole screen. `LocalJchuSkeletonTheme` sets the
    style, colors and shape once for the app. They stay still when the device asks to remove animations.
  - `JchuSkeletonBox`, `JchuSkeletonCircle`, `JchuSkeletonText`, `JchuSkeletonListItem`, `JchuSkeletonCard` and
    `JchuSkeletonRail`.
- `jchucomponents-ui`: `Modifier.staggeredEntrance` makes the items of a list appear one after another, and
  `Modifier.bringIntoViewOnFocus` keeps a whole field, with its label and error, above the keyboard.
- `jchucomponents-ui`: `addAnimatedImages` plays animated GIF and WebP images in Coil on iOS, desktop and web. Android keeps
  using `coil-gif`, which the app adds if it wants it.
- `jchucomponents-ui`: `JchuHiddenImage` hides locked or sensitive images, also below Android 12, where blur does nothing.
- `jchucomponents-foundation`: `toDecimalString` formats a number with a fixed amount of decimals on every platform.
- `jchucomponents-foundation`: `Long.isOlderThan(7.days)` and `Long.isBeforeToday()` to know when a cache expires.
- `jchucomponents-ui`: helpers to adapt a screen to the size of its window, in Compose Multiplatform.
  - `rememberJchuWindowLayout` and `JchuWindowLayout`: size of the window with the Material width and height classes,
    plus `isLandscape`, `isCompactHeight`, `isWide` and `useTwoPane`.
  - `JchuContentMaxWidth`: centers the content and caps its width so wide windows do not stretch it.
  - `JchuHorizontalSafeArea`: keeps a screen clear of the side cutout and system bars and paints the gutters.

### Changed

- The minimum Android version is now API 24, the one Compose Multiplatform 1.13 requires.
- `jchucomponents-network`: `flowCollector` prints the exception that ends a collection instead of hiding it.

### Fixed

- `jchucomponents-network`: every `flowResourceCollector` call left a coroutine alive until its scope was cancelled. The
  returned job now completes with the flow, and `onLoading` is no longer called twice at the start.
- `jchucomponents-ui`: the `rememberMutable*StateOf` and `rememberDerivedStateOf` overloads with more than three keys
  reset their state on every recomposition, and the `Int`, `Long`, `Float` and `Double` ones with two or three keys
  asked for a type argument that they never used.
- `jchucomponents-ui`: `Animations.FadeAndSlide` and `Animations.SlideUp` only faded; now they also slide.
- `jchucomponents-gallery`: the iOS back gesture closes the viewer instead of leaving the gallery.
- `jchucomponents-web`: the iOS back gesture goes back in the history of the page before leaving the screen.
- `jchucomponents-network`: on Apple, `isWifiConnected` could answer true on mobile data the first time it was called. It
  now waits a few milliseconds for the system to report the network, and never assumes Wi-Fi.
- `jchucomponents-android`: `isFetchSevenDays` was true after six days.
- `jchucomponents-foundation`: `generateUUID` returned uppercase letters on Apple and lowercase ones elsewhere; now it
  is lowercase everywhere.

## 3.0.0-beta11 - 2026-12-22

### Added

- `jchucomponents-charts`: a new module of statistical charts in Compose Multiplatform for Android, iOS, JVM desktop and the web (Wasm).
  - `JchuBarChart`: Apple-style bar chart. Bars are flat on the baseline with a rounded top and rise one after another
    with a small bounce; dashed gridlines carry the scale on the right, an optional line marks the average and a
    highlight glides between bars when you tap or drag. An optional `emptyContent` is drawn over the bars when every
    value is zero, so the chart keeps its height between states.
  - `JchuLineChart`: smooth line chart with an optional gradient area. The line draws itself from left to right and a
    marker snaps to the nearest point.
  - `JchuDonutChart`: donut chart in the style of Apple's `SectorMark`. Every slice is a ring sector with rounded
    corners (`cornerRadius`) and a thin, even gap between neighbours (`gap`); slices sweep in clockwise, a tapped slice
    grows, `showValues` writes each value inside its slice and `centerContent` fills the hole.
  - `JchuPieChart`: the same without the hole, with the rounded slices meeting in the middle.
  - `JchuSectorAnnotation`: labels outside a donut or pie chart (`annotations`), joined to a slice by a dotted line that
    starts at its start, middle or end (`JchuAnnotationAnchor`); the chart leaves room for the widest label and
    pushes apart labels that would overlap, joining them to their line with a dotted elbow. Slices too thin for the full
    gap and corners shrink both instead of disappearing.
  - `JchuRingsChart`: concentric activity rings in the style of Apple's Activity app. They have rounded ends and a
    gradient that darkens towards the start, a ring past 1 wraps around over itself and its head casts a soft shadow
    on the lap below. A ring can carry an icon at its start (`JchuRing.icon`, tinted with `iconColor`). Without
    `thickness` the rings size themselves to leave a hole of about a third of the radius. They fill together, each a
    little behind the previous one, with a spring that keeps its velocity if a value changes mid-animation.
  - Selection is hoisted (`selectedIndex` and `onSelectedIndexChange`) so the selected value can be shown elsewhere;
    without them each chart keeps its own. Colours come from `JchuChartColors` and values are formatted by the caller.
  - `JchuChartMath` exposes the pure helpers behind them: tidy scale maximum, average from the first active slot and
    hit testing.
  - The charts describe their data to accessibility services through `JchuChartPoint.description`.
  - The charts are Compose-only by design: there is no SwiftUI counterpart, and iOS apps use them through Compose
    Multiplatform.
  - `jchucomponents-bom` constrains the new module and the Android, Compose iOS and web catalogs have a Charts example.

## 3.0.0-beta10 - 2026-12-20

### Fixed

- The wasm Yarn lock file is updated for `kotlinx-datetime` 0.9.0, so `check` passes on a clean checkout. 3.0.0-beta09
  was tagged without it; the libraries are otherwise the same as in 3.0.0-beta09.

## 3.0.0-beta09 - 2026-12-20

### Added

- `jchucomponents-network`: `networkBoundResource(emitStale = true)` emits what is already stored before refreshing it
  (stale-while-revalidate), so a screen can show the old data and animate to the new instead of waiting on the network.
  Off by default: existing callers behave as before.

### Changed

- Dependencies updated: AndroidX Activity 1.13.1, AndroidX Core 1.20.0, KSP 2.3.16, Ktor 3.6.3, RevenueCat 4.5.0 and
  kotlinx-datetime 0.9.0.

## 3.0.0-beta08 - 2026-12-14

### Added

- `jchucomponents-qr`: camera scanner of QR codes and barcodes on Android (CameraX, ML Kit) and iOS (AVFoundation).
  `JchuScannerScreen` asks for the camera and has a replaceable back button, flash button, icon, header and footer,
  with a configurable frame, animation, colors, texts and icons; `JchuScanner` is only the camera and the detection.
  As a destination, `@NavigateToScan` pushes `JchuScanRoute` (in `jchucomponents-navigation3`), declared with
  `jchuScannerEntry(backStack)`; the code goes back to `JchuScanResultEffect` or is handled by the entry.

### Changed

- `jchucomponents-qr` now brings the camera permission, CameraX, ML Kit and `jchucomponents-navigation3`. On iOS an
  app that opens the scanner needs `NSCameraUsageDescription`.

## 3.0.0-beta07 - 2026-12-14

### Added

- `jchucomponents-ui`: `String.toComposeColor` and `toComposeColorOrNull` parse `RRGGBB` and `AARRGGBB` hex colors, with or
  without `#`, and `Modifier.pressScale` shrinks the content while it is pressed and springs back on release.
- `jchucomponents-foundation`: `String?.toIsoDateOrNull` keeps the leading `yyyy-MM-dd` of an ISO-8601 date or
  date-time.

### Changed

- `jchucomponents-gallery`: the media viewer can be a destination of the app's `NavDisplay`, like the web screen. In a
  generated screen, `@NavigateToMediaViewer` gives a `(urls, initialIndex, title)` callback that pushes
  `JchuMediaViewerRoute` (in `jchucomponents-navigation3`); declare it with `jchuMediaViewerEntry(backStack)` and
  register the route in the serializers of the back stack. `JchuGalleryScreen` takes `onItemClick`: when set it no
  longer opens the viewer inside itself. Without it nothing changes.
- `jchucomponents-qr-ui` is merged into `jchucomponents-qr`: one module with the QR encoder and decoder plus
  `JchuQrCode` and `JchuQrScreen`. Replace `jchucomponents-qr-ui` with `jchucomponents-qr`; the packages do not change.
- The libraries are built with Kotlin 2.5.0 and Compose Multiplatform 1.13.0: applications need Kotlin 2.5.0 or later.
- `jchucomponents-qr` now targets JVM desktop (`JchuQrCode` and `JchuQrScreen` work there; sharing saves the image to a
  temporary file, opens it and copies the content) and no longer targets macOS, because Compose for macOS is
  experimental.

## 3.0.0-beta06 - 2026-12-11

Ready-made screens for what the apps have in common: media, gallery, web, QR and about. Every screen takes the colors,
fonts and icons of the app, and its functions can be enabled, locked for premium users or hidden.

### New modules (Android and iOS)

- `jchucomponents-media`: video and audio player with Material 3 Expressive controls (or your own), playlists,
  picture-in-picture, full screen video screen, audio bar and `createJchuMediaPlayer` for players outside a composition.
  Activities that use the landscape effect must declare `configChanges`.
- `jchucomponents-gallery`: grid, full screen media viewer and single image viewer.
- `jchucomponents-web`: web view and `JchuWebScreen` with progress, history, reload, share and open in browser.
- `jchucomponents-qr-ui`: `JchuQrCode` and `JchuQrScreen`.

### New

- `jchucomponents-ui`: about the app screen (`JchuAboutScreen`) and its sections to use inside screens of the app:
  header, contact with social buttons, sponsors, translators, data sources, legal links, footer and copyright with the
  current year.
- `jchucomponents-ui`: capture composables as images with `Modifier.captureable` and `JchuCaptureState`, with PNG and
  JPEG encoding.
- `jchucomponents-navigation3`: `@NavigateToWeb` and `JchuWebRoute`. With `jchuWebEntry` of `jchucomponents-web`, web
  pages open as a screen with the transitions of the app. The module now uses the Kotlin serialization plugin.
- `jchucomponents-foundation` and `jchucomponents-ui` add a `wasmJs` target.
- `jchucomponents-pdf`: the reader accepts its own colors, fonts, icons and functions.

### Improvements

- `JchuPreferenceItem` accepts a `shape` (`RectangleShape` by default). The click handling now lives inside the surface,
  so the ripple is clipped to that shape.

### Fixes

- `jchucomponents-prefs`: values removed with `remove` or `clearAll` can no longer be read again while earlier writes are
  still being persisted.

### Removed

Deprecated APIs with no remaining users have been deleted:

- `jchucomponents-ui`: `PreferenceItem`, `PreferenceSwitch`, `PreferenceSingleChoiceItem` (and `PreferenceChoiceColors`),
  `ScrollableColumn` and `VerticalGrid`. Use `JchuPreferenceItem`, `JchuPreferenceSwitch`, `JchuPreferenceChoice`,
  `JchuScrollableColumn` and `LazyStaticGrid`.
- `jchucomponents-foundation`: `doOnGlobal`. Use `doOnUI` or `doOnMain`.
- `jchucomponents-android`: `KtorClient` and `getIpv4LocalHostAddress`. Use `createHttpClient` and
  `getIpv4LocalHostAddress` from `jchucomponents-network`.

## 3.0.0-beta05 - 2026-11-26

Apps no longer need to declare, next to jchucomponents, the libraries it already requires: these dependencies are now
exposed as `api` by the modules that use them.

### Improvements

- `jchucomponents-ui` exposes Coil (`coil-compose` and `coil-network-ktor3`) and Material 3 (the expressive
  `org.jetbrains.compose.material3:material3` `1.13.0-rc01`, replacing the one resolved by the Compose plugin). The
  `jchucomponents-pdf` module uses the same artifact.
- `jchucomponents-navigation3` exposes `navigation3-ui` and `lifecycle-viewmodel-navigation3` (JetBrains KMP artifacts) on
  top of the runtime.
- `jchucomponents-network` exposes the Ktor `content-negotiation`, `logging` and `serialization-kotlinx-json` plugins and
  the platform engines (Android and CIO on Android, CIO on JVM, Darwin on Apple).

## 3.0.0-beta04 - 2026-11-26

`3.0.0-beta03` was tagged but never published because its release validation failed (the new JVM targets had no API
baseline). Everything in it ships in this version.

### What's new

- `jchucomponents-supabase` now publishes a JVM target (`jchucomponents-supabase-jvm`), using the Ktor CIO engine, so
  desktop applications can use the same Auth, database, realtime and Edge Functions integration as Android and iOS.
- `jchucomponents-pdf` now publishes a JVM target (`jchucomponents-pdf-jvm`). On desktop the reader downloads the PDF and
  offers to open it in the default viewer (the page counter and rotation controls are hidden there), and "share" opens it
  the same way. No PDF renderer is bundled, so the target adds no extra dependency.

### Fixed

- `JchuPreferencesHelper.flush()` now waits for the writes that are still in flight. It returned immediately before, so
  a value saved right before closing a desktop app could be lost.

## 3.0.0-beta02 - 2026-11-23

### Fixed

- `jchucomponents-pdf` now packs its Android resources: the Compose strings of the reader (`assets/composeResources`) and
  the `FileProvider` paths (`res/xml`) were missing from the Android AAR, so opening the PDF screen from an app failed at
  runtime with a missing resource. Present in `3.0.0-beta01`.
- The documentation build no longer looks for the logo in the old `jchucomponents-ui/src/main/res` path.
- `rememberJchuZoomState` no longer recreates its state on every recomposition, which reset the zoom to 1x right after a
  double tap or pinch. `velocityDecay` is no longer a `remember` key.

- PDF pages without their own background were drawn on a transparent bitmap and became unreadable over the dark viewer;
  Android pages are now rendered on white.
- Rotating a PDF page no longer makes it disappear and reappear: the previous render stays visible until the rotated one
  is ready.

### Improvements

- The PDF reader shows the Material 3 Expressive `LoadingIndicator` (morphing shape) while it downloads and renders.
  `jchucomponents-pdf` now depends on `org.jetbrains.compose.material3:material3:1.13.0-rc01`, which is the version the
  apps already use; `LoadingIndicator` is not in the 1.9.0 that `compose.material3` resolves to.
- Android PDF pages are cached (96 MB), rendered first at viewport size and then sharp, and renders of pages the user
  already swiped past are cancelled, so paging quickly no longer leaves empty pages. The reader keeps two pages ahead and
  the loader is visible on the dark background.
- The PDF reader uses a full-screen page with floating rounded controls (back, `1 de 32` page pill, share, rotate and
  previous/next), keeps zoom and pan inside the page, and renders the Android page at 2x so it stays sharp when zoomed.
  The Spanish page indicator reads `1 de 32`.
- `scripts/check-published-android-resources.sh` runs in the release preflight and in CI and fails when a published
  Android AAR is missing the resources its module declares.

## 3.0.0-beta01 - 2026-11-22

First beta. The module layout and the Maven coordinates are final; smaller API cleanups may still follow in the next betas.
The sections below also collect the changes of `3.0.0-alpha16` to `3.0.0-alpha35`, which never had an entry of their own.

### Breaking changes

The module layout was consolidated before `3.0.0-beta01`. See
[docs/migration-v3-modules.md](docs/migration-v3-modules.md) for the full map and import rewrites.

- Every module is now published under `io.github.jeluchu` from the `jchucomponents-maven` repository.
  Applications should use that repository; the `com.github.jeluchu...` JitPack coordinates are no longer
  the supported way to consume the library (JitPack still builds each tag).
- `jchucomponents-core`, `jchucomponents-ktx` and `jchucomponents-app-updates` were removed. Their Android
  code is now `jchucomponents-android` (Android-only; Kotlin packages unchanged, `R` moved to
  `com.jeluchu.jchucomponents.android.R`). Their portable code moved to `jchucomponents-foundation`:
  `States`/`ListStates` (`foundation.state`), UUID and random helpers (`foundation.random`),
  `noCrash`/`doOn*`/`cancelIfActive` (`foundation.coroutines`). `foundation` now depends on
  `kotlinx-coroutines-core`, and `doOnMain` runs on `Dispatchers.Default`.
- `jchucomponents-ui-kmp`, `jchucomponents-pay-kmp` and `jchucomponents-pdf-kmp` were renamed to
  `jchucomponents-ui`, `jchucomponents-pay` and `jchucomponents-pdf`. The Android-only `ui` code now lives in
  the `androidMain` of `jchucomponents-ui`. Packages `com.jeluchu.pay.revenuecat.kmp` and
  `com.jeluchu.jchucomponents.pdf.kmp` became `com.jeluchu.pay.revenuecat` and `com.jeluchu.jchucomponents.pdf`.
- `jchucomponents-navigation3-di` was merged into `jchucomponents-navigation3` (package `navigation3.di` unchanged);
  `navigation3` now depends on Koin Compose.
- The legacy Android `jchucomponents-pay` (Play Billing) and `jchucomponents-pdf` modules were removed.
- `JchuLegacyExpandableDescription` and `JchuLegacySimpleDescription` were removed.
- `jchucomponents-ui` is Material 3 only: it no longer exposes Material 2 (`compose.material`) and declares
  `org.jetbrains.compose.material3:material3`. `ScaffoldStates` and `SnackbarController` take a
  `SnackbarHostState` instead of `ScaffoldState`, the Material 2 `Snackbar` copy was removed and
  `ui.theme.typography` is now a Material 3 `Typography`. Applications that still use Material 2 must declare it.

### Improvements

- Portable extensions moved out of `jchucomponents-android` into the KMP modules: number helpers (`orEmpty`, `isNotEmpty`,
  `thousandsFormat`, `milliSecondsToTimer`...) and text helpers (`getLastBitFromUrl`, `extractYTId`, `isIp`...) in
  `foundation`, and `Color` helpers (`orTransparent`, `toColorFilter`, `isDark`...) in `ui`. See the migration guide.
- `runCatchingCancellable { }` in `foundation.coroutines`: `runCatching` that rethrows `CancellationException`, so a cancelled
  coroutine stops instead of continuing after the failure was swallowed. `runCatchingExceptions { }` is the same but only captures
  `Exception`s, so `Error`s keep propagating like with `catch (e: Exception)`. `noCrashSuspend` now uses `runCatchingCancellable`.
- `network` gets `Flow<Resource>` await helpers (`awaitResource`, `awaitResourceData`, `awaitRequiredResourceData`,
  `awaitResourceUnit`, `asResourceFlow`, `catchAsResourceError`) and `ResourceException`; `foundation` gets
  `Throwable.rethrowIfCancellation()`, a public `String.normalizeForSearch()` and `NSData.toByteArray()`.

- `PriceUtil` (divide/multiply formatted prices) is available in the multiplatform `jchucomponents-pay`.
- The BOM lists only the 13 current modules.
- `jchucomponents-ui` and `jchucomponents-pdf` are published to the Maven repository with every other module.

### Added

- Extensions shared by the apps, so they can drop their own copies: `DrawableResource.toPainter()`,
  `toImageVector()` and `StringResource.toStringRes(vararg)` in `jchucomponents-ui-kmp` (which now exposes
  `compose.components.resources`); `NSDate.toKotlinInstant/LocalDateTime/LocalDate`, `LocalDate.formatForSwift` and
  `ByteArray.toNSData()` for Apple targets, and `List<T>.search(query, selector)` (case and accent insensitive),
  `String.isNotZero()`, `String.isBuyNotAvailability()` and `String.getTranslateOrDefault()` in `jchucomponents-foundation`.
- New `jchucomponents-config` module with `JchuConfig { }`, a single startup block that
  initializes only the declared modules and can start Koin. Blocks `preferences {}`,
  `supabase {}`, `payments {}`, `network {}` and `database<T> {}` (Room 3) live in their own modules, which now
  depend on `jchucomponents-config`.
- `JchuPreferencesHelper`: synchronous preferences (`getBoolean(key, default)`, `saveInt(key, value)`, `savePreference(tag, value)`...)
  over the DataStore of `jchucomponents-prefs`, registered by `preferences {}` and read with `jchuPreferencesHelper()`, so
  apps only declare their own variables.
- New `jchucomponents-monitoring` module: `crashlytics {}` and `analytics {}` blocks and `JchuMonitoring.crash` /
  `JchuMonitoring.analytics`. Firebase is compile-only on Android and reached through the Objective-C runtime on
  Apple targets, so apps keep owning the SDK and no Swift bridge is needed.
- Release safety: `scripts/check-release-readiness.sh`, `scripts/release-preflight.sh` and the "Release preflight"
  workflow run the Release workflow's checks before a tag is pushed.
- The Release workflow now publishes the KMP artifacts (including `jchucomponents-config` and
  `jchucomponents-monitoring`) to https://github.com/jeluchu/jchucomponents-maven with
  `scripts/publish-maven-repository.sh` instead of Maven Central. Consumers add
  `maven("https://raw.githubusercontent.com/jeluchu/jchucomponents-maven/main")`; coordinates are unchanged.
  JitPack cannot serve the KMP modules because it rewrites their Gradle metadata.
- `JchuAppInfo` in `jchucomponents-config` (debug flag, version, platform and app metadata, replacing each app's
  `SystemProvider`). `payments { }` now reads `apiKey` from the `revenuecat` app metadata and `isDebug` from it
  when they are not set.
- `NetworkHandler.isWifiConnected()` on every target.
- `network(name) { }` registers extra named `HttpClient`s, and the block gains `header(name) { value }` (evaluated per
  request), `followRedirects`, `useJson`, `engine` (`JchuHttpEngine.Cio` on Android) and `allowCellularAccess`
  (Apple). The Android target now also depends on `ktor-client-cio`.
- `crashlytics { }` now sets `app_platform`, `app_version` and `app_build` on its own (`appContext`), and
  `crashlytics { userId { flow } }` / `analytics { userId { flow } }` keep the user id in sync with a flow, so apps no
  longer set them by hand. `JchuFeature.onStarted(platform, koin)` runs after Koin starts.
- `JchuConfigOnce { }` (idempotent start for hosts that can call it more than once) and `JchuConfigResult.koin`.
- Preference properties in `jchucomponents-prefs`: `booleanPreference`, `intPreference`, `longPreference`,
  `floatPreference`, `doublePreference`, `stringPreference` and `enumPreference`, to declare a stored variable in one line.
- `preferences { migrateFromLegacy(name, keys, removeAfter) }`: one-time copy from `SharedPreferences` or `UserDefaults`
  into the DataStore, without overwriting existing values.
- `String.removeDiacritics()` in `jchucomponents-foundation` and `ImageBitmap.toPngBytesOrNull()` in
  `jchucomponents-ui-kmp`.

- `JchuPurchases` in `jchucomponents-pay-kmp`: suspending, timeout-guarded RevenueCat operations (offerings and
  packages by id and as `JchuPackage` data, purchase by id or package with a cancelled result and an optional
  product to replace, restore, `identify`/`logOut`, `refreshCustomer`) and a
  `JchuCustomer` model with `isActive(entitlement)`, so apps stop calling the SDK callbacks directly.
- `jchucomponents-room` now also targets macOS (`macosArm64`), so `database<T> { }` works on macOS apps.
- JVM (desktop) target for `jchucomponents-foundation`, `jchucomponents-network`
  (Ktor CIO engine), `jchucomponents-prefs` (file under `~/.jchucomponents` by
  default), `jchucomponents-room` and `jchucomponents-ui-kmp`, so Compose Desktop
  apps on macOS, Windows and Linux can use them from `commonMain`. The Android and
  Apple targets are unchanged.

### Fixed

- `extractYTId` now reads `youtube.com/watch?v=ID` URLs (the old regex treated `?` as a quantifier), and `milliSecondsToTimer`
  pads the minutes when there are hours (`1:01:05` instead of `1:1:05`).
- `NetworkHandler` on iOS and macOS always reported being online; it now uses the Network framework.

## 3.0.0-alpha15

### Added

- Automatic SwiftUI navigation route generation in Xcode projects through the
  SwiftPM build-tool plugin.

### Changed

- Include the navigation graph plugin in generated SwiftPM release payloads and
  verify it before and after artifact transfer.
- Update the plugin to use the current SwiftPM plugin URL APIs.

### Fixed

- Declare the generated `Route` suffix in the `@Screen` macro so Swift can
  validate the generated route name correctly.

## 3.0.0-alpha11

### Breaking changes

- `signInWithEmail`, `signUpWithEmail` and `signOut` now return typed Auth
  results/failures instead of `Failure` with `Unit` payloads. Consumers must
  update collectors and callbacks to use `JchuSupabaseAuthFailure`,
  `JchuSupabaseAuthUser` and `JchuSupabaseSignUpResult` as applicable.

### Added

- Typed Supabase Auth users, session states and failures for login, registration
  and startup restoration flows.
- Email confirmation resend, password recovery/update, manual refresh, callback
  handling and scoped sign-out operations.
- Configurable Auth persistence, PKCE verifier storage, refresh behavior and
  lifecycle settings. PKCE is now the JchuComponents default.
- PostgREST RPC helpers and Edge Function options for custom headers,
  idempotency keys and correlation ids.

### Changed

- Supabase coroutine and JSON types used by the public API are exported as API
  dependencies.

### Fixed

- Auth callbacks now validate configured schemes and hosts
  case-insensitively and decode errors returned in implicit-flow fragments.
- Auth flows preserve coroutine cancellation and classify network failures as
  retryable typed errors.

## 3.0.0-alpha10

### Changed

- Reissued the `3.0.0-alpha09` component set under new coordinates after a
  GitHub Actions infrastructure incident prevented the Maven Central and
  SwiftPM publication jobs from acquiring hosted runners.
- No source or public API changes from `3.0.0-alpha09`.

## 3.0.0-alpha09

### Added

- Controlled Android and SwiftUI color pickers, preference rows and expandable
  text components.
- Android layouts, grouped input formatting, animated bottom sheets and iNook
  fidelity components with catalog coverage.
- SwiftUI requirements cards, amount counters and iNook fidelity counterparts.
- Android unit and instrumentation coverage for the new UI component families.

### Fixed

- Android and Apple preference factories now reuse one DataStore-backed
  `JchuPreferences` instance per absolute file path.
- The animated bottom sheet no longer emits a dismissal for an initially absent
  value or intercepts back navigation while hidden.
- Public requirement, dialog and expandable-description color and shape options
  now affect their rendered components.
- SwiftUI fidelity components use packaged system symbols for their internal
  icons instead of requiring undeclared iNook assets.

### Changed

- `JchuScrollableColumn`, `JchuPreferenceItem`, `JchuPreferenceChoice` and
  `JchuPreferenceSwitch` are the preferred Android APIs. Their previous public
  names remain available as deprecated compatibility wrappers.
- Supabase dependencies were updated from 3.6.0 to 3.7.0.

## 3.0.0-alpha08

### Added

- Kotlin Multiplatform Room and Supabase modules for Android and Apple targets.
- Maven BOM publication and macOS variants for supported KMP modules.
- Expanded Android previews and a redesigned native Swift component catalog.
- Additional Swift helpers, public payment models and consumer documentation.

### Fixed

- Maven Central and Swift release wiring for the new data modules and BOM.
- Swift date, numeric and frame-alignment APIs.

## 3.0.0-alpha07

### Added

- Aggregated Dokka documentation with automatic GitHub Pages deployment.
- Pastel Jeluchu documentation theme using the Visby typeface and project logo.
- Kotlin Multiplatform nullable Boolean, number and String extensions.
- Kotlinx-datetime bridges from Kotlin dates and instants to `NSDate`.
- Navigation 3 back-stack extensions for Compose applications.
- Swift extensions for concurrency, data URIs, image formats, collections and URLs.
- SwiftUI helpers for conditional modifiers, snapshots, rounded corners and image optimization.
- Tests covering the new KMP and Swift extension APIs.

### Changed

- iNook consumers now use JchuComponents for shared nullable, number, String,
  network-flow and navigation extensions.
- Dokka now aggregates every public Android and KMP module.
- SwiftPM declares its supported macOS deployment target explicitly.

### Distribution

- Android-only artifacts remain available from JitPack under
  `com.github.jeluchu.jchucomponents`.
- Kotlin Multiplatform artifacts are published to Maven Central under
  `io.github.jeluchu`.
- Swift releases are distributed through `Jeluchu/jchucomponents-spm`.
