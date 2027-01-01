# ReGram

ReGram is an independent, unofficial Android messaging client built on the open-source Telegram Android codebase. It keeps the core messaging and voice features while adding a Material 3 Expressive interface, privacy controls, local message archiving, and a small native Rust core for storage and filtering.

ReGram is not affiliated with Telegram. Use your own API credentials, signing key, and Firebase configuration when building.

## Features

### Material 3 Expressive UI
- Custom light and dark palette based on a `#2563EB` seed color.
- Redesigned onboarding screen with full edge-to-edge layout and dark `#111318` background.
- Floating bottom tabs, tonal cards, rounded controls, and updated launcher icons.
- Profile hero card in Settings with quick Edit and QR actions.
- Phone number in the Profile hero card is masked by default; tap the number or the eye icon to reveal or hide it. The `@username` stays visible.

### Privacy and Ghost Mode
- **Ghost Mode** — block read receipts, typing indicators, and online status. Fine-grained switches hide read receipts, typing/recording/upload, online status, story views, and channel post views independently.
- **Per-Chat Ghost Overrides** — chat menu → Ghost Mode Overrides sets read, typing, story, and post view rules to Default, Always, or Never per chat.
- **Send Offline** — go offline immediately after sending a message.
- **Read on Interact** — mark messages as read only after replying or reacting.
- **Save Restricted Content** — allow saving, forwarding, and screenshots where content protection is normally applied.
- **Incognito Keyboard** — ask keyboards not to learn typed text.
- **Anonymous File Names** — send photos and videos as `photo.ext` / `video.ext` files.
- **Hide Preview in Recent Apps** — hide chats in the Android app switcher without blocking screenshots on Android 13+.

### Chat and Media
- **Hide Sponsored Messages** — hide promoted messages in channels and bots.
- **Show User / Chat ID & DC** — append account or chat identifiers and datacenter info to profile status.
- **Forward Without Quote** — extra menu action to forward a message without the original author header.
- **Hide Channel Share Button** — hide the round share button on channel posts.
- **Copy Username as @handle** — copy `@username` instead of a `t.me` link.
- **Double-Tap Action** — choose reaction, reply, copy, or forward for double-tap gestures.
- **Regex Keyword Filter** — filter chat lists with a custom regular expression.

### Performance and UI Customization
- **Download Speed Boost** — use larger parallel download chunks.
- **Hide Stories** — hide the stories row in the chat list and profiles.
- **Hide Story Avatars** — tapping an avatar opens the profile instead of stories.
- **Hide Gift / Emoji Status** — hide gifts and emoji status on profiles.
- **Hide Last Message Preview** — show chat list previews under a spoiler.
- **Hide Profile Gifts & Actions** — hide gift buttons, gift tabs, and gift service messages.
- **Hide Premium & Badges Noise** — hide premium stars, verified badges, ratings, balance, and premium upsells.
- **Hide Banners & Prompts** — hide promo hints, PSA dialogs, similar channel cards, call rating, and permission prompts.
- **Hide Recent Launcher Shortcuts** — do not push recent or frequent chats to the Android launcher.

### Local Store
- **Anti-Delete Archive** — retain deleted messages in a local SQLite store under a trash mark.
- **Edit History** — keep every edit revision locally with word-level green/red diff highlights.
- **Archive Browser** — open ReGram Archive from settings or a chat menu to search, delete entries with confirmation, set TTL (7/30/90 days), and export JSON.
- Native support comes from the `rust_core` module (`regram_core`) using SQLite and regex, with Java fallbacks where applicable.
- ReGram settings are stored in SharedPreferences under `regram_config`.

## Project Structure

- `TMessagesProj` — main Android library, UI, client logic, and JNI code.
- `TMessagesProj_App` — application module for ReGram (`applicationId: com.regram.messenger`).
- `rust_core` — Rust crate with JNI bridge, SQLite archive store, and regex filter.
- `TMessagesProj_Modules` — bundled third-party Android modules.
- `.github/workflows/build.yml` — GitHub Actions workflow for debug and release builds.

## Requirements

### Android and Java
- JDK 21 (source/target compatibility is Java 17)
- Android SDK Platform 36
- Android Build-Tools 36.0.0
- Android NDK 27.2.12479018
- CMake 3.22.1
- Android Studio 2025.1.4 or newer (optional for local Gradle builds)

### Rust
- Rust toolchain with `rustup`
- `cargo-ndk`
- Android Rust targets:
  - `aarch64-linux-android`
  - `armv7-linux-androideabi`
  - `x86_64-linux-android`
  - `i686-linux-android`

## Local Build

1. Clone the repository with submodules:

   ```bash
   git clone --recursive https://github.com/26August/ReGram.git
   cd ReGram
   ```

   If submodules were not initialized:

   ```bash
   git submodule update --init --recursive --depth=1
   ```

2. Install Rust targets and `cargo-ndk`:

   ```bash
   rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android i686-linux-android
   cargo install cargo-ndk --locked
   ```

3. Build the Rust core:

   ```bash
   cd rust_core
   cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 -t x86 -o ../TMessagesProj/src/main/jniLibs build --release
   cd ..
   ```

4. Create `local.properties` in the project root:

   ```properties
   sdk.dir=/path/to/Android/Sdk
   APP_ID=your_api_id
   APP_HASH=your_api_hash
   RELEASE_STORE_FILE=TMessagesProj/config/regram.keystore
   RELEASE_STORE_PASSWORD=your_store_password
   RELEASE_KEY_ALIAS=your_key_alias
   RELEASE_KEY_PASSWORD=your_key_password
   ```

   Use forward slashes or escaped backslashes for `sdk.dir` on Windows.

5. Place your signing keystore at `TMessagesProj/config/regram.keystore` and add your Firebase configuration file at `TMessagesProj_App/google-services.json`.

6. Make `gradlew` executable on Linux/macOS:

   ```bash
   chmod +x gradlew
   ```

7. Build a debug or release APK:

   ```bash
   # Debug APK
   ./gradlew :TMessagesProj_App:assembleDebug

   # Release APK
   ./gradlew :TMessagesProj_App:assembleRelease
   ```

   On Windows use `gradlew.bat` instead of `./gradlew`.

Generated APKs are written under `TMessagesProj_App/build/outputs/apk/`.

### Versioning

Default version values are stored in `gradle.properties`:

```properties
APP_VERSION_CODE=7494
APP_VERSION_NAME=13.5.0
```

Update these values locally before building a custom version.

## GitHub Actions CI Build

The workflow is defined in `.github/workflows/build.yml`.

### Required Repository Secrets

Add these secrets in GitHub repository settings:

- `APP_ID`
- `APP_HASH`
- `GOOGLE_SERVICES_JSON`
- `KEYSTORE_BASE64`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

`KEYSTORE_BASE64` must contain the base64-encoded `regram.keystore`.

### Manual Build (Debug or Release)

1. Open **Actions → Build ReGram → Run workflow**.
2. Select `build_type`:
   - `debug` — builds `assembleDebug` and uploads the artifact `regram-debug-apk`.
   - `release` — builds `assembleRelease` and publishes the APK files directly as GitHub Release assets for tag `v<version_name>` (no ZIP repack).
3. Optionally provide:
   - `version_name` — overrides `APP_VERSION_NAME` for that run.
   - `version_code` — overrides `APP_VERSION_CODE` for that run; must be an integer.

Pushing to `master` or `main` automatically runs a debug build.

## Acknowledgements

Thanks to the developers and maintainers whose work and information helped make ReGram possible:

- The Telegram Android team and contributors for the open-source Android client, API, and protocol documentation that form the base of this project.
- The Pingogram Android developers for visual and UI design inspiration used as a reference for the Material 3 Expressive layout.
- The entinyGram developers for feature behavior and porting references; only fork code covered by its permissive license is referenced, without its branding.
- The maintainers of the Rust crates and native dependencies used here, including `jni`, `regex`, `rusqlite`, `uniffi`, and the bundled native modules.

ReGram is an independent project and is not endorsed by or affiliated with Telegram or any other project mentioned above.
