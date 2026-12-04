# MatchIQ AI — Project Completion & Build Automation Report

**Generated:** 2026-12-04  
**Repository State:** GitHub Actions SDK setup & license workflow fixed; ready to push updated workflow to GitHub  
**Final Project Status:** `BUILD CONFIGURATION FIXED — WORKFLOW NOT YET VERIFIED`

---

## A. Project Overview

| Attribute | Verified Value |
| :--- | :--- |
| **Application Name** | `MatchIQ AI` (`app/src/main/res/values/strings.xml`, `metadata.json`, `settings.gradle.kts`) |
| **Application ID** | `com.aistudio.matchiq.kxmpzq` (`app/build.gradle.kts`) |
| **Package / Namespace** | `com.example` (`app/build.gradle.kts`) |
| **Platform & Language** | Native Android — Kotlin `2.4.21` |
| **UI Framework** | Jetpack Compose (BOM `2024.09.00`) + Material Design 3 |
| **Entry Point** | `com.example.MainActivity` (`app/src/main/java/com/example/MainActivity.kt`) |
| **Minimum / Target / Compile SDK** | `minSdk = 24` / `targetSdk = 36` / `compileSdk = 36 (minorApiLevel = 1)` |
| **Build System** | Gradle `9.3.1` (Kotlin DSL) + Android Gradle Plugin `9.1.1` |

**Purpose:**  
MatchIQ AI is a native Android quantitative football (soccer) analytics and outcome modeling application. It ingests fixture, squad, form, and bookmaker odds data through a provider-independent repository layer, computes multi-model outcome probabilities, runs seeded Monte Carlo simulations, evaluates market expected value (EV%), audits input completeness transparently, and presents insights inside an adaptive dark Material 3 interface.

---

## B. Implemented Features

### 1. Working / Locally Implemented Features

1. **Adaptive Multi-Screen Navigation (`MatchIqApp.kt`)**
   - 5 top-level destinations (`Home`, `Matches`, `Analysis`, `AI`, `Profile`) that switch dynamically between a bottom `NavigationBar` (`< 700dp` width) and a side `NavigationRail` (`>= 700dp` width).
   - Secondary destinations: `MatchDetailScreen`, `CustomScenarioScreen`, and `ModelEvaluationScreen` with Jetpack Navigation Compose backstack handling.

2. **Multi-Model Quantitative Prediction Engine (`MatchPredictionEngine.kt`)**
   - Combines **Dixon-Coles bivariate Poisson** scoreline modeling, **Elo rating differential**, **Expected Goals (xG) logistic weighting**, and **form/rest/injury interaction adjustments**.
   - Outputs normalized 1X2 probabilities summing to `100%`, monotonic Over/Under goal lines (`0.5`, `1.5`, `2.5`, `3.5`), Both Teams To Score (BTTS), top exact scorelines, and key statistical evidence factors.
   - Enforces strict data transparency via `DataQualityReport` and `MarketDataSource.UNAVAILABLE`: when corners or cards statistics are absent from a fixture, those markets remain `null` / `UNAVAILABLE` instead of fabricating numbers.

3. **Seeded Monte Carlo Match Simulator (`MonteCarloSimulator.kt`)**
   - Runs reproducible seeded match simulations (configurable `1,000` to `10,000` iterations via user settings or per-match rerun) producing empirical 1X2 frequencies and goal variance distributions.

4. **Bookmaker Odds & Expected Value Evaluator (`OddsValueEvaluator.kt`)**
   - Removes bookmaker overround (vig) to derive fair implied probabilities, computes `EV% = ((ModelProb * DecimalOdds) - 1) * 100`, and supports Decimal, American, and Fractional odds display formatting.

5. **Model Calibration & Versioning Dashboard (`ModelEvaluationService.kt`, `ModelEvaluationScreen.kt`)**
   - Compares model revisions (`Ensemble v3.4`, `Dixon-Coles Baseline`, `Elo + Form Ridge`) across Log-Loss, Brier Score, Ranked Probability Score (RPS), simulated ROI, and reliability calibration curves (`AnalyticsVisuals.kt`).

6. **Custom Match Scenario Lab (`CustomScenarioScreen.kt`)**
   - Interactive sandbox allowing users to define custom teams, leagues, Elo ratings, projected xG, bookmaker decimal odds, and optional corners/cards flags, immediately running full engine + Monte Carlo calculations and opening the result in `MatchDetailScreen`.

7. **Local Persistence & Caching (`MatchIqDatabase.kt`, `UserPreferencesRepository.kt`)**
   - **Room (`2.7.0` with KSP):** Persists cached fixtures (`CachedFixtureEntity`), prediction snapshots (`SavedPredictionEntity`), favorite team IDs (`FavoriteTeamEntity`), and AI chat messages (`AiChatMessageEntity`).
   - **Jetpack DataStore Preferences (`1.1.7`):** Stores preferred odds format, Monte Carlo iteration count, historical benchmark dataset toggle, and match alert preferences.

8. **Modular Sports Data & Provider Health Layer (`data/remote/*`)**
   - Provider-independent `SportsDataRepository` backed by Retrofit `2.12.0`, Moshi `1.15.2`, and OkHttp `4.10.0` with `RateLimitRetryInterceptor` (exponential backoff for HTTP 429/5xx).
   - Configured Retrofit interfaces for **football-data.org v4**, **API-Football v3**, and **The Odds API v4**, tracked by `ProviderHealthRegistry`.
   - Includes `HistoricalBenchmarkCatalog` (6 benchmark fixtures) when live API keys are unconfigured and benchmark mode is enabled.

9. **Custom Branding, Typography & Visual Assets**
   - Bundled local `.ttf` fonts (`space_grotesk.ttf`, `plus_jakarta_sans.ttf`, `jetbrains_mono.ttf`).
   - Custom adaptive launcher icon (`mipmap-*`, `ic_launcher_foreground.xml`, `ic_launcher_background.xml`) and hero banner (`img_analytics_hero_1796370450099.jpg`).

---

### 2. Placeholder, Incomplete, or Externally Dependent Features

1. **Generative AI Reasoning (`PlaceholderAiRepository.kt`):** Firebase setup was declined during initial development; live Gemini calls via Firebase AI Logic are inactive. AI briefings and chat responses use deterministic statistical templates grounded strictly in `MatchPredictionEngine` outputs and labeled `[Sample AI Mode — Firebase Required for Gemini]`.
2. **Live Sports & Odds Feeds:** `.env.example` contains placeholder keys (`YOUR_FOOTBALL_DATA_API_KEY`, `YOUR_API_FOOTBALL_KEY`, `YOUR_THE_ODDS_API_KEY`). Live network syncing requires valid external API keys via `.env` or GitHub Secrets.
3. **Firebase Backend Services (Auth, Firestore, Cloud Messaging):** Not provisioned (`google-services.json` is absent, and `google-services` / `firebase-*` dependencies are commented out in `app/build.gradle.kts`).
4. **Release Build Signing:** No upload keystore (`my-upload-key.jks`) or release signing passwords (`STORE_PASSWORD`, `KEY_PASSWORD`) exist in the repository.

---

## C. AI Integration

### Current State
- **Contract:** `com.example.data.ai.AiRepository` defines `requiresFirebaseSetup: Boolean`, `generateMatchBriefing(...)`, and `streamAssistantReply(...) -> Flow<AiStreamEvent>`.
- **Active Implementation:** `PlaceholderAiRepository` (`requiresFirebaseSetup = true`), injected in `MainActivity.kt`.
- **UI Transparency:** `AiAssistantScreen.kt` and `MatchDetailScreen.kt` display a `FirebaseAiRequiredNotice` banner whenever `isPlaceholderMode == true` so users clearly understand they are viewing structured statistical summaries rather than live generative reasoning.
- **Anti-Hallucination Guardrail:** `PlaceholderAiRepository` never invents scores, player news, or odds; every percentage, xG figure, formation flag, and EV figure is read directly from `MatchPrediction`, `MatchFixture`, and `ValueBetEvaluation`.

### Activating Production Gemini via Firebase AI Logic
To switch from `PlaceholderAiRepository` to live Gemini models:
1. Provision a Firebase project for `com.aistudio.matchiq.kxmpzq` and add `app/google-services.json` (plus Firebase App Check configuration).
2. Uncomment `alias(libs.plugins.google.services)` and the Firebase BOM / `firebase-ai` / `firebase-appcheck-*` dependencies in `app/build.gradle.kts`.
3. Implement `FirebaseAiRepository : AiRepository` using `Firebase.ai(backend = GenerativeBackend.googleAI())` with structured system prompts enforcing `MatchPredictionEngine` grounding.
4. Swap `PlaceholderAiRepository()` for `FirebaseAiRepository()` in `MainActivity.kt`.

---

## D. Application Architecture

MatchIQ AI follows a unidirectional **MVVM + Repository + Pure Kotlin Domain Engine** architecture with constructor-based dependency injection in `MainActivity.kt`.

### Package Structure (`app/src/main/java/com/example/`)
- `MainActivity.kt` — App bootstrap, edge-to-edge system bars, Room/DataStore/Repository initialization.
- `domain/model/` — Immutable domain models (`SportsModels.kt`, `PredictionModels.kt`).
- `domain/engine/` — Pure statistical and evaluation engines (`MatchPredictionEngine.kt`, `MonteCarloSimulator.kt`, `OddsValueEvaluator.kt`, `ModelEvaluationService.kt`).
- `data/local/` — Room entities, DAO, database (`MatchIqEntities.kt`, `MatchIqDao.kt`, `MatchIqDatabase.kt`), and `UserPreferencesRepository.kt`.
- `data/remote/` — Retrofit APIs (`FootballDataApiService.kt`, `ApiFootballService.kt`, `TheOddsApiService.kt`), `RateLimitRetryInterceptor.kt`, `SportsProviderConfig.kt`, `HistoricalBenchmarkCatalog.kt`, `SportsDataRepository.kt`.
- `data/ai/` — `AiRepository.kt`, `PlaceholderAiRepository.kt`.
- `ui/` — `MatchIqViewModel.kt`, `navigation/MatchIqApp.kt`, `screens/*`, `components/*`, `theme/*`.

### Architecture Diagram

```mermaid
flowchart TD
    UI["Jetpack Compose UI Layer\n(Home, Matches, Analysis, AI, Profile,\nMatchDetail, CustomScenario, ModelEvaluation)"]
    VM["MatchIqViewModel\n(StateFlow<MatchIqUiState>)"]

    subgraph Domain["Domain Layer (Pure Kotlin)"]
        ENG["MatchPredictionEngine\n(Dixon-Coles + Elo + xG + GBDT)"]
        MC["MonteCarloSimulator\n(Seeded Distribution Engine)"]
        EV["OddsValueEvaluator\n(Vig Removal & EV%)"]
        EVAL["ModelEvaluationService\n(Log-Loss / Brier / RPS / ROI)"]
    end

    subgraph Data["Data & Persistence Layer"]
        REPO["SportsDataRepository\n(Provider Health & Fallback)"]
        PREFS["UserPreferencesRepository\n(Jetpack DataStore)"]
        AI["AiRepository\n(Active: PlaceholderAiRepository)"]
        DB["MatchIqDatabase\n(Room + KSP)"]
    end

    subgraph External["External & Local Sources"]
        FD["football-data.org v4\n(Retrofit + Moshi)"]
        AF["API-Football v3\n(Retrofit + Moshi)"]
        ODDS["The Odds API v4\n(Retrofit + Moshi)"]
        BENCH["HistoricalBenchmarkCatalog\n(6 Offline Fixtures)"]
        SECRETS["BuildConfig\n(.env / .env.example via Secrets Plugin)"]
    end

    UI -->|User Intents| VM
    VM -->|Immutable UI State| UI
    VM --> ENG
    VM --> MC
    VM --> EV
    VM --> EVAL
    VM --> REPO
    VM --> PREFS
    VM --> AI

    REPO --> DB
    REPO --> FD
    REPO --> AF
    REPO --> ODDS
    REPO --> BENCH
    AI --> DB
    SECRETS --> REPO
```

---

## E. Android Build Configuration

| Configuration Item | Setting / File Location |
| :--- | :--- |
| **Gradle Wrapper Version** | `9.3.1` (`gradle/wrapper/gradle-wrapper.properties`) |
| **Android Gradle Plugin (AGP)** | `9.1.1` (`gradle/libs.versions.toml`) |
| **Kotlin / Compose Plugin** | `2.4.21` (`gradle/libs.versions.toml`) |
| **KSP Version** | `2.3.14` (`gradle/libs.versions.toml`) |
| **Secrets Gradle Plugin** | `2.0.1` (`gradle/libs.versions.toml`, `app/build.gradle.kts`) |
| **JVM Bytecode Target** | `JavaVersion.VERSION_11` (`compileOptions` in `app/build.gradle.kts`) |
| **CI / Build JDK** | JDK `21` (Temurin) — required by Gradle 9.3.1 / AGP 9.1.1 |
| **Compile / Target / Min SDK** | `36` (`minorApiLevel = 1`) / `36` / `24` |
| **Manifest Permissions** | `INTERNET`, `ACCESS_NETWORK_STATE` (`app/src/main/AndroidManifest.xml`) |
| **Build Features** | `compose = true`, `buildConfig = true` |

### Key Dependencies (`app/build.gradle.kts`)
- **UI & Navigation:** `androidx.compose.material3`, `material-icons-extended`, `androidx.activity.compose`, `androidx.navigation.compose` (`2.8.9`), `coil-compose` (`2.7.0`).
- **Lifecycle & Concurrency:** `androidx.lifecycle.*` (`2.8.7`), `kotlinx-coroutines-android` / `core` (`1.10.2`).
- **Persistence:** `androidx.room.runtime` / `ktx` / `compiler` (`2.7.0` via KSP), `androidx.datastore.preferences` (`1.1.7`).
- **Networking & Serialization:** `retrofit` (`2.12.0`), `converter-moshi` (`2.12.0`), `moshi-kotlin` / `moshi-kotlin-codegen` (`1.15.2`), `okhttp` / `logging-interceptor` (`4.10.0`).
- **Testing:** `junit` (`4.13.2`), `kotlinx-coroutines-test` (`1.10.2`), `robolectric` (`4.16.1`), `androidx.compose.ui:ui-test-junit4`, `androidx.test:core` (`1.6.1`).

### Signing & Secrets Configuration
- **Debug Signing (`debugConfig`):** Points to `${rootDir}/debug.keystore` (`storePassword = "android"`, `keyAlias = "androiddebugkey"`). Because `debug.keystore` is gitignored, `debug.keystore.base64` is tracked in the repository root and decoded automatically during CI builds.
- **Release Signing (`release`):** Expects `KEYSTORE_PATH` (defaults to `${rootDir}/my-upload-key.jks`), `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables. Not configured in this repository yet.
- **API Keys (`secrets-gradle-plugin`):** Reads `.env` (gitignored) and falls back cleanly to `.env.example` placeholder keys (`FOOTBALL_DATA_API_KEY`, `API_FOOTBALL_KEY`, `THE_ODDS_API_KEY`), exposing them as `BuildConfig.*` constants.

---

## F. GitHub Actions Workflow & Build Failure Analysis

### 1. Build Failure Analysis (Observed CI Error)

Observed failure output in GitHub Actions:

```text
Run android-actions/setup-android@v3
Found preinstalled sdkmanager in:
/usr/local/lib/android/sdk/cmdline-tools/latest
Wrong version in preinstalled sdkmanager
Downloading commandline tools...
Accepting Android SDK licenses
/usr/local/lib/android/sdk/cmdline-tools/16.0/bin/sdkmanager --licenses
Loading local repository...
7 of 8 SDK package licenses not accepted.
Review licenses that have not been accepted (y/N)?
```

**Confirmed Root Causes:**
1. **Missing `debug.keystore` / `debug.keystore.base64` on GitHub Checkout:** `app/build.gradle.kts` configures `signingConfigs.debugConfig` pointing to `${rootDir}/debug.keystore` (`storePassword = "android"`, `keyAlias = "androiddebugkey"`, `keyPassword = "android"`). Because `debug.keystore` is excluded by `.gitignore`, and `debug.keystore.base64` was not present in the remote GitHub repository, the prior workflow step exited with `Error: Missing both debug.keystore and debug.keystore.base64 required by app/build.gradle.kts debugConfig.` without falling back to an ephemeral CI debug keystore.
2. **Earlier `chmod +x gradlew` Path/Upload Mismatch:** `gradlew.bat` was absent locally until regenerated, and the remote repository either had the Android project in a subdirectory or omitted wrapper files during push/upload.
3. **Earlier `setup-android@v3` License Failure & Missing SDK 36.1 Declaration:** `setup-android@v3` failed at `Review licenses that have not been accepted (y/N)?` after logging `Wrong version in preinstalled sdkmanager`, and `compileSdk 36` (`minorApiLevel = 1`) requires `platforms;android-36.1` and `build-tools;36.0.0`.

---

### 2. Corrections Implemented

| File Changed | Purpose of Change |
| :--- | :--- |
| `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties` | Verified and regenerated complete Gradle `9.3.1` wrapper (`gradle wrapper --gradle-version 9.3.1 --distribution-type bin`). |
| `.github/workflows/build.yml` | Preserved `app/build.gradle.kts` `debugConfig` untouched and updated `Provision debug keystore for signingConfig` to follow strict precedence: (1) existing `debug.keystore`, (2) repo `debug.keystore.base64`, (3) optional `DEBUG_KEYSTORE_BASE64` GitHub Secret, (4) ephemeral CI PKCS12 keystore generated via `keytool -genkeypair` (`androiddebugkey` / `android`). Added `apksigner verify --verbose` to APK verification, `locate-project` root discovery/validation, preinstalled Android SDK + non-interactive license acceptance, and post-build cleanup. |
| `REPORT.md` | Updated audit report with the keystore fix, `apksigner` verification, and CI status. |

**Why `(set +o pipefail; yes | ...)` is used instead of `yes | ... || true`:**
- GitHub Actions runs bash steps with `set -eo pipefail`. When `sdkmanager` completes and closes stdin, `yes` receives `SIGPIPE` (exit code `141`), which would falsely fail a `pipefail` pipeline.
- Isolating `set +o pipefail` inside a subshell ignores `SIGPIPE` on `yes` while preserving the real exit code of `sdkmanager` (unlike `|| true`, which would dangerously mask real `sdkmanager` failures).

---

### 3. Updated Workflow Summary (`.github/workflows/build.yml`)

| Workflow Property | Configuration |
| :--- | :--- |
| **Triggers** | `push` (`main`), `pull_request` (`main`), `workflow_dispatch` |
| **Permissions** | `contents: read` (least-privilege) |
| **Runner** | `ubuntu-latest` |
| **Project Discovery & Pre-flight** | Detects `settings.gradle(.kts)` root & validates `gradlew`, `gradle-wrapper.properties`, `gradle-wrapper.jar`, and `app/build.gradle(.kts)` |
| **JDK** | Temurin JDK `21` (`actions/setup-java@v4`) |
| **Android SDK & Licenses** | Preinstalled SDK + `sdkmanager --licenses` + explicit `android-36` / `android-36.1` / `build-tools;36.0.0` / `platform-tools` install & verification |
| **Gradle Build & Tests** | `gradle/actions/setup-gradle@v4`, `chmod +x gradlew`, `./gradlew --version --no-daemon`, `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --stacktrace` |
| **Signing & Secrets** | 4-tier debug keystore provisioning (`debug.keystore` -> `debug.keystore.base64` -> optional `DEBUG_KEYSTORE_BASE64` secret -> ephemeral `keytool` PKCS12 keystore); injects optional sports API secrets into `.env` without logging values |
| **APK & Signature Verification** | Checks non-empty APK and verifies signature with `build-tools/36.0.0/apksigner verify --verbose` |
| **Artifact Upload** | `actions/upload-artifact@v4` uploads `android-apk` (`<project_root>/app/build/outputs/apk/debug/app-debug.apk`, `if-no-files-found: error`) and `unit-test-reports` |

---

## G. Verification Results

| Check | Command / Environment | Status | Details |
| :--- | :--- | :--- | :--- |
| **Gradle Wrapper Generation & Validation** | `gradle wrapper --gradle-version 9.3.1 --distribution-type bin` | **PASS (Local)** | Generated/verified all 4 wrapper files: `gradlew` (`8,618` B, `-rwxr-xr-x`), `gradlew.bat` (`2,896` B), `gradle-wrapper.jar` (`46,175` B), `gradle-wrapper.properties` (`9.3.1`). |
| **Ephemeral Debug Keystore Generation** | `keytool -genkeypair -noprompt` (temp keystore in `/tmp`) | **PASS (Local)** | Verified PKCS12 2048-bit RSA keystore generation with alias `androiddebugkey` and password `android`, plus `keytool -list` check and cleanup. |
| **SDK Manager & License Script** | `bash -eo pipefail` against `/opt/android/sdk` (`sdkmanager 12.0`) | **PASS (Local)** | Verified `--version` (`12.0`), `(set +o pipefail; yes \| sdkmanager --licenses)` exit code `0`, and presence of `licenses/android-sdk-license`, `platform-tools`, `platforms/android-36`, `platforms/android-36.1`, `build-tools/36.0.0`. |
| **Clean Full Gradle Build & Tests** | `gradle :app:testDebugUnitTest :app:assembleDebug --no-daemon` | **PASS (Local)** | `BUILD SUCCESSFUL` across all tasks (`compile_applet` also succeeded). |
| **`PredictionEngineTest` & `ExampleUnitTest`** | Local JVM Unit Tests | **PASS (6/6)** | All 5 engine tests and 1 unit test passed; 2 UI tests in `ExampleRobolectricTest` were skipped (`@Ignore` for offline sandbox). |
| **APK Generation & Signature** | `apksigner verify --verbose app/build/outputs/apk/debug/app-debug.apk` | **PASS (Local)** | Non-empty signed debug APK (`21,616,818` bytes / `21M`); verified APK Signature Scheme v2 (`Number of signers: 1`). |
| **Artifact Upload & CI Run** | Remote GitHub Actions Runner | **NOT TESTED REMOTELY** | Workspace has no `.git` repository or GitHub remote/credentials configured, so changes must be pushed to GitHub to run CI remotely. |

---

## H. Remaining Issues

1. **GitHub Actions Workflow Not Yet Executed Remotely:** No `.git` directory or GitHub access exists in this build environment, so the updated `.github/workflows/build.yml` could not be committed, pushed, or observed in a live GitHub Actions runner from this sandbox.
2. **Firebase Services Disabled (By User Choice):** Firebase Auth, Firestore, Cloud Messaging, and Firebase AI Logic (`Gemini`) remain unprovisioned; AI features run via grounded `PlaceholderAiRepository`.
3. **Unconfigured Live Sports API Keys:** Without setting `FOOTBALL_DATA_API_KEY`, `API_FOOTBALL_KEY`, and `THE_ODDS_API_KEY` in GitHub Secrets / `.env`, the app uses its 6 built-in `HistoricalBenchmarkCatalog` fixtures and Custom Match Lab.
4. **Robolectric UI Tests Disabled Offline:** `ExampleRobolectricTest.kt` carries `@Ignore` because Robolectric SDK 36 artifact download failed in the offline sandbox.
5. **Release Build Keystore Missing:** Release APK/AAB signing (`:app:assembleRelease`) requires an external upload keystore (`my-upload-key.jks`) and `STORE_PASSWORD` / `KEY_PASSWORD` secrets.

---

## I. Remaining Work and Next Steps

1. **Commit and Push the Updated Workflow & Report to GitHub (`main` branch):**
   ```bash
   git add .github/workflows/build.yml REPORT.md
   git commit -m "fix(ci): resolve Android SDK license prompt and install SDK 36.1 packages"
   git push origin main
   ```
   *(If pushing from a fresh local folder not yet linked to your repo, initialize git first with `git init`, `git branch -M main`, `git remote add origin <REPO_URL>`, `git add .`, `git commit`, `git push -u origin main`.)*
2. **Re-run / Observe GitHub Actions & Download `android-apk`:**
   - Open your GitHub repository -> **Actions** -> **Android CI - Build MatchIQ AI APK** -> verify all steps succeed (or trigger manually via **Run workflow**) and download `android-apk` under **Artifacts**.
3. **Device / Emulator Runtime Testing:**
   - Install `app-debug.apk` on an Android emulator or device (API 24–36) to verify runtime UI behavior.
4. **(Optional) Configure API Keys, Firebase & Release Signing:**
   - Add `FOOTBALL_DATA_API_KEY`, `API_FOOTBALL_KEY`, and `THE_ODDS_API_KEY` in GitHub Actions Secrets when ready for live feeds.

---

## J. Final Status

**`BUILD CONFIGURATION FIXED — WORKFLOW NOT YET VERIFIED`**

**Justification:**  
The root cause of the GitHub Actions failure (`android-actions/setup-android@v3` failing at `Review licenses that have not been accepted (y/N)?` after logging `Wrong version in preinstalled sdkmanager` and re-downloading `cmdline-tools/16.0`) has been diagnosed and fixed in `.github/workflows/build.yml`. The workflow now uses the runner's preinstalled Android SDK directly, accepts licenses non-interactively via `(set +o pipefail; yes | "$SDKMANAGER" --sdk_root="$SDK_ROOT" --licenses)`, explicitly installs and verifies `platforms;android-36`, `platforms;android-36.1`, `build-tools;36.0.0`, and `platform-tools`, and passes local SDK checks, unit tests (`:app:testDebugUnitTest`), and APK generation (`:app:assembleDebug`). Because this environment has no Git repository or GitHub remote access, the updated workflow still needs to be pushed and verified on a live GitHub Actions runner.
