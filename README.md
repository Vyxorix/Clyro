# CLYRO

**CLYRO** is a free, open-source, offline-first, privacy-first personal productivity workspace and private Vault for Android (`com.vyxorix.clyro`), built with Kotlin, Jetpack Compose, and Material 3 under the GNU GPL-3.0 license.

## Core Principles
- **Offline-first & private:** No accounts, no cloud dependencies, no analytics, no telemetry, and no advertising SDKs.
- **No unnecessary permissions:** No `INTERNET` permission.
- **Reliable local persistence:** Room database with versioned schemas and DataStore preferences.

## Current Status
- **Phase 1 (Core Application):** Foundational application shell, Material 3 design system (dark `#0B0B0F` / warm amber `#FFB020`, light, and system themes), 5-tab navigation + Settings, Room v1 database foundation, DataStore preferences, and GitHub Actions CI.
- **Phase 2 (Clipboard Engine):** Manual capture, foreground system clipboard capture, Share Sheet (`ACTION_SEND` `text/plain`) intake, clipboard history with History/Pinned/Favorites/Archive/Trash views, inline search/collection/tag filtering, item editing/copy/share, duplicate detection, configurable retention, and recoverable deletion.
- **Phase 3 (Notes & Organization):** Notes (plain text, Markdown with live preview, rich text), code snippets with language metadata, crash-safe autosave, nested collections with custom colors/icons and safe non-destructive deletion, tag management, bulk organization actions, and Room schema migration (`v1 -> v2`).

## Building & Testing
Builds, Android lint, unit tests, and debug APKs are built via GitHub Actions (`.github/workflows/android-ci.yml`):
- Minimum Android API: **26** (Android 8.0)
- Compile SDK: **37** / Target SDK: **36**
- Build commands:
  ```bash
  gradle testDebugUnitTest lintDebug assembleDebug
  ```

## License
Licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE).
