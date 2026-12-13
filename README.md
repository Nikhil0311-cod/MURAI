# MURAI

> **Where Equations Come Alive.**

An offline-first interactive physics laboratory and simulation workbench for Android tablets, phones, and foldables—built with **Jetpack Compose**, **Media3 (ExoPlayer)**, and a hardware-accelerated **HTML5 Canvas/SVG physics engine**.

---

## Key Features

- **Six Interactive Physics Simulations** — Full two-pane landscape workbench on tablets (automatically reflowing into a vertical single-column layout on phones and portrait screens), featuring live circuit/optical schematics, precision meters, touch-draggable apparatus benches, observation tables, and real-time calibration plots.
- **Concentric Double-Capsule UI** — Crafted with dark (`#0B0C0E` / `#131418` / `#1B1D22`) and light (`#F3F4F6` / `#E5E7EB` / `#FFFFFF`) surfaces, `1 dp` hairline borders, spring-animated liquid sliding pill navigation, and high-contrast `#3B82F6` primary action pills.
- **Structured Lab Manuals** — Complete Aim, Apparatus flow pills, Theory & Principles, Key Formulae, Observation Tables, and Viva Notes for every experiment.
- **Offline Video Walkthroughs** — Built-in Media3 (ExoPlayer) fullscreen player with `FileDataSource` local asset caching, floating concentric overlay controls, speed selector (`1.0x–2.0x`), and instant seek.
- **Resources & Reference Library** — Six dedicated reference modules (*Formula Library*, *Physical Constants*, *Units and Dimensions*, *Error Analysis*, *Graphs and Calculations*, and *Scientific Concepts*) with custom studio cover artwork.

---

## Included Experiments & Physical Models

| # | Experiment Module | Governing Equation(s) | Interactive Apparatus |
| :--- | :--- | :--- | :--- |
| 1 | **Voltmeter Calibration** | $V' = E_s \cdot (l_2 / l_1)$, $\Delta V = V' - V$ | 10-wire potentiometer board, draggable jockey, Daniell cell ($l_0$), center-zero galvanometer |
| 2 | **Dielectric Constant** | $C_0 = \varepsilon_0 A / d$, $\varepsilon_r = C_d / C_0$ | AC LCR bridge schematic, draggable parallel-plate cell, Glass / Bakelite / Teflon / Mica slabs |
| 3 | **Magnetic Susceptibility** | $\chi = \dfrac{2 \mu_0 \rho g \Delta h}{B^2}$ | Quincke's U-tube, N–S electromagnet poles, Hall-probe Gaussmeter, microscope reticle |
| 4 | **Particle Size (Lycopodium)** | $d = \dfrac{1.22 \lambda D}{r_1}$ | Fraunhofer laser bench (`632.8 / 532 / 405 nm`), Airy rings, `2r₁` micrometer overlay |
| 5 | **Resistance–Distance of LDR** | $R = k \cdot d^\alpha$ | Inverse-square tungsten lamp optical rail (`15–100 cm`), CdS photoresistor carriage, Linear / Log-Log plots |
| 6 | **Planck's Constant** | $e V_0 = h \nu - \phi$ | Quartz vacuum photocell, 5 monochromatic LEDs (`405–650 nm`), animated photoelectrons, least-squares fit |

---

## Tech Stack & Architecture

- **UI Framework:** Kotlin + Jetpack Compose (Material 3, adaptive `BoxWithConstraints` master-detail & compact layouts)
- **Simulation Engine:** Self-contained HTML5 / CSS3 / Canvas 2D / SVG modules loaded in `WebView` with `?theme=dark|light` synchronization
- **Media Playback:** AndroidX Media3 (`ExoPlayer` + `PlayerView`) with `noCompress` `.mp4` packaging & `cacheDir` random-access staging
- **Documentation:** IEEE-style research paper included in [Murai_Physics_Lab_Research_Paper.pdf](Murai_Physics_Lab_Research_Paper.pdf)

---

## Build & Run

1. Open `MURAI2` in **Android Studio** (or build via Gradle with JDK 17+).
2. Build the debug APK and run unit tests:
   ```bash
   ./gradlew assembleDebug testDebugUnitTest
   ```
3. Install `app/build/outputs/apk/debug/app-debug.apk` on an Android 7.0+ (API 24+) tablet or phone.

---

## Research & Development Team

- **Nikhil Sharan**
- **Bavatharini**
- **Akshaya**
- **Danusri**
- **Prajan**
