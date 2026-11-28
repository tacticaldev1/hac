# Stage 14 — release-candidate handoff

Added release-status documentation and one-command build scripts for Linux/macOS and Windows. The handoff distinguishes passing source-level checks from the still-unverified full Fabric build.

Local validation:
- Settings smoke tests: PASS.
- Fabric metadata and default config JSON: PASS.
- Gradle build: NOT RUN (Gradle is not installed in this environment).
- Minecraft runtime test: NOT RUN.
- Compiled JAR / standalone EXE: NOT PRODUCED.

This stage is a source release candidate, not a verified binary release.
