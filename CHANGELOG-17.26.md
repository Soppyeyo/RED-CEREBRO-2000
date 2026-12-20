# 17.26 — Voice turn-taking
- Optional foreground conversation using Android on-device recognition (API 31+).
- Explicit microphone permission, stop on pause, manual stop and resource deferral between turns.
- Resume listening after TTS completion or error; no wake phrase required in this mode.
- Existing 20 JVM suites passed; Android compilation and device tests not performed.
- Not a local generative model. Recognition depends on installed Android language support. No background listening.
