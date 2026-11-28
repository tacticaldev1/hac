$ErrorActionPreference = "Stop"
$Root = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$Source = Join-Path $Root "src\main\java"
$Out = Join-Path ([System.IO.Path]::GetTempPath()) ("nova-smoke-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $Out | Out-Null
try {
    javac -d $Out `
      (Join-Path $Source "dev\nova\client\setting\Setting.java") `
      (Join-Path $Source "dev\nova\client\setting\NumberSetting.java") `
      (Join-Path $Source "dev\nova\client\setting\BooleanSetting.java") `
      (Join-Path $PSScriptRoot "SettingSmokeTest.java")
    if ($LASTEXITCODE -ne 0) { throw "javac failed" }
    java -cp $Out SettingSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "Smoke tests failed" }
}
finally { Remove-Item -Recurse -Force $Out -ErrorAction SilentlyContinue }
