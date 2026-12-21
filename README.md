# Murai

> **Where Equations Come Alive.**

[![Android CI](https://github.com/Nikhil0311-cod/MURAI/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Nikhil0311-cod/MURAI/actions/workflows/android-ci.yml)
[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-3B82F6.svg)](#requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF.svg)](#architecture)
[![License: MIT](https://img.shields.io/badge/License-MIT-10B981.svg)](LICENSE)

**Murai** is an offline-first interactive physics laboratory for Android tablets, phones, and foldables. Designed with a tactile concentric-capsule interface and a deterministic HTML5 Canvas/SVG simulation engine, Murai turns abstract electromagnetism, wave optics, and quantum experiments into responsive virtual instruments you can probe, drag, measure, and plot anywhere—with zero internet connection required.

---

## Why Murai?

- **100% Offline-First:** Every simulation, circuit schematic, reference sheet, and video walkthrough is bundled locally—built for classrooms, study sessions, and labs without reliable connectivity.
- **Tactile Instrument Bench:** Drag jockeys along a 10-meter potentiometer board, adjust parallel-plate capacitor spacing, vary electromagnet flux density, or sweep retarding voltages while watching live analog/digital meters and fitted curves respond in real time.
- **Adaptive Across Every Screen:** Automatically switches between a locked two-pane workbench on landscape tablets/foldables and a scrollable single-column layout on phones and portrait windows.
- **Dark & Light Themes:** Full dark (`#0B0C0E` / `#131418` / `#1B1D22`) and light (`#F3F4F6` / `#E5E7EB` / `#FFFFFF`) palettes synchronized seamlessly across native Compose UI and embedded HTML5 simulations.
- **Built-In Video & Reference Hub:** Fullscreen Media3 (ExoPlayer) walkthroughs with local `FileDataSource` caching alongside six curated reference guides (*Formula Library*, *Physical Constants*, *Units & Dimensions*, *Error Analysis*, *Graphs & Calculations*, and *Scientific Concepts*).

---

## Simulation Suite

| Module | Physical Model | Interactive Capabilities |
| :--- | :--- | :--- |
| **Voltmeter Calibration** | $V' = E_s \cdot (l_2 / l_1)$, $\Delta V = V' - V$ | 10-wire potentiometer board, draggable jockey, Daniell cell standardization ($l_0$), center-zero galvanometer, live calibration curve |
| **Dielectric Constant** | $C_0 = \varepsilon_0 A / d$, $\varepsilon_r = C_d / C_0$ | AC LCR bridge schematic, draggable parallel-plate cell (`1.0–5.0 mm`), Glass / Bakelite / Teflon / Mica dielectrics, $C$ vs $1/d$ plot |
| **Magnetic Susceptibility** | $\chi = \dfrac{2 \mu_0 \rho g \Delta h}{B^2}$ | Quincke's U-tube, N–S electromagnet poles, Hall-probe Gaussmeter (`0–1.5 T`), traveling microscope reticle, $\Delta h$ vs $B^2$ curve |
| **Particle Size (Diffraction)** | $d = \dfrac{1.22 \lambda D}{r_1}$ | Fraunhofer laser bench (`632.8 / 532 / 405 nm`), Airy diffraction rings, $2r_1$ micrometer overlay, $r_1$ vs $D$ curve |
| **LDR Characteristics** | $R = k \cdot d^\alpha$ | Optical rail (`15–100 cm`) with tungsten lamp cone, sliding CdS photoresistor carriage, Linear & Log-Log slope plots |
| **Planck's Constant** | $e V_0 = h \nu - \phi$ | Quartz vacuum photocell, 5 monochromatic LEDs (`405–650 nm`), animated photoelectrons, least-squares $V_0$ vs $\nu$ fit |

---

## Architecture

Murai separates native Android navigation and media from deterministic physics rendering:

```text
app/src/main/
├── assets/
│   ├── experiments.json          # Experiment definitions, apparatus, formulae, notes
│   ├── resources.json            # Reference library modules & constants
│   ├── raw/                      # Bundled offline MP4 walkthroughs (uncompressed)
│   └── simulations/              # Self-contained HTML5/Canvas/SVG physics workbenches
├── java/com/example/murai/
│   ├── data/                     # Models & concurrent bitmap/JSON repositories
│   └── ui/
│       ├── components/           # Liquid-pill top bar, concentric cards, search
│       ├── player/               # Fullscreen Media3 ExoPlayer + floating overlay
│       ├── screens/              # Adaptive Experiments, Resources, Simulation, Settings
│       └── theme/                # Dynamic dark/light palette tokens
└── res/                          # Vector launcher icon, splash overrides, studio covers
```

---

## Getting Started

### Requirements
- **Android Studio** (Ladybug or newer) / **JDK 17+**
- **Android SDK 35** (minSdk 24 / Android 7.0+)

### Build & Test
```bash
git clone https://github.com/Nikhil0311-cod/MURAI.git
cd MURAI
./gradlew testDebugUnitTest assembleDebug
```
The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. Signed release APKs are available on the [Releases](https://github.com/Nikhil0311-cod/MURAI/releases) page.

---

## Support & Issue Resolution

- **48-Hour Resolution SLA:** Any reported bug fixes or feature requests submitted via [GitHub Issues](https://github.com/Nikhil0311-cod/MURAI/issues) are triaged and resolved within **48 hours**.

## Contributing

Contributions—from new physics modules and simulation improvements to UI polish and bug fixes—are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines on setting up your environment, code style, and submitting pull requests.

## License

Murai is open-source software licensed under the [MIT License](LICENSE).
