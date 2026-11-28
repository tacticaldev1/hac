# Stage 11 — Windows setup workflow

Added a Windows PowerShell setup script and a double-click batch entry point. The helper checks for Java 21+, invokes the installed Gradle command, then installs the newest non-sources JAR into the current user's Minecraft `mods` folder. Existing same-name JARs are backed up with a timestamp.

This is a setup helper, not a standalone launcher or executable. It delegates authentication and game launch to the official Minecraft Launcher and never handles account credentials.

Validation performed: ZIP archive integrity only. The PowerShell script was not run on Windows, and the Minecraft/Fabric Gradle build was not run. Gradle wrapper files and compiled JAR/EXE outputs are not included.
