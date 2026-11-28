# NOVA Injector addition

Added `injector/`, a Windows Forms .NET 8 desktop app source with a large purple INJECT button. It builds the adjacent Fabric mod with Gradle, backs up and installs the resulting JAR, then opens the official Minecraft Launcher. It does not inject into a running process or handle Microsoft credentials.

To produce the Windows EXE, install .NET 8 SDK on Windows and run `injector\publish-windows.ps1`. The EXE is not precompiled in this archive. The Fabric mod build and in-game behavior still require validation on the user's Windows machine.
