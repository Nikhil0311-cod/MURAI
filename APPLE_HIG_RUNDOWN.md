# Apple Human Interface Guidelines (HIG) — Exhaustive App Design Rundown

Source: [Apple Developer — Human Interface Guidelines](https://developer.apple.com/design/human-interface-guidelines/)

This document provides an exhaustive breakdown of Apple's design language across **Platforms**, **Foundations**, **Patterns**, **Components**, and **Inputs**, including the specific rules, metrics, and behaviors required to build native-feeling Apple-grade apps.

---

## Table of Contents
1. [Platforms (Designing for Apple Devices)](#1-platforms)
2. [Foundations (17 Topics)](#2-foundations)
3. [Patterns (25 Topics)](#3-patterns)
4. [Components (8 Categories)](#4-components)
5. [Inputs (13 Topics)](#5-inputs)
6. [Quick-Reference Engineering Checklist](#6-quick-reference-engineering-checklist)

---

## 1. Platforms

| Platform | URL | Core Design Paradigm |
| :--- | :--- | :--- |
| **iOS** | `/designing-for-ios` | Direct manipulation, one-handed ergonomics, stack + tab navigation, Dynamic Island / Live Activities, compact-first layouts. |
| **iPadOS** | `/designing-for-ipados` | Expansive multi-column canvas (`NavigationSplitView`), adaptive size classes (`compact` vs `regular`) for Split View & Slide Over, popovers over full-screen modals, multi-modal input (Touch + Trackpad/Mouse + Keyboard + Apple Pencil), ~3 ft viewing distance typography. |
| **macOS** | `/designing-for-macos` | Multi-window desktop workspaces, persistent top Menu Bar, precision pointer & keyboard-first workflows, inspector panels, sidebars. |
| **visionOS** | `/designing-for-visionos` | Spatial computing, glass materials, eye-and-hand indirect/direct gestures, ornaments, depth & scale comfort. |
| **watchOS** | `/designing-for-watchos` | Glanceable 1–2 second interactions, Digital Crown, complications, dark backgrounds with high-contrast accents. |
| **tvOS** | `/designing-for-tvos` | 10-foot viewing distance, focus-driven navigation via Siri Remote, Top Shelf previews, rich parallax imagery. |

### Key `designing-for-ipados` Rules
- **Never just scale up a phone UI:** Use the extra space for sidebars, split views, and richer previews rather than stretching single-column lists.
- **Adapt dynamically to size classes:** Support Split View and Slide Over without hardcoding fixed screen widths.
- **Prefer Popovers over full-screen modals:** Anchor transient choices to the control that invoked them.
- **Support multi-modal input:** Seamlessly combine touch, pointer hover states, hardware keyboard shortcuts, and drag-and-drop.

---

## 2. Foundations

URL: [`https://developer.apple.com/design/human-interface-guidelines/foundations`](https://developer.apple.com/design/human-interface-guidelines/foundations)

### 2.1 Accessibility (`/accessibility`)
- Core pillars: **Intuitive**, **Perceivable**, **Adaptable**.
- Support VoiceOver (semantic labels, hints, traits), Switch Control, Voice Control, Dynamic Type scaling, Bold Text, Increase Contrast, Reduce Transparency, and Reduce Motion.
- Never rely on color alone to convey meaning; pair color with icons or text.

### 2.2 App Icons (`/app-icons`)
- Simple, recognizable silhouette with a single focal point; avoid text inside icons.
- Follow platform grid and corner-radius masks; test at small (notification/settings) and large (App Store) sizes.

### 2.3 Branding (`/branding`)
- Integrate brand identity subtly through accent color, typography, and tone without overpowering content.
- Avoid putting logos or branding banners on every screen; prioritize **clarity, deference, and depth**.

### 2.4 Color (`/color`)
- Use **semantic system colors** (`systemBackground`, `secondarySystemBackground`, `label`, `secondaryLabel`, `systemBlue`, `systemGreen`, `systemRed`) rather than static hex values.
- Ensure sufficient contrast (WCAG AA minimum: 4.5:1 for body text, 3:1 for large text/UI).
- Adapt automatically to Light Mode, Dark Mode, and Increased Contrast settings.

### 2.5 Dark Mode (`/dark-mode`)
- Not a simple color inversion: use layered dark grays (`#000000` base, `#1C1C1E` elevated cards, `#2C2C2E` tertiary fills) to preserve depth.
- Desaturate or tune bright accents so they don't vibrate visually on dark surfaces.
- Respect the user's system appearance preference automatically.

### 2.6 Icons (`/icons`)
- Keep interface icons clean, minimalist, and universally understood.
- Clearly distinguish active, inactive, selected, and disabled states.

### 2.7 Images (`/images`)
- Supply high-resolution assets (`@2x`, `@3x`) and preserve aspect ratios without stretching or clipping.
- Avoid baking text into raster images so localization and Dynamic Type remain intact.

### 2.8 Immersive Experiences (`/immersive-experiences`)
- Minimize chrome and UI clutter during full-screen media, simulations, or spatial experiences; reveal controls on demand.

### 2.9 Inclusion (`/inclusion`)
- Use respectful, inclusive language, imagery, and defaults; avoid unnecessary assumptions about gender, culture, or ability.

### 2.10 Layout (`/layout`)
- Respect **Safe Areas** (status bar, home indicator, rounded corners, camera cutouts).
- Maintain consistent outer margins (typically `16–24 pt`) and generous whitespace to reduce cognitive load.
- Enforce minimum **`44 × 44 pt`** hit targets for all interactive controls.
- Keep line lengths comfortable on wide screens (e.g., `~60–75` characters / readable max-width containers).

### 2.11 Materials (`/materials`)
- Use translucent blur materials (`ultraThin`, `thin`, `regular`, `thick`) for floating bars, overlays, and popovers so underlying context remains subtly visible.
- Provide solid fallbacks when Reduce Transparency is enabled.

### 2.12 Motion (`/motion`)
- Motion should feel purposeful, responsive, and physically grounded—never gratuitous.
- Honor **Reduce Motion** by replacing large spatial transitions with gentle crossfades.

### 2.13 Privacy (`/privacy`)
- Request permissions only when needed (just-in-time), explain why clearly, and operate with minimal data collection.

### 2.14 Right to Left (`/right-to-left`)
- Mirror navigation bars, back chevrons, horizontal layouts, and progress direction for RTL locales (Arabic, Hebrew), while keeping universal media playback controls left-to-right.

### 2.15 SF Symbols (`/sf-symbols`)
- Prefer unified vector iconography that aligns optically with typography weights, sizes, and rendering modes (monochrome, hierarchical, palette, multicolor).

### 2.16 Spatial Layout (`/spatial-layout`)
- On spatial displays, place primary content comfortably within the user's natural field of view and avoid locking UI rigidly to head movement.

### 2.17 Typography (`/typography`)
- Use the system typeface (**San Francisco / SF Pro**; **SF Compact**; **SF Rounded**; **SF Mono** for code/tabular numbers).
- Use semantic text styles (*Large Title*, *Title 1–3*, *Headline*, *Body*, *Callout*, *Subheadline*, *Footnote*, *Caption 1–2*).
- Avoid ALL-CAPS with wide letter-spacing on section headers; prefer clean Title Case / Sentence Case.
- Use **tabular numerals** (`tnum`) in tables, timers, and live readouts so digits don't jitter when updating.

---

## 3. Patterns

URL: [`https://developer.apple.com/design/human-interface-guidelines/patterns`](https://developer.apple.com/design/human-interface-guidelines/patterns)

1. **Charting data (`/charting-data`):** Keep charts clean, label axes clearly, avoid 3D distortion, and expose data summaries to VoiceOver.
2. **Collaboration and sharing (`/collaboration-and-sharing`):** Use standard system share sheets and clear participant/status indicators.
3. **Drag and drop (`/drag-and-drop`):** Support dragging items within and between apps on iPadOS/macOS with clear drop-target highlights.
4. **Entering data (`/entering-data`):** Pre-fill sensible defaults, validate inline without jarring modals, and match keyboard type to field content.
5. **Feedback (`/feedback`):** Acknowledge every interaction immediately via visual state changes, haptics, or clear, actionable error messages.
6. **File management (`/file-management`):** Use standard document browsers/pickers; auto-save user work continuously.
7. **Going full screen (`/going-full-screen`):** Hide non-essential chrome during immersive tasks and provide a clear, reachable exit affordance.
8. **Launching (`/launching`):** Launch directly into usable content; avoid splash screens or marketing banners.
9. **Live-viewing apps (`/live-viewing-apps`):** Optimize for continuous low-latency updates with minimal battery/CPU overhead.
10. **Loading (`/loading`):** Never show a blank screen—render skeleton placeholders or immediate structure; load heavy assets asynchronously; use determinate progress bars when duration is known and spinners when indeterminate.
11. **Managing accounts (`/managing-accounts`):** Delay sign-in until required; support Sign in with Apple and Keychain autofill.
12. **Managing notifications (`/managing-notifications`):** Request permission in context and keep notifications timely, actionable, and grouped.
13. **Modality (`/modality`):** Use modal views (sheets, alerts, popovers) only for focused, self-contained tasks or critical decisions; always provide an obvious dismiss/cancel path.
14. **Multitasking (`/multitasking`):** Preserve state cleanly across backgrounding, Split View, Slide Over, and window resizing.
15. **Offering help (`/offering-help`):** Provide contextual, non-intrusive help rather than dense manuals.
16. **Onboarding (`/onboarding`):** Ideally unnecessary—if used, make it **fast, interactive, and skippable**.
17. **Playing audio (`/playing-audio`):** Respect system audio sessions, mute switches, and interruptions (calls, other media).
18. **Playing haptics (`/playing-haptics`):** Pair subtle haptics with meaningful state changes (success, warning, selection) without overusing them.
19. **Playing video (`/playing-video`):** Support standard play/pause, scrubbing, volume, airplay/PiP where applicable, and pause cleanly on backgrounding.
20. **Printing (`/printing`):** Present standard print sheets with clean page previews.
21. **Ratings and reviews (`/ratings-and-reviews`):** Prompt only after meaningful positive engagement, never mid-task or on launch.
22. **Searching (`/searching`):** Place search fields predictably (top of sidebars/lists), filter live as the user types, provide a clear (`×`) button, and show helpful empty states.
23. **Settings (`/settings`):** Group related preferences cleanly in inset grouped lists, use standard toggles/pickers, and choose smart defaults so users rarely need to visit Settings.
24. **Undo and redo (`/undo-and-redo`):** Support non-destructive actions and standard undo (`Cmd+Z` / shake / button) for edits.
25. **Workouts (`/workouts`):** Display high-contrast, glanceable real-time metrics with large numerals.

---

## 4. Components

URL: [`https://developer.apple.com/design/human-interface-guidelines/components`](https://developer.apple.com/design/human-interface-guidelines/components)

### 4.1 Content
- **Charts:** Accessible data visualizations.
- **Image views:** Crisp media containers respecting aspect ratio and corner radius.
- **Text views:** Multi-line scrollable/editable text blocks.
- **Web views:** Embedded HTML/JS containers that integrate seamlessly with native back/forward navigation.

### 4.2 Layout and Organization
- **Collections:** Adaptive grids and horizontal/vertical item collections.
- **Lists and tables:** Inset grouped rows (`RoundedCornerShape`), `0.5 pt` hairline separators, and structured columns.
- **Ornaments:** Floating accessory toolbars (visionOS).
- **Outline views:** Expandable/collapsible hierarchical trees.
- **Panels:** Floating auxiliary inspectors/palettes.
- **Scroll views:** Smooth scrolling with automatic translucent indicators and edge bounce; avoid conflicting same-axis nested scrolls.
- **Sidebars:** Leading-edge primary navigation columns on iPadOS/macOS.
- **Split views:** Multi-column master-detail layouts.
- **Tab views:** Peer-level view switching.
- **Toolbars:** Top or bottom contextual action bars.

### 4.3 Menus and Actions
- **Activity views:** System share/action sheets.
- **Buttons:** Clear hierarchy (Filled primary pill, Tinted/Gray secondary pill, Plain text button) with `44 × 44 pt` minimum hit targets.
- **Context menus:** Long-press / right-click contextual actions.
- **Dock menus:** App icon right-click menus (macOS).
- **Edit menus:** Cut, Copy, Paste, Select, Lookup.
- **Menu bar:** Global top-level command menus (macOS/iPadOS).
- **Pop-up buttons:** Mutually exclusive option menu triggers.
- **Pull-down buttons:** Action menu triggers.

### 4.4 Navigation and Search
- **Navigation bars:** Back button with parent title, current view title, and trailing actions.
- **Search fields:** Rounded search inputs with magnifying glass icon, placeholder, and clear button.
- **Tab bars:** Persistent top-level peer navigation (compact bottom bar on iPhone; floating segmented pill or sidebar on iPadOS).

### 4.5 Presentation
- **Action sheets / Confirmation dialogs:** Choice lists anchored to destructive or branching actions.
- **Alerts:** Concise, critical interruptions with clear action verbs.
- **Page controls:** Subtle dot indicators for paged views.
- **Popovers:** Anchored floating containers on iPadOS/macOS.
- **Sheets:** Dismissible modal cards for focused subtasks.

### 4.6 Selection and Input
- **Color wells:** System color pickers.
- **Combo boxes:** Text field + dropdown suggestions.
- **Date pickers:** Compact, graphical, or wheel date/time selectors.
- **Pickers:** Wheel, menu, or inline value selectors.
- **Segmented controls:** Linear pill track for 2–5 mutually exclusive views/modes.
- **Sliders:** Continuous value adjustment with clear min/max or live readout.
- **Steppers:** Incremental `−` / `+` fine-tuning controls.
- **Text fields:** Single-line inputs with clear labels and validation.
- **Toggles / Switches:** Binary on/off switches (system green when active) without redundant "On/Off" text labels.

### 4.7 Status
- **Activity rings:** Closed-loop progress rings.
- **Badges:** Numeric or dot indicators for unread/status counts.
- **Banners:** Transient non-blocking status notices.
- **Gauges:** Linear or circular bounded-range meters.
- **Progress indicators:** Determinate bars and indeterminate spinners.

### 4.8 System Experiences
- **App Shortcuts**, **Complications**, **Control Center modules**, **Live Activities**, **Quick Actions**, **Snippets**, **Top Shelf**, **Watch faces**, **Widgets**.

---

## 5. Inputs

URL: [`https://developer.apple.com/design/human-interface-guidelines/inputs`](https://developer.apple.com/design/human-interface-guidelines/inputs)

1. **Action button (`/action-button`):** Trigger primary quick actions cleanly when mapped.
2. **Apple Pencil and Scribble (`/apple-pencil`):** Low-latency drawing/annotation, palm rejection, double-tap/squeeze tool switching, and handwriting-to-text in standard fields.
3. **Camera Control (`/camera-control`):** Hardware shutter/zoom/exposure interactions.
4. **Digital Crown (`/digital-crown`):** Precision rotational scrolling and value adjustment with haptic detents.
5. **Eyes (`/eyes`):** Gaze-based hover/focus highlights with comfortable target spacing (visionOS).
6. **Focus and selection (`/focus-and-selection`):** Clear visual focus rings and directional navigation (`Up`/`Down`/`Left`/`Right`/`Enter`) for keyboards, remotes, and accessibility.
7. **Game controls (`/game-controls`):** Standard controller glyphs, dead-zone handling, and seamless controller/touch switching.
8. **Gestures (`/gestures`):** Predictable tap, double-tap, long-press, swipe, pinch, and drag behaviors with immediate visual tracking.
9. **Gyroscope and accelerometer (`/gyroscope-and-accelerometer`):** Smooth motion filtering without disorienting camera jumps.
10. **Keyboards (`/keyboards`):** Support hardware keyboard navigation (`Esc` to dismiss/back, `Arrow` keys for lists, `Space` for media play/pause, `Cmd/Ctrl + 1..9` for tabs, `Cmd + F` for search).
11. **Nearby interactions (`/nearby-interactions`):** Spatial awareness and UWB proximity feedback.
12. **Pointing devices (`/pointing-devices`):** Support trackpad/mouse cursor hover states (`PointerIcon.Hand` / highlight lift) and secondary/right-click context menus.
13. **Remotes (`/remotes`):** Directional focus navigation and play/pause/menu button conventions.

---

## 6. Quick-Reference Engineering Checklist

- [x] **System Colors & Light/Dark Parity:** Neutral grouped backgrounds (`#F2F2F7` / `#000000`), elevated cards (`#FFFFFF` / `#1C1C1E`), semantic accents (`#0071E3` / `#0A84FF`).
- [x] **Typography:** Title Case headers, tight negative tracking on large titles, tabular numerals (`tnum`) on live readouts/tables, no wide-tracked ALL-CAPS.
- [x] **Layout & Safe Areas:** Respect status/navigation bar insets, `44 × 44 pt` minimum touch targets, readable max line widths (`≤ 920 dp`) on detail pages.
- [x] **Adaptive iPadOS Split View:** 2-column Master-Detail layout on wide screens (`>= 620 dp`), collapsing cleanly to single-column on compact widths.
- [x] **Search & Empty States:** Inline rounded search bars in sidebars with clear button and helpful empty-state messages.
- [x] **Multi-Modal Input:** Touch + Pointer hover (`PointerIcon.Hand`) + Hardware keyboard shortcuts (`Esc`, `Ctrl/Cmd + 1/2/3`, `Up/Down`, `Space`).
