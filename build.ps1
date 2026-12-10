# Build, test and package the Connect-4 Java game (Windows PowerShell).
#   .\build.ps1          compile, run all tests, build docs\connect4.jar
#   .\build.ps1 play     also start the console game
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (Test-Path out) { Remove-Item -Recurse -Force out }
$sources = Get-ChildItem -Recurse -Filter *.java src, test | ForEach-Object { $_.FullName }

# Java 11 bytecode, because CheerpJ runs the jar with its Java 11 runtime.
javac --release 11 -Xlint:all -d out $sources
if ($LASTEXITCODE -ne 0) { exit 1 }

java -cp out AllTests
if ($LASTEXITCODE -ne 0) { Write-Host "Tests failed - jar not rebuilt."; exit 1 }

# Find the 'jar' tool (it is not always on PATH): <java.home>\bin\jar.exe
$jar = (Get-Command jar -ErrorAction SilentlyContinue).Source
if (-not $jar) {
    $props = cmd /c "java -XshowSettings:properties -version 2>&1" | Out-String
    $javaHome = ([regex]::Match($props, "java\.home = (.+)")).Groups[1].Value.Trim()
    $jar = Join-Path $javaHome "bin\jar.exe"
}

# The web jar holds only the game (no tests).
& $jar --create --file docs/connect4.jar --main-class Test -C out connect4 -C out Test.class
Write-Host "Built docs/connect4.jar"

# Copy the Java sources so the "How it works" page shows the real, current code.
if (Test-Path docs/code) { Remove-Item -Recurse -Force docs/code }
Copy-Item -Recurse src docs/code
Write-Host "Copied sources to docs/code"

if ($args[0] -eq "play") { java -cp out Test }
