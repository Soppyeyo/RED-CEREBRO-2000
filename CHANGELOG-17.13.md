# 17.13 — Reasoning & UI
MobilePlanner now prioritizes configured providers by a fixed heuristic and checks proposed actions against observed element capabilities before returning them. Invalid JSON or invalid decisions can fall back within existing quotas. No extra verifier call. Terminal decisions remain unverified suggestions. Existing confirmation policy remains.
UI: typography, status panel, accessible live status, input styling, primary action contrast.
Seven pure Java checks passed. Android build and real API/device tests not run. No new neural model or training. Provider order is a heuristic, not a measured benchmark.
