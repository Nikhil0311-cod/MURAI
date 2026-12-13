# Murai — Central Asset Replacement Guide

This guide explains how to replace placeholder images, backgrounds, logos, and video files in the Murai Physics Lab Assistant application without modifying Kotlin UI logic.

---

## 1. Overview of Asset Mapping Architecture

Murai uses a **dynamic, key-based asset system**:
- Every experiment and reference resource points to an `imagePlaceholderKey` (e.g. `voltmeter_calibration_hero`, `dielectric_constant_hero`).
- `AssetRepository` resolves logical asset keys to drawable resources located in `app/src/main/res/drawable/`.
- If a custom image file (e.g. `voltmeter_calibration_hero.png` or `.jpg`) is placed in `res/drawable/`, Murai automatically renders the photo.
- `PaletteExtractor` automatically downsamples the image bitmap and derives a dynamic accent color palette for the entire UI!
- If no image file is found, Murai falls back to its built-in procedural scientific canvas graphics and gradient palette.

---

## 2. Directory Structure for Assets

Place all image and media assets in the following locations within the Android Studio project:

- **Image Drawables:** `app/src/main/res/drawable/`
- **Offline MP4 Videos:** `app/src/main/res/raw/` or `app/src/main/assets/`
- **Experiment Data JSON:** `app/src/main/assets/experiments.json`
- **Resource Reference JSON:** `app/src/main/assets/resources.json`

---

## 3. Image Asset Mapping Table

To replace placeholder artwork with real photographs, place PNG or JPG files in `app/src/main/res/drawable/` using the exact resource identifiers below:

| Logical Asset Key | File Name in `res/drawable/` | Recommended Dimensions | Recommended Aspect Ratio | Description |
|---|---|---|---|---|
| `home_hero` | `home_hero.jpg` | 1920 × 1080 px | 16:9 | Home / Default Hero background |
| `voltmeter_calibration_hero` | `voltmeter_calibration_hero.jpg` | 1920 × 1080 px | 16:9 | Voltmeter Calibration experiment hero |
| `dielectric_constant_hero` | `dielectric_constant_hero.jpg` | 1920 × 1080 px | 16:9 | Dielectric Constant experiment hero |
| `magnetic_susceptibility_hero` | `magnetic_susceptibility_hero.jpg` | 1920 × 1080 px | 16:9 | Magnetic Susceptibility experiment hero |
| `particle_size_hero` | `particle_size_hero.jpg` | 1920 × 1080 px | 16:9 | Particle Size (Lycopodium) experiment hero |
| `distance_plot_ldr_hero` | `distance_plot_ldr_hero.jpg` | 1920 × 1080 px | 16:9 | Distance Plot of LDR experiment hero |
| `plancks_constant_hero` | `plancks_constant_hero.jpg` | 1920 × 1080 px | 16:9 | Planck's Constant experiment hero |
| `formulas_card` | `formulas_card.jpg` | 1280 × 720 px | 16:9 | Formula Library reference thumbnail |
| `constants_card` | `constants_card.jpg` | 1280 × 720 px | 16:9 | Physical Constants thumbnail |
| `units_card` | `units_card.jpg` | 1280 × 720 px | 16:9 | Units & Dimensions thumbnail |
| `error_analysis_card` | `error_analysis_card.jpg` | 1280 × 720 px | 16:9 | Error Analysis thumbnail |
| `graphs_card` | `graphs_card.jpg` | 1280 × 720 px | 16:9 | Graphs & Calculations thumbnail |
| `concepts_card` | `concepts_card.jpg` | 1280 × 720 px | 16:9 | Scientific Concepts thumbnail |

*Note: Resource identifiers in Android must use lower-case letters, numbers, and underscores only.*

---

## 4. How to Add a New Experiment or Change Images

1. **To update an existing experiment's background:**
   - Copy your photo to `app/src/main/res/drawable/voltmeter_calibration_hero.jpg` (or `.png`).
   - Clean & Rebuild the app in Android Studio.
   - When selected, Murai will display your new photograph as the background and automatically extract matching dynamic accent colors!

2. **To add a brand new experiment:**
   - Open `app/src/main/assets/experiments.json`.
   - Add a new JSON object entry with a unique `"id"`, `"title"`, `"shortTitle"`, and `"imagePlaceholderKey"`.
   - Save your image file in `app/src/main/res/drawable/`.

---

## 5. Offline Video File Mapping

Murai includes a custom offline video player built with Media3 ExoPlayer.

- **File Location:** Place offline MP4 files in `app/src/main/res/raw/` or `app/src/main/assets/`.
- **Naming Rule:** The `"videoResourceKey"` field in `experiments.json` dictates the expected file name (e.g., `voltmeter_calibration_video.mp4`).
- **File Name in `res/raw/`:** Omit the extension and use lowercase letters (e.g., `res/raw/voltmeter_calibration_video.mp4`).
- **Placeholder State:** If a video file is absent, Murai displays an informative "Video Stream Placeholder" screen describing where to place the file without crashing.

---

## 6. Verification and Testing

After replacing assets:
1. Run `./gradlew app:assembleDebug` or click **Build > Make Project** in Android Studio.
2. Deploy the APK to your Android 7 / 1080p kiosk device.
3. Select an experiment to observe the background crossfade and palette color adaptation.
