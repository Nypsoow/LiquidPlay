<div align="center">
  <img src="docs/assets/liquidplay-banner.png" alt="LiquidPlay — AirPlay receiver" width="720">
  <h1>LiquidPlay</h1>
  <p><strong>Your music. Your TV. A new listening experience.</strong></p>
  <p>A free, open-source AirPlay receiver for Fire TV, based on CastBay.</p>
  <a href="README.md">English</a> · <a href="README.fr.md">Français</a>
  <br><br>
  <a href="https://github.com/Nypsoow/LiquidPlay/tree/v1.0.0-liquidplay"><img alt="LiquidPlay V1" src="https://img.shields.io/badge/LiquidPlay-v1.0.0-176BD1"></a>
  <a href="LICENSE"><img alt="GPL-3.0 license" src="https://img.shields.io/badge/license-GPL--3.0-orange"></a>
  <img alt="Fire TV" src="https://img.shields.io/badge/Fire%20TV-Fire%20TV-152A48">
  <br><br>
  <a href="https://github.com/Nypsoow/LiquidPlay/releases"><strong>Download / Releases</strong></a> · <a href="docs/INSTALL.md">Installation</a> · <a href="https://github.com/Nypsoow/LiquidPlay/issues">Feedback</a>
</div>

## LiquidPlay V1 · v1.0.0

[View V1 source](https://github.com/Nypsoow/LiquidPlay/tree/v1.0.0-liquidplay) · [Installation guide](docs/INSTALL.md) · [Releases](https://github.com/Nypsoow/LiquidPlay/releases)

The default branch hosts the project documentation. The LiquidPlay V1 application source is available at the linked tag. Check Releases for any published APK and its verification details.

## About

LiquidPlay brings a music-first experience to the big screen. Play music on your iPhone, select LiquidPlay as your AirPlay destination, and enjoy album artwork, track information and synchronized lyrics on your TV.

LiquidPlay is an independent fork of [CastBay](https://github.com/weenas/castbay), based on version [1.16.2](https://github.com/weenas/castbay/releases/tag/v1.16.2). Its focus is a clean, original Crystal Glass interface designed for living-room use, while retaining the receiver functionality and settings inherited from CastBay.

It is **not** a standalone Apple Music client. Your phone remains the music source; a subscription may still be required by your music service.

## Features

| | |
| --- | --- |
| **AirPlay reception** | Stream music from a compatible sender over your home network. |
| **Now Playing** | Album artwork and track information when supplied by the sender. |
| **Synchronized lyrics** | Follow available time-coded lyrics; availability and timing vary by song. |
| **Karaoke view** | A lyric-focused full-screen listening mode, without vocal removal. |
| **Crystal Glass** | A refined, TV-friendly visual identity. |
| **TV navigation** | Designed for remote-control use, on Fire TV. |

Word-by-word lyrics are not promised. The project is free to download; it does not provide free access to paid music catalogues.

## Compatibility

| Device / environment | Status |
| --- | --- |
| Fire TV Stick 4K Max, Fire OS 8, armeabi-v7a | Development build tested on physical hardware |
| iPhone with Apple Music via AirPlay | Tested in the development setup |
| Other Fire TV models, Android TV and Google TV | Not yet certified or verified by LiquidPlay |

The public release must pass separate installation and playback checks. Check the release notes for the exact APK architecture and supported configurations.

## Getting started

1. Visit [GitHub Releases](https://github.com/Nypsoow/LiquidPlay/releases).
2. Once a public release is available, download the APK matching your device architecture.
3. Install it on your Fire TV using the [installation guide](docs/INSTALL.md).
4. Open LiquidPlay. Connect your iPhone and TV to the same local network.
5. In your iPhone's audio output picker, select the receiver name shown by LiquidPlay.
6. Start playback and choose the lyrics view when available.

If Releases does not contain a published APK yet, the public build is not ready.

## Development

The application is based on CastBay's Android project (Kotlin / Jetpack Compose and native receiver libraries). The release tag and build workflow are the reference for the precise toolchain and pinned dependencies.

See [building from source](docs/BUILD.md), [upstream technical credits](docs/UPSTREAM-CREDITS.md) and [the upstream repository](https://github.com/weenas/castbay).

## Feedback and contributions

Report bugs or suggest improvements through [GitHub Issues](https://github.com/Nypsoow/LiquidPlay/issues). Please include your TV model, Fire OS version, LiquidPlay version and reproduction steps. Remove personal data from logs and screenshots.

## Credits and license

LiquidPlay builds upon **CastBay**, created by [weenas](https://github.com/weenas) and its contributors. Its receiver architecture and much of its code originate from that project. LiquidPlay contributes a revised TV-oriented music interface and related improvements.

Thanks also to [UxPlay](https://github.com/FDH2/UxPlay), [RPiPlay](https://github.com/FD-/RPiPlay), [LRCLIB](https://lrclib.net/) and the other upstream dependencies and contributors. See the retained [third-party notices](THIRD_PARTY_NOTICES.md) for the applicable attributions and terms.

LiquidPlay is distributed under the **GNU General Public License version 3**, in continuity with CastBay. See [LICENSE](LICENSE), [modification notices](docs/LIQUIDPLAY-CHANGES.md) and the [license review](docs/LICENSE-REVIEW.md). The corresponding source for each distributed APK must be available alongside its release, including the applicable dependencies and build scripts.

LiquidPlay is independent and is not affiliated with or endorsed by Apple, Amazon or Google. Product names are used only to describe compatibility. Music, lyrics and album artwork remain subject to their own rights and service terms; they are not licensed by the software's GPL.
