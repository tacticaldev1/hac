# NOVA Launcher (Windows)

NOVA Launcher is a single-file Windows desktop installer for the NOVA Fabric client. It is an installer/launcher companion, not a process injector and not a replacement for the official Minecraft Launcher.

## What it does

- Downloads the NOVA mod and the matching Fabric API release assets from this repository's latest GitHub Release.
- Verifies both downloads against the release SHA-256 manifest before installing.
- Installs them to the current Windows user's `%APPDATA%\\.minecraft\\mods` folder.
- Makes timestamped backups before replacing existing files.
- Detects whether a Fabric Loader 1.21.4 profile appears to be installed.
- Opens the official Minecraft Launcher so the player can choose their Java profile and sign in themselves.

## Privacy and consent

- No telemetry, analytics, crash upload, or background service.
- Does not request, read, or store Microsoft account credentials or session tokens.
- Does not read the user's Windows account name or embed a developer machine path.
- Downloads only the release assets named in the source and writes only to the Minecraft mods folder and a temporary setup folder.
- Shows an installation approval prompt before downloading or changing files.

The EXE is not digitally code-signed yet. Windows SmartScreen may show an unknown-publisher warning until the project obtains a code-signing certificate. Do not tell users to ignore security warnings; publish hashes and let them verify the release.

## Build locally

Requires the .NET 8 SDK on Windows:

```powershell
.\publish-windows.ps1
```

The result is `bin\\Release\\net8.0-windows\\win-x64\\publish\\NOVA-Launcher.exe`. It is self-contained for Windows x64 and does not require the .NET runtime to be preinstalled.

## Release assets required

The latest GitHub Release must contain these exact names:

- `NOVA-Launcher.exe`
- `nova-client.jar`
- `fabric-api.jar`
- `SHA256SUMS`

The GitHub Actions workflow in `.github/workflows/nova-release.yml` builds the Fabric mod, obtains the pinned Fabric API dependency, publishes the self-contained launcher, generates checksums, and attaches all four assets to a version-tagged release.

## Compatibility

- Windows 10/11 x64
- Minecraft Java Edition 1.21.4
- Fabric Loader 0.16.10 or compatible 1.21.4 loader
- Fabric API 0.119.2+1.21.4
