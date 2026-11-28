# Stage 13 — source-level smoke tests

Added dependency-free Java smoke tests for the setting classes that do not require Minecraft or Fabric:
- numeric initial values
- step rounding
- upper/lower clamping
- non-finite number fallback
- boolean setting updates

Run on Linux/macOS with `bash tools/setting-smoke-test/run.sh`, or on Windows with `powershell -ExecutionPolicy Bypass -File tools/setting-smoke-test/run.ps1`.

This does not replace a full Fabric/Gradle build. The Minecraft renderer, event hooks, and UI still require compilation against the configured Minecraft 1.21.4/Yarn/Fabric dependencies and in-game testing.
