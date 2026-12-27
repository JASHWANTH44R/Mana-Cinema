# Mana Cinema — Android App & Mobile Admin Panel

## Overview & Stack Notes
- **Platform:** Android (`minSdk 24`, `compileSdk 37`, `targetSdk 37`)
- **Language & UI:** **Kotlin + Jetpack Compose + Material 3** (built in this project template's native Jetpack Compose runtime rather than legacy Java XML Views; fully compatible with Android Studio).
- **Backend:** Firebase Cloud Firestore (named database configured in `app/src/main/res/values/firebase_applet_config.xml`), Firebase Auth (Google Sign-In via Jetpack Credential Manager), Firebase App Check, and Firebase AI Logic (Gemini).
- **Streaming Providers:** Live `CineDheuAdapter` targeting `https://code9xstudio.foxapp.workers.dev/api/` plus an extensible `CatalogueProviderAdapter` interface for registering MovieBox-compatible or custom HTTPS APIs via the Admin Console.

## Key Features Implemented
- **User App:** OLED obsidian + crimson Material 3 theme, portrait hero carousel, category pills (`TV Shows`, `Movies`, `Anime`, `Categories`), OTT platform shortcuts, Top 10 ranked carousel, unified deduplicated search with provenance badges, Details screen (`Overview`, `Episodes`, `Cast & Crew`, `More Like This`, `Watch Online`, policy-gated `Download`), Watchlist & Continue Watching sync, DownloadManager offline queue, Notifications inbox, Settings.
- **Gemini Cinema Concierge:** Multi-turn streaming chatbot powered by Firebase AI Logic (`gemini-4-hydrogen` with `ThinkingLevel.LOW`/`MEDIUM` and automatic failover to `gemini-3.5-flash-lite` with `ThinkingLevel.MINIMAL`).
- **Secure Admin Console:** Accessible only after server-verified `/admins/{uid}` check (or verified Firebase Auth bootstrap email claim `email_verified == true`). Includes Dashboard KPIs & Canvas chart, Content Management (bulk Enable/Disable All with `policyGeneration` precedence + metadata overrides), API Source Manager (add, edit, live health test with SSRF/redirect blocking, toggle, remove), Users & Members, Notifications composer/history, Download Control, App Management (versioning/maintenance/scheduled downtime), Analytics, and immutable Audit & Health Check logs with JSON export.

## Status & Known Limitations
- **Implemented:** Full Compose app, Google Sign-In, Firestore rules & real-time sync, live CineDheu adapter, SSRF-safe custom HTTPS source registry, policy-gated DownloadManager, Gemini AI Concierge, Mobile Admin Console.
- **Blocked / Deferred (not supplied in workspace):**
  - Separate standalone MovieBox backend source code & credentials were not attached; you can register any authorized MovieBox-compatible HTTPS endpoint via **Admin Console → APIs**.
  - Firebase Email/Password auth & FCM push-notification server credentials require manual enablement in the Firebase Console (the app currently uses Google Sign-In and real-time Firestore-synced in-app Notifications).
  - Coins/Tokens monetization gateway is intentionally omitted to avoid fake payment flows.

## Build, Test & Deploy Commands
```bash
# Compile debug APK
./gradlew :app:assembleDebug

# Run Kotlin compilation check
./gradlew :app:compileDebugKotlin

# Run unit tests
./gradlew :app:testDebugUnitTest

# Test Firestore security rules locally against emulator (port 8085)
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

## Admin Bootstrap Procedure
1. Sign in once with Google inside the app so your Firebase Auth UID is created.
2. In Firebase Console → Firestore (database ID from `app/src/main/res/values/firebase_applet_config.xml`), create `/admins/<your-uid>` with `{ "role": "SUPER_ADMIN" }`.
3. Never rely on client-editable profile fields to grant admin access.
4. For production releases, configure a release keystore via CI environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and register its SHA-1/SHA-256 fingerprints in Firebase.
