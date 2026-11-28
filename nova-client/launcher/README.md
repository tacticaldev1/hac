# NOVA Windows setup helper

This is a convenience script, not a standalone Minecraft launcher. It does not handle Microsoft sign-in, download Minecraft, or manage game accounts. Use the official Minecraft Launcher for sign-in and start the Fabric profile there.

## Requirements

- Windows 10 or 11
- Java 21 JDK available on `PATH`
- Gradle 8.x or newer available on `PATH`
- Minecraft 1.21.4 with Fabric Loader and Fabric API installed

## Use

1. Extract the complete NOVA project folder.
2. Install the requirements above.
3. Double-click `NOVA-Setup.bat` inside this folder.
4. The script runs `gradle --no-daemon clean build`, then copies the newest non-sources JAR from `build/libs` into `%APPDATA%\.minecraft\mods`.
5. In the official Minecraft Launcher, choose your Fabric 1.21.4 installation and launch the game.

Optional command-line modes from PowerShell:

- `.\nova-setup.ps1 -BuildOnly` builds without installing.
- `.\nova-setup.ps1 -InstallOnly` installs an already-built JAR.

If a JAR with the same name already exists in the mods folder, the script makes a timestamped `.bak-*` copy before replacing it.

## Notes and limitations

- The helper deliberately does not download Gradle, Java, Minecraft, Fabric, or any other executable.
- It never asks for, reads, or stores Microsoft credentials.
- It is not an `.exe` and does not replace the official Minecraft Launcher.
- The current project does not include the Gradle wrapper. Install Gradle separately and make sure `gradle` is on `PATH`.
- A successful script run depends on the project's source compiling against the configured Minecraft/Fabric versions. The helper itself has not been executed on Windows in this environment.
