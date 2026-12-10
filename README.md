![JchuComponents cover](https://raw.githubusercontent.com/Jeluchu/jchucomponents-compose/develop/images/cover.png)

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
| `jchucomponents-qr-ui` | ✅ | ✅ | — | — | QR code composable and a screen that shows, shares and copies it |
# JchuComponents

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
JchuComponents is a collection of Kotlin Multiplatform utilities, Android
Jetpack Compose components and native SwiftUI components for building Android
and Apple applications with less repeated infrastructure.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
> JchuComponents 3 is under active development on the `v3` branch. Pre-release
> versions follow `3.0.0-alphaNN`, `3.0.0-betaNN` and `3.0.0-rcNN` before the
> stable `3.0.0` release.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Apple targets are ARM64 only: `iosArm64`, `iosSimulatorArm64` and
`macosArm64`. Intel x64 targets are not supported.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## Modules and platforms

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
| Module | Android | iOS | macOS | Desktop (JVM) | Purpose |
| --- | :---: | :---: | :---: | :---: | --- |
| `jchucomponents-foundation` | ✅ | ✅ | ✅ | ✅ | Portable state, dates, text and utilities |
| `jchucomponents-config` | ✅ | ✅ | ✅ | ✅ | `JchuConfig { }`: one startup block to configure the modules and Koin |
| `jchucomponents-monitoring` | ✅ | ✅ | ✅ | ✅ | Crash reporting and analytics (`crashlytics {}`, `analytics {}`) |
| `jchucomponents-network` | ✅ | ✅ | ✅ | ✅ | Ktor client configuration, resources and flow helpers |
| `jchucomponents-prefs` | ✅ | ✅ | ✅ | ✅ | Multiplatform DataStore preferences |
| `jchucomponents-pay` | ✅ | ✅ | — | — | Shared RevenueCat purchases for Android and iOS (iOS ARM targets) |
| `jchucomponents-qr` | ✅ | ✅ | ✅ | — | QR encoding and decoding utilities |
| `jchucomponents-room` | ✅ | ✅ | — | ✅ | Room 3 runtime configuration and SQL migrations |
| `jchucomponents-supabase` | ✅ | ✅ | ✅ | — | Supabase Auth, database, realtime, Edge Functions and Koin setup |
| `jchucomponents-android` | ✅ | — | — | — | Android-only utilities: Context and lifecycle extensions, ViewModel base, media player and Google Play in-app updates |
| `jchucomponents-ui` | ✅ | ✅ | — | ✅ | Compose Multiplatform components for Android, iOS ARM and JVM desktop, plus Android-specific extras (resources, Coil, scaffolds) in `androidMain` |
| `jchucomponents-pdf` | ✅ | ✅ | — | — | Compose Multiplatform PDF reader with Android PdfRenderer and iOS PDFKit (iOS ARM targets) |
| `jchucomponents-media` | ✅ | ✅ | — | — | Compose Multiplatform video and audio player (Media3 and AVPlayer), with a ready full screen video screen |
| `jchucomponents-gallery` | ✅ | ✅ | — | — | Gallery grid and full screen viewer with zoom, video, share and save. Saving on iOS needs `NSPhotoLibraryAddUsageDescription` |
| `jchucomponents-navigation3` | ✅ | ✅ | — | ✅ | Compose Multiplatform Navigation 3 annotations, helpers and KSP processor (iOS ARM targets) |
| `jchucomponents-bom` | ✅ | ✅ | ✅ | ✅ | Aligned versions for every module |

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The Swift package complements the shared Kotlin code with
`JchuComponentsCore`, `JchuComponentsExtensions`, `JchuComponentsSwiftUI`,
`JchuComponentsNavigation` and the optional native `JchuComponentsPay` product.
`JchuComponentsSwiftUI` also includes `JchuPdfReaderView` for remote PDFs on iOS.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## Installation

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The examples below use `3.0.0-beta05`. Replace it with the
[latest available release](https://github.com/Jeluchu/jchucomponents/releases).

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
### Kotlin Multiplatform

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
KMP artifacts are published to the `jchucomponents-maven` repository (see below). Add only the modules needed by
your shared source set:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(
                "io.github.jeluchu:jchucomponents-foundation:3.0.0-beta05"
            )
            implementation(
                "io.github.jeluchu:jchucomponents-network:3.0.0-beta05"
            )
            implementation(
                "io.github.jeluchu:jchucomponents-ui:3.0.0-beta05"
            )
        }
    }
}
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The available KMP artifacts are:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```text
io.github.jeluchu:jchucomponents-foundation
io.github.jeluchu:jchucomponents-android
io.github.jeluchu:jchucomponents-config
io.github.jeluchu:jchucomponents-network
io.github.jeluchu:jchucomponents-ui
io.github.jeluchu:jchucomponents-pdf
io.github.jeluchu:jchucomponents-pay
io.github.jeluchu:jchucomponents-prefs
io.github.jeluchu:jchucomponents-qr
io.github.jeluchu:jchucomponents-room
io.github.jeluchu:jchucomponents-supabase
io.github.jeluchu:jchucomponents-navigation3
io.github.jeluchu:jchucomponents-bom
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
`jchucomponents-android` is Android-only. It replaces the former
`jchucomponents-core`, `jchucomponents-ktx` and `jchucomponents-app-updates`
modules; their Kotlin packages are unchanged. Portable helpers that used to
live in `core` and `ktx` (`States`, `ListStates`, UUID/random helpers,
`noCrash`/`doOn*` and `Job.cancelIfActive`) now live in
`jchucomponents-foundation`.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
`jchucomponents-pay` wraps RevenueCat's official Kotlin Multiplatform SDK for
purchases from common Kotlin on Android and iOS. Its RevenueCat SDK dependency is
limited to those platforms, so it does not currently target macOS.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Most listed artifacts contain Android, iOS ARM64 and macOS ARM64 variants.
The exceptions are `jchucomponents-room`, `jchucomponents-navigation3`,
`jchucomponents-pdf`, `jchucomponents-pay`, and
`jchucomponents-ui`, which currently contain
Android, `iosArm64`, and `iosSimulatorArm64`; and
`jchucomponents-android`, which is Android-only. Its Google Play update controller
is intended for apps distributed through Google Play; consumers provide their own
update interface.
Every artifact is served complete from the `jchucomponents-maven` repository; use it
in applications. The Release workflow also asks JitPack to build each tag
(`com.github.jeluchu.jchucomponents:*`), but JitPack's Linux builds do not produce the
Apple KLIB variants and it rewrites the Gradle metadata of KMP modules, which breaks
their resolution, so KMP modules must not be consumed from JitPack.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
`jchucomponents-foundation` also provides `JchuLocaleProvider` for reading the
system language from shared code. `getPlatformLanguageCode()` maps Spanish in
the United States to `es-US` and returns the base language code for other
regional locales; `getLanguageTag()` exposes the full BCP 47 tag where the
platform provides one.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
`jchucomponents-ui` is a Kotlin Multiplatform module. Its common code compiles for
Android, `iosArm64`, `iosSimulatorArm64` and JVM desktop. The platform-bound
components that use `R`, `Context`, `View`, `Bitmap`, Android resource APIs or Android
Coil requests live in its `androidMain`, so Android applications get them from the same
dependency.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
### Android

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Add the `jchucomponents-maven` repository to `settings.gradle.kts`:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://raw.githubusercontent.com/jeluchu/jchucomponents-maven/main")
    }
}
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Use the BOM to keep every module on the same version:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
dependencies {
    implementation(
        platform("io.github.jeluchu:jchucomponents-bom:3.0.0-beta05")
    )
    implementation("io.github.jeluchu:jchucomponents-ui")
    implementation("io.github.jeluchu:jchucomponents-android")
}
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
`jchucomponents-pdf` provides a Compose Multiplatform PDF reader route on Android,
`iosArm64` and `iosSimulatorArm64`, using PdfRenderer/FileProvider on Android and
PDFKit/native sharing on iOS. Add it to `commonMain`, register
`pdfReaderKmpEntries(backStack)` and navigate with
`PdfReaderKmpRoutes.Reader(url = remotePdfUrl)`.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
### Multiplatform payments

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
For a shared RevenueCat integration on Android and iOS, add the KMP artifact
to `commonMain`:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.jeluchu:jchucomponents-pay:3.0.0-beta05")
        }
    }
}
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Initialize it once with the API key for the current store, then load the active
offering and make purchases from shared Kotlin:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
import com.jeluchu.pay.revenuecat.Payment
import com.jeluchu.pay.revenuecat.initPayment

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
initPayment(
    apiKey = revenueCatApiKey,
    isDebug = isDebug,
    subscriptionName = "premium"
)

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
val billingInfo = Payment.loadBillingInfo()
val purchaseResult = Payment.purchaseResult(Payment.ProductsType.MONTHLY)
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The artifact uses RevenueCat's Kotlin Multiplatform SDK 3.6.0 and currently
targets Android, `iosArm64`, and `iosSimulatorArm64`. macOS is not included
because the upstream KMP SDK does not currently publish a macOS target. See
the [module README](jchucomponents-pay/README.md) for callbacks, restore,
subscription status, and plan switching.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
### Swift Package Manager

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Add the following package URL in Xcode:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```text
https://github.com/Jeluchu/jchucomponents-spm
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Select the `JchuComponents` product and import the modules needed by the
application:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```swift
import JchuComponentsCore
import JchuComponentsExtensions
import JchuComponentsSwiftUI
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
For the native RevenueCat integration, also select and import the optional
product:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```swift
import JchuComponentsPay
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The Swift package currently requires iOS 26.0 or newer. Releases live in the
dedicated `jchucomponents-spm` repository so consumers do not clone the full
Kotlin and Android monorepo.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## Network quick start

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Create a platform-specific Ktor engine from shared Kotlin:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
val client = createHttpClient(
    HttpClientConfiguration(
        baseUrl = "https://example.com/api/",
        enableLogging = isDebug,
        defaultHeaders = mapOf("X-Client" to "my-app"),
    )
)
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
`createHttpClient` uses Ktor's Android engine on Android and Darwin engine on
iOS and macOS. `HttpClientConfiguration` controls JSON, caching, timeouts,
response validation, logging and sensitive headers.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The v3 network result models and flow helpers belong to
`jchucomponents-network`:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
import com.jeluchu.jchucomponents.network.extensions.flow.flowCollector
import com.jeluchu.jchucomponents.network.extensions.flow.flowResourceCollector
import com.jeluchu.jchucomponents.network.extensions.handleFailure
import com.jeluchu.jchucomponents.network.models.Failure
import com.jeluchu.jchucomponents.network.models.Resource
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Their previous `jchucomponents-core` packages were removed during the v3 alpha
cycle.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## Room quick start

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Apply the shared runtime defaults to a Room 3 builder while retaining access to
all application-specific configuration:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
val database = Room.databaseBuilder<AppDatabase>(context, "app.db")
    .configureJchuRoom {
        addMigrations(
            sqlMigration(
                startVersion = 1,
                endVersion = 2,
                "ALTER TABLE task ADD COLUMN archived INTEGER NOT NULL DEFAULT 0"
            )
        )
    }
    .build()
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The consuming module must apply KSP and add the
`androidx.room3:room3-compiler` dependency itself. The runtime module does not
enable destructive migrations or choose a database path.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## Navigation 3 code generation

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
`jchucomponents-navigation3` provides Navigation 3 annotations and back-stack
helpers in `commonMain`. Its KSP processor can generate typed route keys and
entry providers from shared `@Screen` composables for Android and iOS ARM
targets (`iosArm64` and `iosSimulatorArm64`). Configure KSP with
`kspCommonMainMetadata` in the module containing those screens. The host still
supplies its Navigation 3 UI dependency and root `NavDisplay`.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
`jchucomponents-navigation3` also provides Koin `inject()`/`injectByParams()` helpers on
Android, JVM, `iosArm64` and `iosSimulatorArm64`, using Koin's multiplatform Compose
ViewModel APIs. Navigation 3 1.2.0 has no `iosX64` or macOS variants.
The runtime module is independent of `jchucomponents-ui`. The processor groups
screens by graph, uses each composable name as its default route, and wires
typed arguments, back callbacks, cross-graph navigation and app-owned custom
actions. See the [module README](jchucomponents-navigation3/README.md) for KMP
and Android setup, and the **Navigation code generation** example in the
Android catalog.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The Swift package also provides `JchuComponentsNavigation`, a SwiftUI `@Screen`
macro and graph plugin. Annotated screens generate a typed route enum per graph,
including associated arguments and a switch to each destination view. For KMP
ViewModels, `@ScreenKoinViewModel` can infer the factory from the property type;
for example, `UserViewModel` uses `KoinWrapper.userForScreen()`:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```swift
@Screen(graph: "Wallet")
struct WalletScreen: View {
    @ScreenKoinViewModel
    @StateViewModel private var viewModel: UserViewModel

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
    var body: some View { WalletContent(viewModel: viewModel) }
}
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Factories follow `<lowerCamel ViewModel name without ViewModel>ForScreen`; the
macro forwards `@RouteArgument` values by name. Use `arguments: []` when the
ViewModel needs no route values, or pass `factory:` explicitly for a custom
factory name. The iOS catalog registers generated routes on its root
`NavigationStack`.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## Supabase quick start

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Register the shared Supabase client from the same Koin graph used by the app
repositories:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
val supabaseModule = jchuSupabaseModule(
    JchuSupabaseConfig(
        url = BuildKonfig.SUPABASE_URL,
        publishableKey = BuildKonfig.SUPABASE_PUBLISHABLE_KEY,
        auth = JchuSupabaseAuthConfig(
            flowType = JchuSupabaseAuthFlowType.PKCE,
            alwaysAutoRefresh = true,
            autoLoadFromStorage = true,
            autoSaveToStorage = true,
            defaultRedirectUrl = "com.example.app://auth-callback",
            scheme = "com.example.app",
            host = "auth-callback"
        )
    )
)
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Repositories can depend on `JchuSupabaseDatabase`, `JchuSupabaseAuth`,
`JchuSupabaseFunctions` or `JchuSupabaseRealtime`. Database and Function
operations return `Flow<Resource<Failure, T>>`; Auth returns a typed
`JchuSupabaseAuthFailure` so login screens can distinguish invalid credentials,
unconfirmed email, weak password, rate limiting, session expiry and network
failures.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Registration reports whether Supabase created a session or is waiting for the
email confirmation link:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
auth.signUpWithEmail(
    email = email,
    password = password,
    redirectUrl = "com.example.app://auth-callback",
    metadata = buildJsonObject {
        put("display_name", displayName)
        put("requested_account_type", "shop")
    }
).collect { resource ->
    if (resource is Resource.Success) {
        val result = resource.data ?: return@collect
        if (result.requiresEmailConfirmation) {
            showCheckYourEmail()
        } else {
            openAuthenticatedArea()
        }
    }
}
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Forward the Android or Apple deep-link URL to
`auth.handleAuthCallback(url)`. Observe `auth.sessionState` during app startup;
it differentiates initialization, restored/authenticated sessions, sign-out and
refresh failures. Password recovery, confirmation resend, password update,
manual refresh, local session clearing and local/global sign-out are also
available on `JchuSupabaseAuth`.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The default Supabase session and PKCE caches are used unless custom
`SessionManager` and `CodeVerifierCache` implementations are supplied. Inject
platform-secure implementations when the application requires explicit token
encryption or retention policies. Never use `user_metadata` as an authorization
source: roles, shop ownership and administrator approval must be enforced by
database data, RLS and server-side functions.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
PostgREST RPCs are available through `database.rpc(...)`. Edge Functions accept
idempotency and correlation identifiers without allowing callers to override
the Supabase authentication headers:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
functions.invoke<AwardPointsRequest, AwardPointsResponse>(
    name = "award-points",
    body = request,
    options = JchuSupabaseFunctionOptions(
        idempotencyKey = request.operationId,
        correlationId = request.correlationId
    )
)
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Basic table access remains available for ordinary RLS-protected data:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
@Serializable
data class Profile(
    val id: String,
    val name: String
)

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
object ProfileTable : JchuSupabaseTable<Profile> {
    override val name: String = "profiles"
}

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
class ProfileRepository(
    database: JchuSupabaseDatabase
) {
    private val profiles = database.table(ProfileTable)

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
    fun profile(id: String): Flow<Resource<Failure, Profile>> =
        profiles.findById(id)

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
    fun updateProfile(profile: Profile): Flow<Resource<Failure, Profile>> =
        profiles.updateById(
            id = profile.id,
            value = profile
        )
}
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The first Supabase module intentionally excludes Storage. It focuses on Auth,
PostgREST database access, Realtime wiring, Edge Functions, Koin and resource
flow helpers for Android, iOS and macOS KMP apps.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## API stability

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
- Alpha releases may introduce source and binary-breaking changes.
- Beta releases stabilize the public API; breaking changes should be rare and
  documented.
- Release candidates accept fixes and documentation changes unless a critical
  API issue is found.
- Stable releases follow semantic versioning.
- Public Kotlin API changes are checked by the binary compatibility validator.
- Removed or renamed APIs are recorded in [CHANGELOG.md](CHANGELOG.md).

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Experimental APIs should be explicitly marked with `@RequiresOptIn`. Once an
API becomes stable, incompatible changes require a deprecation cycle whenever
practical.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## Development

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The repository includes an Android catalog in `app` and an iOS catalog in
`samples/iosApp`.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Run the repository-wide Android and Kotlin checks:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```bash
./gradlew ciCheck
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
This validates binary APIs, tests, debug and release assemblies, and all local
Maven publications. See the [consumer guide](docs/getting-started.md) for
focused setup and examples for every module.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Inspect Kotlin formatting without modifying source files:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```bash
./gradlew ktlintCheck
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
HTML and plain-text reports are generated under each module's
`build/reports/ktlint` directory. The check is currently advisory and does not
fail CI. Apply safe automatic fixes to one module at a time:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```bash
./gradlew :jchucomponents-foundation:ktlintFormat
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Review the resulting diff before continuing with another module because some
rules, such as file naming, require a manual decision.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Build the Android catalog:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```bash
./gradlew :app:assembleDebug
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Verify the artifacts as an external KMP consumer after publishing them locally:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```bash
./gradlew \
  :jchucomponents-foundation:publishToMavenLocal \
  :jchucomponents-config:publishToMavenLocal \
  :jchucomponents-network:publishToMavenLocal \
  :jchucomponents-pay:publishToMavenLocal \
  :jchucomponents-prefs:publishToMavenLocal \
  :jchucomponents-qr:publishToMavenLocal \
  :jchucomponents-room:publishToMavenLocal \
  :jchucomponents-supabase:publishToMavenLocal

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
./gradlew \
  -p smoke-tests/kmp-consumer \
  compileAndroidMain \
  compileKotlinIosSimulatorArm64 \
  compileKotlinMacosArm64
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
The smoke project reserves `io.github.jeluchu` for Maven Local, ensuring the
check cannot silently consume an already published release from a published release.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Build the Swift package after assembling the XCFramework:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```bash
./gradlew \
  :jchucomponents-foundation:assembleJchuComponentsCoreReleaseXCFramework

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
xcodebuild \
  -scheme JchuComponents-Package \
  -destination 'generic/platform=iOS Simulator' \
  build
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
For contributions:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
1. Open a bug report or feature request.
2. Discuss the proposed public API for larger changes.
3. Add implementation, tests and documentation.
4. Open a [pull request](https://github.com/Jeluchu/jchucomponents/pulls).

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## Synchronizing localizations

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
[`scripts/sync_strings.py`](scripts/sync_strings.py) synchronizes Android
`strings.xml` resources into an Apple `Localizable.xcstrings` catalog. It adds
new keys and locales, updates translations, converts placeholders such as
`%1$s` to `%1$@` and ignores non-translatable strings.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Register it once as a Gradle task in the Android application module:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```kotlin
tasks.register<Exec>("syncIosStrings") {
    group = "localization"
    description = "Syncs Android strings into the iOS String Catalog"
    commandLine(
        "python3",
        rootProject.file("scripts/sync_strings.py"),
        "--xcstrings",
        rootProject.file(
            "iosApp/iosApp/resources/strings/Localizable.xcstrings"
        ),
        "--android-res",
        project.file("src/main/res"),
        "--delete-missing",
    )
}
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
From then on, synchronization only requires running the Gradle task:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```bash
./gradlew :androidApp:syncIosStrings
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
It can also be saved as an Android Studio **Gradle Run Configuration**:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
- Name: `Sync localizables`
- Run: `:androidApp:syncIosStrings`
- Gradle project: the root KMP project

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
This exposes synchronization as a one-click action from the IDE. Enable
**Store as project file** if the run configuration should be shared with the
rest of the team.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Remove `--delete-missing` when Apple-only keys must be preserved. Add
`"--dry-run"` to `commandLine` when the task should only preview changes.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## Release process

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Tagged `3.*` versions trigger the release workflow. It validates the Gradle
version, API compatibility, tests, Android publications and the Swift package;
then it publishes the signed Android and KMP artifacts, including Navigation 3,
Play Store updates, and the BOM to the `jchucomponents-maven` repository and prepares the dedicated
SwiftPM repository.
JitPack builds the same Git tag on demand when a consumer requests that version;
it does not need a separate manual upload.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
Before tagging, update `jchucomponents` in `gradle/libs.versions.toml` and make
sure CI passes on `v3`:

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
```bash
git tag -a 3.0.0-alpha11 -m "3.0.0-alpha11"
git push origin v3
git push origin 3.0.0-alpha11
```

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
SwiftPM publication additionally requires the repository variable
`SPM_REPOSITORY_ENABLED=true` and a `SPM_REPOSITORY_TOKEN` secret with write
access to `Jeluchu/jchucomponents-spm`.

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
## License

| `jchucomponents-web` | ✅ | ✅ | — | — | Web view and web screen with progress, history, reload, share and open in browser 
JchuComponents is available under the [Apache License 2.0](LICENSE).
