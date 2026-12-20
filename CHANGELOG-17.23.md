# 17.23 — Local tools and conversation stability
- Offline arithmetic with bounded expression parser, no eval; floating point arithmetic, not suitable for exact financial calculations.
- Single conversation worker; cancellation clears pending work and invalidates old results. Active HTTP may finish before next request starts.
- Lifecycle invalidates results and shuts down worker.
- Eight standalone Java checks passed. Android build and runtime unverified.
