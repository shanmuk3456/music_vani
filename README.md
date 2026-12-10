# Vani

**Vani** is an offline-first, privacy-focused Android local music player built with Kotlin, Jetpack Compose, Android Media3, Room, and on-device ONNX Runtime inference.

It analyses your local audio library entirely on-device—without internet access, cloud APIs, ads, or telemetry—to organize songs into six mood collections, generate adaptive 5-track recommendations, and power an audio-reactive playback experience.

---

## Key Features

### Playback & Library
- **100% Offline Local Audio:** Scans and plays local MP3, FLAC, M4A, OGG, and WAV files via `MediaStore` and `Media3` (`ExoPlayer` + `MediaSessionService`).
- **Library & Playlists:** Browse `All Songs`, `Artists`, `Albums`, `Favourites`, `Recently Added`, `Recently Played`, `Search`, and custom editable playlists (`My Collections`).
- **Safe Song Removal & Device Deletion:**
  - **Remove from playlist** (removes only from the selected user playlist).
  - **Remove from Vani library** (hides via `isExcluded` across library, moods, playlists, and queue; audio file stays on disk and can be restored in **Settings**).
  - **Delete from device** (requires explicit confirmation and Android's `MediaStore.createDeleteRequest` / consent flow).

### Dual-System On-Device Audio Intelligence
- **System A — Mood Classification (`AudioAnalysisWorker` + `OnnxAudioClassifier`):**
  - Uses MTG-UPF **Discogs-EffNet** (`[n, 128, 96]` Mel-spectrograms → 1280-D embeddings + 400 styles) and **MTG-Jamendo MoodTheme** (56 mood/theme tags) with exact Essentia `TensorflowInputMusiCNN` preprocessing parity.
  - Maps model outputs via calibrated `MoodMapper` (`discogs-effnet-1+mtg-moodtheme-1.5-calibrated`) into six fixed mood collections: **Happy**, **Melancholic**, **Intense**, **Calm**, **Romantic**, and **Energetic**.
  - **Manual Mood Override:** Change any track's mood via **Change Mood** or **Reset to AI Mood** (`TrackEntity.manualMood`) without overwriting System A's original AI classification.
- **System B — Adaptive Recommendations (`SystemBRecommendationEngine` + `RecommendationScorer`):**
  - Scores tracks offline using cached 1280-D audio embeddings (`35%`), personal preferences (`25%`), mood/energy compatibility (`20%`), tempo/BPM compatibility (`10%`), and diversity (`10%`).
  - Adapts gradually to plays, completions, favourites, recommendation selections, and skips without ever modifying System A mood classifications.
  - Automatically syncs the next 5 adaptive recommendations into the Media3 queue when playing from Home, Library, Search, or Recommended Next.

### Advanced Playback Experience
- **Four-Sided Edge Visualizer:** Real-time audio-session FFT spectrum (left), waveform (right), beat-reactive top glow, and bass response (bottom); respects reduced-motion settings and pauses when inactive.
- **10-Band Equalizer & 24-Bit DSP:** Connects directly to the Media3 audio session (`DynamicsProcessing` / `Equalizer` + `BassBoost`) with **Custom**, **Balanced**, **Late Night**, and **Vocal Clarity** presets.
- **Vani Live Notch:** Top-positioned in-app pill and `WindowManager` global floating capsule (`SYSTEM_ALERT_WINDOW`) for quick **Previous / Play-Pause / Next** controls without opening the app, with cutout-safe positioning and Xiaomi/HyperOS permission guidance.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language & UI | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Playback & Media | AndroidX Media3 (`ExoPlayer`, `MediaSessionService`) |
| Persistence | Room (`VaniDatabase` v5 with `MIGRATION_1_2` … `MIGRATION_4_5`) |
| Background Work | WorkManager (`AudioAnalysisWorker`, `LocalAudioScanWorker`) |
| On-Device ML | ONNX Runtime Mobile (`com.microsoft.onnxruntime:onnxruntime-android`) |
| Image Loading | Coil |
| Target SDKs | `minSdk = 26` · `targetSdk = 35` · `compileSdk = 35` |

---

## Project Structure

```text
app/src/main/
├── assets/models/              # Discogs-EffNet & MTG-Jamendo ONNX models + tag JSONs
└── java/com/vani/music/
    ├── audio/                  # AndroidEqualizerController, AudioVisualizerEngine
    ├── data/
    │   ├── db/                 # Room entities, DAOs, database & migrations (v1 -> v5)
    │   ├── local/              # MediaStoreAudioSource
    │   ├── repository/         # RoomMusicLibraryRepository, SystemBRecommendationEngine
    │   └── worker/             # AudioAnalysisWorker (System A), LocalAudioScanWorker
    ├── domain/
    │   ├── model/              # Core domain models (Track, MoodCategory, TrackAnalysisSummary)
    │   ├── recommendation/     # RecommendationScorer (System B)
    │   └── repository/         # Repository & controller interfaces
    ├── ml/                     # AudioDecoder, MelSpectrogramExtractor, OnnxAudioClassifier, MoodMapper
    ├── playback/               # VaniPlaybackService, Media3PlaybackController, LiveNotchOverlayController
    └── ui/
        ├── components/         # Live Notch, Edge Visualizer, MiniPlayer, shared Mood/Delete dialogs
        ├── navigation/         # VaniNavGraph (10 screens + MediaStore delete launcher)
        ├── screens/            # Home, NowPlaying, Library, Mood/MyCollection details, AI Discover, Up Next, Search, Equalizer, Settings
        └── theme/              # Stitch V3 Obsidian Dark design tokens
```

---

## Build & Verification

### Prerequisites
- JDK 17
- Android SDK (API 35)

### Commands

Run JVM unit tests, Android Lint, and build both Debug and R8-minified Release APKs:

```powershell
./gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleRelease --no-daemon
```

Generated APK paths:
- **Debug APK:** `app/build/outputs/apk/debug/app-debug.apk`
- **Release APK (unsigned):** `app/build/outputs/apk/release/app-release-unsigned.apk`

### Optional Release Signing
Release signing is read from an untracked root `keystore.properties` file if present (never commit secrets to Git):

```properties
storeFile=path/to/your-release.jks
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

---

## Model Licensing & Attribution

Vani bundles pretrained ONNX weights by Pablo Alonso / Music Technology Group (MTG), Universitat Pompeu Fabra (UPF):
- `discogs-effnet-bsdynamic-1.onnx`
- `mtg_jamendo_moodtheme-discogs-effnet-1.onnx`

These weights are licensed under **Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International (CC BY-NC-SA 4.0)**. Commercial distribution requires a separate commercial license from MTG-UPF or replacement with commercially licensed weights. See [MODEL_LICENSES.md](MODEL_LICENSES.md) for full details.

---

## Documentation & Validation Status
## License & Documentation

- [VANI_PROGRESS.md](VANI_PROGRESS.md) — Verified build, test, and offline evaluation results.
- [VANI_DECISIONS.md](VANI_DECISIONS.md) — Architecture, DSP parity, System A/B boundary, and calibration decisions.
- [MODEL_LICENSES.md](MODEL_LICENSES.md) — Pretrained model attribution and license terms.
- [REDMI_13C_VALIDATION_CHECKLIST.md](REDMI_13C_VALIDATION_CHECKLIST.md) — Real-device hardware validation checklist for Xiaomi Redmi 13C / HyperOS 2 (pending physical-device verification).
- [MODEL_LICENSES.md](MODEL_LICENSES.md) — Pretrained model attribution and license terms (`CC BY-NC-SA 4.0`).
