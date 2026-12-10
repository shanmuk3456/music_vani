# Vani — Technical Architecture & Engineering Overview

**Vani** (`com.vani.music`) is an offline-first local Android music player engineered with Kotlin, Jetpack Compose, AndroidX Media3, Room, WorkManager, and ONNX Runtime Mobile. Every audio-intelligence feature—from Mel-spectrogram extraction and mood classification to personalized adaptive queuing and real-time audio visualization—executes locally on the device without network permissions, external servers, or telemetry.

---

## 1. Architectural Principles

1. **Strict Offline Isolation:** `AndroidManifest.xml` declares no `INTERNET` permission. All scanning, decoding, inference, recommendation scoring, and persistence occur strictly on-device.
2. **Separation of Classification (System A) and Personalization (System B):**
   - **System A** (`AudioAnalysisWorker`, `OnnxAudioClassifier`, `MoodMapper`) computes fixed, reproducible mood classifications from audio alone. Listening behaviour (plays, skips, favourites) never mutates System A's stored `primaryMood`.
   - **System B** (`SystemBRecommendationEngine`, `RecommendationScorer`) reads cached System A embeddings/features alongside `TrackPreferenceEntity` signals to generate adaptive 5-track queues.
   - **User Mood Overrides** (`TrackEntity.manualMood`) sit in a separate persistence layer so users can reassign or reset a track's visible mood without destroying the original AI analysis.
3. **Budget-Device Resource Discipline:** Targeted for devices such as the Xiaomi Redmi 13C (`720 × 1600`, `minSdk 26`, `targetSdk 35`), using bounded 30-second audio windows, primitive PCM buffers, sparse Mel filterbanks, sequential ONNX inference with session release, and hardware-accelerated Compose rendering.

---

## 2. On-Device Audio Intelligence Pipeline

### System A — Acoustic Feature Extraction & Mood Classification

```text
MediaStore Audio URI
  └─► AudioDecoder (MediaExtractor + MediaCodec, 30s window @ 16 kHz mono, primitive FloatArray)
        └─► MelSpectrogramExtractor (Essentia TensorflowInputMusiCNN parity)
              │  • 512-sample unnormalized Hann window, 256-sample hop
              │  • Unnormalized |X[k]|² power spectrum
              │  • 96-band Slaney Mel filterbank (unit_tri, sparse bin bounds)
              │  • log10(1 + 10000 * mel) → [n, 128, 96] patches
              └─► Discogs-EffNet (discogs-effnet-bsdynamic-1.onnx)
                    ├──► 400 Discogs style activations (mean-pooled)
                    └──► 1280-D audio embeddings (mean-pooled)
                          └─► MTG-Jamendo MoodTheme (mtg_jamendo_moodtheme-discogs-effnet-1.onnx)
                                └─► 56 mood/theme probabilities
                                      └─► MoodMapper (v1.5-calibrated)
                                            └──► Happy | Melancholic | Intense | Calm | Romantic | Energetic
```

- **Preprocessing Parity:** `MelSpectrogramExtractor` matches Essentia's `TensorflowInputMusiCNN` within `1e-4` (`EssentiaParityTest`).
- **Calibrated Mapping (`MoodMapper`):** Uses per-track baseline-centered positive evidence, negative inhibitory weights, high-prior tag damping (`love`, `ballad`, `energetic`), gentle acoustic energy support, and optional `secondaryMood` retention when runner-up scores are close.
- **Incremental Cache Invalidation:** `TrackAnalysisDao.getTracksPendingAnalysis` only schedules tracks that are unanalysed, `PENDING`, stamped with an older `modelVersion`, or modified on disk (`dateModifiedSec * 1000 > analysedAtMs`), skipping unchanged files.

### System B — Adaptive Recommendation Engine

`RecommendationScorer` ranks eligible non-excluded library tracks against the currently playing seed track using configurable engineering weights:

| Signal | Weight | Source |
|---|---:|---|
| Audio Embedding Similarity | `35%` | Cosine similarity over cached 1280-D Discogs-EffNet embeddings |
| Personal Preferences | `25%` | Play/completion/skip/favourite signals (`TrackPreferenceEntity`) + session skip suppression |
| Mood & Energy Compatibility | `20%` | Effective mood cluster compatibility + RMS energy proximity |
| Tempo & Rhythm Compatibility | `10%` | BPM proximity including half-time / double-time octave matching |
| Diversity & Exploration | `10%` | Artist repetition penalty across the 5-track selection |

- **Adaptive Media3 Playback Sync:** When playing from Home, Library, Search, or Recommended Next, `Media3PlaybackController` enables adaptive queue mode and replaces upcoming `MediaItem`s after `currentMediaItemIndex` whenever System B recomputes—so **Next** controls in notifications, lock screen, and Live Notch play recommended tracks seamlessly.

---

## 3. Data Persistence & Room Schema (`VaniDatabase` v5)

| Table | Entity | Purpose |
|---|---|---|
| `tracks` | `TrackEntity` | Local `MediaStore` metadata, `isFavourite`, `lastPlayedAtMs`, `isExcluded`, `manualMood` |
| `track_analysis` | `TrackAnalysisEntity` | System A status (`PENDING`/`ANALYSED`/`FAILED`), `primaryMood`, `confidence`, DSP features, 1280-D `embeddingBytes`, `modelVersion` |
| `track_preferences` | `TrackPreferenceEntity` | System B play/completion/skip/selection counts and `preferenceScore` |
| `user_collections` | `UserCollectionEntity` | User-created editable playlists |
| `collection_tracks` | `CollectionTrackCrossRef` | Ordered playlist-to-track join table |
| `recent_searches` | `RecentSearchEntity` | Persisted local search history |

Schema evolution is preserved across `MIGRATION_1_2` → `MIGRATION_4_5` without destructive fallbacks.

---

## 4. Playback, DSP & Live Notch Architecture

- **Media3 Foreground Service (`VaniPlaybackService`):** Manages `ExoPlayer`, `MediaSession`, audio focus, and noisy-disconnect pausing (`setHandleAudioBecomingNoisy(true)`).
- **Audio Effects (`AndroidEqualizerController`):** Attaches `DynamicsProcessing` (10-band EQ + limiter) or fallback `Equalizer` + `BassBoost` to the active Media3 `audioSessionId`.
- **Edge Visualizer (`AudioVisualizerEngine`):** Captures FFT & waveform data from the active audio session only when enabled, playing, and permitted (`RECORD_AUDIO`), releasing resources on pause or teardown.
- **Global Live Notch (`LiveNotchOverlayController`):** Hosted inside `VaniPlaybackService` via `WindowManager` (`TYPE_APPLICATION_OVERLAY`, `FLAG_LAYOUT_IN_SCREEN`, `DisplayCutout` safe positioning) to provide compact and expanded **Previous / Play-Pause / Next** controls outside the app without launching `MainActivity`. Includes dedicated settings shortcuts for Android overlay permission and Xiaomi/HyperOS background pop-up/autostart configuration.

---

## 5. Song Exclusion & MediaStore Deletion Safety

Vani separates three track-removal actions across all song lists (`Library`, `Mood Collections`, `My Collections`, `Search`, `Now Playing`, `Up Next`, `Home`):

1. **Remove from playlist:** Deletes only the `CollectionTrackCrossRef` entry for that playlist.
2. **Remove from Vani library:** Marks `isExcluded = true`, strips playlist/queue entries, and hides the track from rescans, System A, and System B while keeping the physical file intact (restorable in **Settings**).
3. **Delete from device:** Displays an explicit confirmation dialog and invokes Android's `MediaStore.createDeleteRequest` (API 30+) or `RecoverableSecurityException` / `ContentResolver.delete` (API 29-). Database and queue cleanup execute only after Android confirms deletion.

---

## 6. Verification & Build Commands

```powershell
# Run JVM unit tests, Android Lint, and build Debug + R8-minified Release APKs
./gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleRelease --no-daemon
```

- **Outputs:**
  - `app/build/outputs/apk/debug/app-debug.apk`
  - `app/build/outputs/apk/release/app-release-unsigned.apk`
- **Model Licensing:** See [MODEL_LICENSES.md](MODEL_LICENSES.md) for MTG-UPF `CC BY-NC-SA 4.0` non-commercial attribution and runtime license details.
