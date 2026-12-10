# VANI — Pretrained Audio Model Attribution & Licence

## Models Used in Phase 3 (System A)

1. **Discogs-EffNet (`discogs-effnet-bsdynamic-1.onnx`)**
   - **Author / Source:** Pablo Alonso, Music Technology Group (MTG), Universitat Pompeu Fabra (UPF) — `https://essentia.upf.edu/models/feature-extractors/discogs-effnet/`
   - **Purpose:** Extracts 1280-dimensional audio embeddings and 400 Discogs music style probabilities from 16 kHz mono Mel-spectrogram patches (`[n, 128, 96]`).

2. **MTG-Jamendo Mood/Theme Head (`mtg_jamendo_moodtheme-discogs-effnet-1.onnx`)**
   - **Author / Source:** Pablo Alonso, Music Technology Group (MTG), Universitat Pompeu Fabra (UPF) — `https://essentia.upf.edu/models/classification-heads/mtg_jamendo_moodtheme/`
   - **Purpose:** Multi-label classification of 56 mood/theme tags from 1280-D Discogs-EffNet embeddings.

## Licence Notice

These pretrained weights are provided by MTG-UPF under **Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International (CC BY-NC-SA 4.0)** for non-commercial and research use.

- **Commercial Use Restriction:** Commercial distribution or monetization using these model weights requires a separate proprietary commercial license from Music Technology Group (MTG), Universitat Pompeu Fabra.
- **Inference Runtime:** Executed via **ONNX Runtime Mobile (`com.microsoft.onnxruntime:onnxruntime-android`)** (MIT License) without bundling Essentia's AGPL-3.0 C++ library.
