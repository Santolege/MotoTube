<p align="center">
  <img src="assets/icon.png" alt="MotoTube Icon" width="144" height="144" />
</p>

<h1 align="center">MotoTube</h1>

<p align="center">
  <b>Fast Native YouTube Client &amp; Pro Live Streaming Studio for Motorola &amp; Budget Android Go Smartphones (Android 6.0–15+)</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-6.0%2B%20%7C%20Android%2011%20Go-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 6.0+ / Android 11 Go" />
  <img src="https://img.shields.io/badge/Release-v1.5.0-FF0033?style=for-the-badge" alt="Release v1.5.0" />
  <img src="https://img.shields.io/badge/License-MIT-00B0FF?style=for-the-badge" alt="MIT License" />
  <img src="https://img.shields.io/badge/Languages-EN%20%7C%20RU%20%7C%20UK-orange?style=for-the-badge" alt="EN RU UK" />
</p>

---

**MotoTube** is an ultra-lightweight, native Android YouTube client and full-featured **online live streaming studio** engineered and tuned for **Motorola smartphones and budget Android Go devices** with 2 GB RAM (tested and verified on **Motorola moto e20 / `aruba`, Android 11 Go Edition, Unisoc T606, 2 GB RAM, 720×1600 HD+**).

While official YouTube and streaming apps often struggle on 2 GB RAM Android Go phones with stuttering, high memory usage, and aggressive background kills, **MotoTube** delivers smooth 60 FPS browsing, hardware-accelerated video playback, screen-off background audio, and pro-grade **Camera2 RTMP/RTMPS** live broadcasting in a **~12 MB APK** (~85 MB RAM PSS).

---

## Why MotoTube for Motorola & Android Go?

- **Pure Native Android Views + RecyclerView** — zero bloated web wrappers or heavy UI frameworks.
- **Native `Camera2` Streaming Engine (`RtmpCamera2`)** — instant camera preview, front/back switch, flashlight, pinch-to-zoom, and tap-to-focus on Android 11 Go (`OMX.sprd.h264.encoder`).
- **Low-Memory Tuned (2 GB RAM Friendly)** — RGB_565 thumbnail caching, compact OpenGL overlay textures, and clean resource lifecycle.
- **Crystal-Clear YouTube Live Audio** — `TimestampMode.BUFFER`, native `44.1 kHz Stereo AAC-LC`, `VOICE_RECOGNITION` source (zero crackling/desync on YouTube ingest).
- **3 Languages Built-In** — **English**, **Russian (Русский)**, and **Ukrainian (Українська)** with an in-app language switcher (`ⓘ` → Language).

---

## Full Feature List

### 1. Fast Native YouTube Client
- **Home Feed & Categories**: Trending, Subscriptions, Live Streams, Music, Gaming, Tech, News, Sports with pull-to-refresh.
- **Search & System Deep Links**: Instant YouTube search with **All / Live Only** filter, direct URL paste, and automatic handling of `youtube.com` / `youtu.be` links.
- **Built-in Ad-Free Experience (AdBlock)**: Native ExoPlayer streams play with zero video ads; sponsored/ad cards are filtered out of Home, Search, and Related feeds; and the WebView fallback includes network-level ad-domain blocking + automatic ad-skipper.
- **Hardware-Accelerated Video Player (Media3 ExoPlayer)**:
  - Quality picker (up to 1080p) & playback speed (`0.5x` – `2.0x`).
  - Fullscreen landscape toggle & live HLS support.
  - Automatic InnerTube client rotation (`ANDROID_VR` / `IOS` / `ANDROID`) with matching User-Agent + clean `m.youtube.com` fallback so protected videos always play smoothly.
  - Real-time Live Chat viewer & Related Videos list.
- **Background Playback (Screen-Off Audio)**:
  - Dedicated `BackgroundPlaybackService` Foreground Service with notification media controls (`-10s`, `Play/Pause`, `+10s`, `Stop`) and `WakeLock`.
  - One-tap **BG ✓** toggle right inside the player.
- **Google / YouTube Account Sign-In**:
  - Built-in `GoogleLoginActivity` (`Cookie` + `SAPISIDHASH`) unlocking your personal Home feed, **Subscriptions**, and authenticated **YouTube Studio Live**.
- **Local Library**: Watch History, Saved videos, and Channel Subscriptions (works even without signing in).

### 2. Pro Online Live Streaming Studio (`RtmpCamera2`)
- **YouTube Live RTMP / RTMPS Broadcasting**:
  - Built-in presets for **YouTube Primary** (`rtmps://a.rtmps.youtube.com/live2`), **YouTube Backup**, and **Custom RTMP/RTMPS** servers.
  - Built-in **YouTube Studio ↗** button to copy your Stream Key directly inside the app.
- **Offline Test Stream Mode (`TEST`)**:
  - Test camera, microphone, filters, themes, and encoding through the exact same **H.264 + AAC** pipeline without going live, then immediately watch & listen to the recording inside the built-in player.
- **Camera & Screen Broadcast**:
  - **Camera Stream**: `RtmpCamera2` with front/back switch, torch, pinch-to-zoom, tap-to-focus.
  - **Screen Stream (`MediaProjection`)**: Broadcast mobile games and apps with mic audio via foreground `ScreenStreamService`.
- **Pro Broadcast Tools**:
  - Real-time **OpenGL Video Filters** (Beauty, Sharpen, B&W, Sepia, Contrast, Warm).
  - **Text Watermark / Ticker** burned directly into the RTMP video stream.
  - **BRB / Privacy Pause** mode — hides camera & mutes mic without dropping the stream.
  - **Local MP4 Recording (DVR)** while streaming or offline (`Movies/MotoTube`).
  - **Adaptive Bitrate (ABR)** + **Auto-Reconnect** (up to 5 retries) + **Live Telemetry HUD** (timer, resolution/FPS, bitrate, mic status, battery %).

### 3. Smart Multilingual Live Chat TTS & Donation Alerts
- **Smart Speech-Aware Live Chat Voice Readout (TTS)**:
  - Automatically reads incoming YouTube Live chat messages aloud while detecting when you speak on the microphone (zero-allocation read-only VAD).
  - Waits for **1.5 seconds of silence** or a **5-second max timeout** so it never interrupts you.
  - **Independent Nickname & Message Language Detection (RU / UK / EN)**: strips leading `@`, speaks the nickname in its own language, adds `пишет` / `пише` / `writes` in the comment's language, pauses **1 second**, reads the comment text in the right voice, and waits **4.5 seconds** before the next comment!
  - One-tap toggle on the chat header (`🔊 TTS`) + built-in 3-language test button in settings.
- **Super Chat & Donation Alerts**:
  - Animated gold alert banner, chime sound, TTS readout, OpenGL burn-in onto the stream, plus transparent **DonationAlerts / DonatePay** widget URL overlay and a **Test Alert** button.

### 4. HD Animated Decorative Stream Themes (On-the-Fly)
Switch or disable anytime during a live broadcast via the **❄️** button — rendered in **crisp HD (`480×854` / `854×480`)** with pre-rendered static layers and zero-copy double buffering directly into the RTMP video stream:
1. **🎄 Spruce Branches, 3D Glass Ornaments & Bokeh Snow** *(animated)*
2. **❄️ Snowflakes Blizzard & Frosted Icicles** *(animated)*
3. **✨ Festive Draped Pine Garland & Gold Star Sparkles** *(animated)*
4. **⛄ Interactive 3-Layer Snow Drift** *(animated & interactive)* — sculpted 3-layer snow slowly piles up to 50% of the screen (~45s); **wave your hand in front of the camera** (or swipe) to gradually sweep it away in swirling snowflakes, followed by a **10-second clear cycle** before it builds up again!
5. **🎮 Neon Cyberpunk** *(animated dual-glow pulsing frame)*
6. **🔥 Fire Live Sparks** *(animated rising luminous embers)*
7. **🎬 Cinema Viewfinder Frame**

### 5. Interactive Viewer Games & Winter Snowball Button Badge
When any **winter theme** is active, interactive snowball mode turns on automatically and a **frosted-glass on-stream button widget (`❄️ КИНЬ СНЕЖОК! • Жми ❤️ или пиши ❄️ / снег`)** with a live hit counter appears on the broadcast:
- **❤️ Live Likes & Hearts**: Detects new stream likes (`YouTubeApi.fetchLikeCount`) and heart keywords in chat (`лайк`, `сердце`, `like`, `love`, `❤️`, `💖`) → launches a **3D heart-snowball** at the camera with a burst of hearts & snowflakes!
- **❄️ Chat Snowball Fight**: Typing `снежок`, `снег`, `сніжок`, `сніг`, `snow`, `snowball`, `❄️`, `⛄` throws a **3D flying snowball** that splats on the lens with the viewer's nickname pill and melts away.
- **🍅 Tomato & 🔥 Fire Reactions**: `помидор / tomato / 🍅` throws a splattering tomato; `огонь / вогонь / fire / 🔥` triggers a burst of sparks; **Super Chats** fire a 3× heart-snowball salvo!
- **⛄ 50-Likes Milestone Twerking Snowman**: When your stream reaches **50 likes**, a big festive snowman on shiny ice skates waddles to the center of the screen under a `🎉 50 ЛАЙКОВ! ❤️` banner, **twerks vigorously for 7 seconds** with flying hearts, and then **speed-skates away off-screen** leaving a trail of ice spray! Includes a **⛄ Тест 50 ❤️** preview button in the studio.
- Includes a **❄️ Тест снежка** button right in the studio.

---

## Installation

1. Download **`MotoTube-v1.5.0.apk`** from the [Releases](https://github.com/Santolege/MotoTube/releases) page.
2. On your Motorola / Android device, allow **Install unknown apps** for your browser or file manager.
3. Tap the downloaded APK and select **Install**.
4. Grant **Camera** and **Microphone** permissions when opening the Live Streaming Studio.

---

## Recommended Stream Settings (Motorola moto e20 / 2 GB RAM)

- **Server**: `rtmps://a.rtmps.youtube.com/live2` (pre-filled)
- **Resolution**: `720p HD (1280×720)`
- **FPS**: `30 FPS`
- **Video Bitrate**: `2000 kbps` with **Adaptive Bitrate (ABR)** enabled
- **Audio**: `128 kbps AAC` (44.1 kHz Stereo, `TimestampMode.BUFFER`)

---

## Building from Source

```bash
git clone https://github.com/Santolege/MotoTube.git
cd MotoTube
gradle assembleDebug
```
The compiled APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Author & License

- **Author**: [Santolege](https://github.com/Santolege)
- **Version**: 1.5.0
- **Year**: 2026
- **License**: [MIT License](LICENSE)
