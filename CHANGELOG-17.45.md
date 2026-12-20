# 17.45-alpha — NEURAL LOCAL (experimental)
- Added an opt-in Android build (`-PnexusNeural=true`) using Google LiteRT-LM 0.16.1.
- Imports a user-selected .litertlm file into private no-backup storage, bounded and hashed; atomic replacement, no automatic download, no model weights included.
- CPU, 2 threads, 1024 context tokens, up to 384 output tokens, single-turn sessions; checks ARM64, available RAM, temperature/power policy before each generation. The checks are conservative heuristics, not a device compatibility guarantee.
- Local neural mode clears configured network providers and conversation history; no automatic cloud fallback. The mode is session-scoped. Explicit actions outside chat (e.g. browser) remain separate. Cancel discards pending results but may not immediately interrupt native generation.
- Agenda commands from text/voice, explicit save confirmation, and encrypted storage; no new reminder service.
- Secure flag on direct note editor dialog.
- Gradle toolchain updated to AGP 8.10.1 / Gradle 8.11.1, Kotlin 2.2.21 only applied to the neural variant. Separate CI job builds experimental APK, without claiming device inference verified.
- Existing standard variant excludes the neural engine and related buttons.
- JVM tests cover import size, SHA-256, cancellation, resource thresholds, and agenda commands; Android integration remains uncompiled in this environment.
