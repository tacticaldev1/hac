$ErrorActionPreference = "Stop"
$java = Get-Command java -ErrorAction SilentlyContinue
$gradle = Get-Command gradle -ErrorAction SilentlyContinue
if (-not $java) { throw "Java 21 is required and was not found on PATH." }
if (-not $gradle) { throw "Gradle 8.12.1 is required and was not found on PATH." }
$version = (& java -version 2>&1 | Out-String)
if ($version -notmatch 'version "(\d+)') { throw "Unable to determine Java version." }
if ([int]$Matches[1] -lt 21) { throw "Java 21 or newer is required." }
gradle --no-daemon clean build
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed with exit code $LASTEXITCODE." }
Get-ChildItem (Join-Path $PSScriptRoot "..\build\libs") -Filter "*.jar" |
  Where-Object { $_.Name -notmatch '(-sources|-javadoc)\.jar$' }
