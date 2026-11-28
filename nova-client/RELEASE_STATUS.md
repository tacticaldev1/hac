# NOVA 1.0.0 — release-candidate status

## What is included
- Fabric client project targeting Minecraft 1.21.4 / Java 21.
- Combat, movement, visual, HUD, ClickGUI, settings and local configuration source.
- Windows setup helper and CI workflow.
- Dependency-free settings smoke tests.

## Checks actually completed in this workspace
- `tools/setting-smoke-test/run.sh`: PASS (compiled with the installed `javac` and executed).
- `src/main/resources/fabric.mod.json`: valid JSON.
- `DEFAULT_CONFIG.json`: valid JSON.
- Distribution ZIP integrity: PASS.

## Release blockers
A full Fabric build has **not** been completed here because Gradle is not installed in this environment. Consequently:
- Minecraft/Fabric/Yarn API compatibility is not confirmed.
- No release JAR has been generated.
- No Minecraft runtime/in-game test has been performed.
- No standalone Windows EXE exists; the supplied `.bat`/PowerShell files are setup helpers only.

Do not label this archive a tested or finished binary release.

## Required final release procedure
1. Install Java 21 and Gradle 8.12.1 or use the included GitHub Actions workflow.
2. Run `gradle --no-daemon clean build` from this project directory.
3. Resolve every compiler/test failure until CI is green.
4. Install the resulting `build/libs/nova-client-*.jar` into a Minecraft 1.21.4 Fabric instance with Fabric API.
5. Launch a local test world and exercise the ClickGUI, module toggles, config save/load, HUD, and each visual module.
6. Only then publish the JAR as a verified release.

The CI workflow at `.github/workflows/fabric-build.yml` runs the Gradle build on pushes, pull requests, and manual dispatch.


## Injector addition
A .NET 8 Windows Forms injector-style installer/launcher source is included in `injector/`. It is source only; publish on Windows with the .NET 8 SDK using `injector\publish-windows.ps1`. It installs the built JAR and opens the official launcher; the user selects the Fabric profile and presses Play.
