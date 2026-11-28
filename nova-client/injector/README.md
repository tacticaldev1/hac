# NOVA Injector (Windows desktop app source)

This is a GUI installer/launcher, not a process-memory injector. It installs the Fabric mod into `.minecraft\mods`.

Build the EXE by running `publish-windows.ps1` from this folder after installing the .NET 8 SDK.

INJECT builds the NOVA Fabric mod, backs up and installs its JAR, then opens the official Minecraft Launcher only if an executable or Start Menu shortcut is found. It deliberately does not invoke the ambiguous Minecraft URL protocol, which Windows may route to Bedrock. If the official launcher cannot be located, open it manually from the Windows Start menu. Choose Minecraft: Java Edition, select Fabric 1.21.4, and press Play. Fabric API must also be installed.

The app does not handle Microsoft credentials or silently start a game session.
