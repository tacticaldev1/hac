param(
    [switch]$BuildOnly,
    [switch]$InstallOnly
)
$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$ModsDir = Join-Path $env:APPDATA ".minecraft\mods"
$BuildDir = Join-Path $ProjectRoot "build\libs"

function Get-JavaMajor {
    $versionText = (& java -version 2>&1 | Out-String)
    if ($versionText -match 'version "(\d+)(?:\.(\d+))?') {
        return [int]$Matches[1]
    }
    throw "Could not read the Java version. Install a Java 21 JDK and reopen this window."
}

if (-not $InstallOnly) {
    if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
        throw "Java was not found on PATH. Install a Java 21 JDK first."
    }
    $javaMajor = Get-JavaMajor
    if ($javaMajor -lt 21) {
        throw "Java 21 or newer is required; detected Java $javaMajor."
    }
    if (-not (Get-Command gradle -ErrorAction SilentlyContinue)) {
        throw "Gradle was not found on PATH. Install Gradle 8.x or newer, then reopen this window. No third-party binaries are downloaded by this script."
    }
    Push-Location $ProjectRoot
    try {
        gradle --no-daemon clean build
        if ($LASTEXITCODE -ne 0) { throw "Gradle build failed with exit code $LASTEXITCODE." }
    }
    finally { Pop-Location }
    if ($BuildOnly) {
        Write-Host "Build completed. JAR files are in $BuildDir" -ForegroundColor Green
        exit 0
    }
}

if (-not (Test-Path $BuildDir)) {
    throw "No build/libs folder found. Build the project first."
}
$jars = @(Get-ChildItem $BuildDir -Filter "*.jar" -File | Where-Object { $_.Name -notmatch '(-sources|-javadoc)\.jar$' })
if ($jars.Count -eq 0) { throw "No mod JAR found in $BuildDir. Run the build first." }
$jar = $jars | Sort-Object LastWriteTime -Descending | Select-Object -First 1

New-Item -ItemType Directory -Force -Path $ModsDir | Out-Null
$destination = Join-Path $ModsDir $jar.Name
if (Test-Path $destination) {
    $stamp = Get-Date -Format "yyyyMMdd-HHmmss"
    Copy-Item $destination "$destination.bak-$stamp"
}
Copy-Item $jar.FullName $destination -Force
Write-Host "Installed $($jar.Name) to $ModsDir" -ForegroundColor Green
Write-Host "Start Minecraft using the matching Fabric 1.21.4 profile." -ForegroundColor Cyan
