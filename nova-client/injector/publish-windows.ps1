$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
dotnet publish .\NOVA.Injector.csproj -c Release -r win-x64 --self-contained true /p:PublishSingleFile=true /p:IncludeNativeLibrariesForSelfExtract=true
if ($LASTEXITCODE -ne 0) { throw "NOVA Launcher publish failed with exit code $LASTEXITCODE" }
$exe = Join-Path $PSScriptRoot "bin\Release\net8.0-windows\win-x64\publish\NOVA-Launcher.exe"
if (-not (Test-Path $exe)) { throw "Publish completed but executable was not found: $exe" }
Write-Host "Published standalone EXE: $exe" -ForegroundColor Green
