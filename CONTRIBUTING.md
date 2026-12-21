# Contributing to Murai

Thank you for your interest in contributing to **Murai**!

## Development Setup

1. Fork the repository and clone your fork:
   ```bash
   git clone https://github.com/<your-username>/MURAI.git
   cd MURAI
   ```
2. Open the project in **Android Studio** or verify from the command line:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```

## Guidelines

- **Keep it Offline-First:** Simulations and core assets must work without network access.
- **Adaptive Layouts:** Ensure any new Compose screen or HTML5 simulation adapts cleanly across both compact portrait phones (`< 600dp`) and landscape tablets (`>= 840dp`).
- **Theme Parity:** Support both Dark (`?theme=dark`) and Light (`?theme=light`) modes in HTML5 simulations and respect `MuraiTheme.colors` in Compose.
- **Verify Before Submitting:** Run `./gradlew testDebugUnitTest assembleDebug` and confirm all checks pass before opening a pull request.

## Pull Request Process

1. Create a descriptive feature or fix branch (`feat/new-experiment` or `fix/audio-sync`).
2. Keep commits focused and clear.
3. Open a Pull Request describing the change, affected modules, and test results.
