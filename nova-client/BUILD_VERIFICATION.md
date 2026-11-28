# Stage 12 — Build verification

## Definite source correction

`VisualRenderer.java` referenced `PlayerEntity` without importing
`net.minecraft.entity.player.PlayerEntity`. The missing import has been added.

## Repeatable CI build

`.github/workflows/fabric-build.yml` runs on pushes, pull requests, and manual
workflow dispatch. It provisions Temurin Java 21 and Gradle 8.12.1, then runs:

```sh
gradle --no-daemon clean build
```

The build must complete successfully before treating the source as a verified
Minecraft 1.21.4 Fabric mod. A CI workflow file is not itself evidence that
the build passed; check the Actions run result in the repository.

## Local validation status

- Source archive extraction: passed.
- ZIP integrity: passed after packaging.
- Definite missing Java import found and corrected.
- Local Gradle build: not run; Gradle is not installed in this environment.
- Minecraft runtime test: not run.
- Compiled mod JAR: not produced or included.

The CI workflow is intended to expose any remaining mapping/API/compiler
errors. Do not distribute this as a working compiled client until that build
and an in-game smoke test pass.


## Follow-up HUD update
Added optional world clock, facing direction/yaw, and active status-effect rows to `NovaHud`, with matching `HudModule` BooleanSettings. These use existing HUD rendering and settings persistence paths. Source reviewed; Gradle build and in-game runtime validation remain pending because Gradle is unavailable in the editing environment.
