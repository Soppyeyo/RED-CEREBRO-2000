# Build and verification — 17.45-alpha
Requirements: JDK 17, Gradle 8.11.1, Android SDK 35 and build tools 35.0.0. Internet access for dependency resolution only. No external model or API credentials supplied.
Standard: `gradle :app:assembleDebug :app:assembleDebugAndroidTest`
Experimental local neural: `gradle -PnexusNeural=true :app:assembleDebug`
The same application ID is used by both variants; use the appropriate variant. The standard APK excludes local inference.
CI: `.github/workflows/android.yml` builds and smoke-tests standard; separate experimental build job compiles but does not run inference.
Model setup: use a trusted compatible .litertlm model from a source with a license you accept, at most 1.5 GiB. The source file is not bundled. Import in Intelligence and connections, then activate the local mode. SHA-256 displayed for manual comparison to the trusted publisher; it does not verify authenticity by itself. Each query opens and closes a fresh engine and conversation. No prior private notes or previous chat are passed automatically. Native failure, overheating mid-generation, runtime availability and speed are unverified; even compatible devices may be unable to run a model. Use a small quantized model, not a large model. Cancellation discards results, may not immediately stop native inference.
Sources:
- https://github.com/google-ai-edge/LiteRT-LM/tree/v0.16.1 (Apache-2.0; dependency resolved by Gradle, not copied)
- https://github.com/google-ai-edge/LiteRT-LM/blob/v0.16.1/kotlin/java/com/google/ai/edge/litertlm/Config.kt
- https://github.com/google-ai-edge/LiteRT-LM/blob/v0.16.1/kotlin/java/com/google/ai/edge/litertlm/Conversation.kt
- https://developer.android.com/build/releases/agp-8-10-0-release-notes
