<div align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/laya-banner-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="assets/laya-banner.png">
    <img src="assets/laya-banner-dark.png" width="1000" alt="Laya — Feel the rhythm">
  </picture>
  <h1>Laya</h1>
  <p><strong>Feel the rhythm — an open-source Android music player with a calm, Liquid Glass interface.</strong></p>
  <p>
    <a href="https://github.com/spidertox/Laya-/releases">
      <img src="https://img.shields.io/badge/Download-Releases-F02E65?style=for-the-badge&logo=android&logoColor=white" alt="Download Laya from GitHub Releases">
    </a>
    <a href="https://github.com/spidertox/Laya-/actions">
      <img src="https://img.shields.io/badge/CI-Nightly%20Builds-FF9829?style=for-the-badge&logo=githubactions&logoColor=white" alt="Laya CI builds">
    </a>
  </p>
  <p>
    <a href=".github/CONTRIBUTING.md">Contributing</a> ·
    <a href="https://github.com/spidertox/Laya-/issues">Issues</a> ·
    <a href="https://github.com/spidertox/Laya-/discussions">Discussions</a>
  </p>
  <p>
    <img src="https://img.shields.io/github/license/spidertox/Laya-?style=flat" alt="GPL-3.0 license">
    <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat&logo=android&logoColor=white" alt="Android 8.0 and later">
  </p>
</div>

Laya brings music discovery, playback, synchronized lyrics, and your personal library together in one Android app. Built with Kotlin, Jetpack Compose, and Media3, Laya combines custom Cupertino-style controls, adaptive color palettes, and refractive Liquid Glass surfaces.

## Features

### Playback

- Browse and stream music through Laya's InnerTube client.
- Keep listening in the background with notification, lock-screen, and Android Auto controls.
- Save music for offline listening and manage your local library.
- Build queues and playlists, set a sleep timer, adjust playback speed, and tune sound with the built-in equalizer.
- Enjoy crossfade, Automix, and beat-aligned DJ transitions.

### Lyrics and artwork

- Follow synchronized lyrics with word-level highlighting and translation support.
- Explore animated canvas artwork and album-inspired adaptive colors.
- Fetch lyrics across multiple providers.

### Library and integrations

- Browse local audio and network shares over SMB and WebDAV.
- Import playlists from Spotify.
- Connect Discord Rich Presence, Last.fm, ListenBrainz, music recognition, and Listen Together parties.

### Laya interface

- Frosted, refractive Liquid Glass surfaces for menus, sheets, and floating navigation controls.
- Cupertino-style controls and motion patterns designed for smooth 120 Hz playback.
- Adaptive themes, customizable player layouts, and selectable launcher icon variants.

## Download

Download builds from [GitHub Releases](https://github.com/spidertox/Laya-/releases) or CI artifacts in [GitHub Actions](https://github.com/spidertox/Laya-/actions). On a 32-bit-only ARM device, use the `arm32` APK.

Laya supports Android 8.0 (API 26) and later (`minSdk 26`).

## Project structure

Laya is a Gradle multi-module Android project. Keep code in the module that owns the capability, and use its existing public APIs when another module needs it.

| Path | Responsibility |
| --- | --- |
| `app/` | Android application, screens, ViewModels, navigation, playback service, persistence, and app wiring. |
| `hig/` | Shared Cupertino-style controls, theme primitives, accessibility helpers, and glass utilities. |
| `innertube/` | InnerTube client and related models. |
| `lyrics/` | Lyrics providers, parsing, and lyrics support. |
| `canvas/` | Animated canvas and catalog features. |
| `artwork/` | Artwork loading, caching, and transitions. |
| `spotify/` | Spotify authentication and playlist import. |
| `integrations/` | Discord, Last.fm, music recognition, and related integrations. |
| `network-storage/` | SMB and WebDAV music sources. |
| `spine/` | Add-on module hosting and lifecycle. |
| `listen-together-server/` | Server component for Listen Together. |

The Android app uses Jetpack Compose for UI, Media3 for playback, Room for the local library, and DataStore/MMKV for preferences, wired with Hilt.

## Build locally

### Requirements

- JDK 21
- Android Studio with Android SDK 37 installed
- Android NDK (`27.0.12077973`) for native analyzer components

Clone the repository, open it in Android Studio, and let Gradle sync. To build a debug APK or run unit tests from a terminal:

```bash
./gradlew :app:assembleUniversalFossDebug
./gradlew :app:testUniversalFossDebugUnitTest
```

On Windows, use `gradlew.bat` with the same task names. The `Foss` build omits Google Play services; the `Gms` build includes Google Cast support.

## Contributing

Bug reports, fixes, and feature contributions are welcome. Start with the [Contributing Guide](.github/CONTRIBUTING.md), follow the [Code of Conduct](CODE_OF_CONDUCT.md), and read the [Security Policy](SECURITY.md) before reporting a vulnerability.

AI agents should also follow the [Agent Contribution Guide](AGENT_CONTRIBUTION_GUIDE.md) and the skills under [`contributor/skills/`](contributor/skills/).

## Legal & Attribution

Laya is an independent open-source project and is not affiliated with, endorsed by, or connected to YouTube, Google, Spotify, or their affiliates. Some features use unofficial third-party interfaces that may change or stop working. Users are responsible for following applicable laws and service terms.

Laya is licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE) for license and upstream attribution details (including [Convx](https://github.com/cosmictaserdev-creator/Convx)).

---

Maintained by [spidertox](https://github.com/spidertox).
