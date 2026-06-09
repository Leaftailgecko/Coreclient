# Keep window open no matter what happens
try {

$ErrorActionPreference = "Stop"
$ModDir = "$PSScriptRoot\mod"
$GradleDir = "$env:APPDATA\.gradle-dist-leaf"
$GradleVersion = "8.14"
$GradleZipUrl = "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip"
$GradleExe = "$GradleDir\gradle-$GradleVersion\bin\gradle.bat"

Write-Host "=== Leaf Client Mod Builder ===" -ForegroundColor Green
Write-Host ""

# ── Find Java 21 automatically ───────────────────────────────
Write-Host "Looking for Java 21..." -ForegroundColor Cyan

$JavaExe = $null

# 1. Check JAVA_HOME env var
if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
    $JavaExe = "$env:JAVA_HOME\bin\java.exe"
    Write-Host "  Found via JAVA_HOME: $JavaExe" -ForegroundColor Gray
}

# 2. Search common install locations
if (-not $JavaExe) {
    $searchRoots = @(
        "C:\Program Files\Eclipse Adoptium",
        "C:\Program Files\Java",
        "C:\Program Files\Microsoft",
        "C:\Program Files\BellSoft",
        "C:\Program Files\Amazon Corretto",
        "C:\Program Files\Zulu"
    )
    foreach ($root in $searchRoots) {
        if (Test-Path $root) {
            $found = Get-ChildItem $root -Filter "java.exe" -Recurse -ErrorAction SilentlyContinue |
                     Where-Object { $_.FullName -notmatch "jre" } |
                     Select-Object -First 1
            if ($found) {
                $JavaExe = $found.FullName
                Write-Host "  Found: $JavaExe" -ForegroundColor Gray
                break
            }
        }
    }
}

# 3. Try 'java' from PATH
if (-not $JavaExe) {
    try {
        $javaPath = (Get-Command java -ErrorAction Stop).Source
        $JavaExe = $javaPath
        Write-Host "  Found via PATH: $JavaExe" -ForegroundColor Gray
    } catch {}
}

if (-not $JavaExe) {
    Write-Host ""
    Write-Host "ERROR: Could not find Java 21." -ForegroundColor Red
    Write-Host "Please install Eclipse Adoptium JDK 21 from:" -ForegroundColor Yellow
    Write-Host "  https://adoptium.net/temurin/releases/?version=21" -ForegroundColor Cyan
    Write-Host "Then run this script again." -ForegroundColor Yellow
    Read-Host "`nPress Enter to exit"
    exit 1
}

# Set JAVA_HOME and PATH for Gradle
$javaDir = Split-Path (Split-Path $JavaExe)
$env:JAVA_HOME = $javaDir
$env:PATH = "$javaDir\bin;" + $env:PATH
Write-Host "  JAVA_HOME set to: $javaDir" -ForegroundColor Gray

# ── Download Gradle if needed ────────────────────────────────
if (-not (Test-Path $GradleExe)) {
    Write-Host ""
    Write-Host "Downloading Gradle $GradleVersion..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Force -Path $GradleDir | Out-Null
    $zipPath = "$GradleDir\gradle.zip"
    Invoke-WebRequest -Uri $GradleZipUrl -OutFile $zipPath -UseBasicParsing
    Write-Host "  Extracting..." -ForegroundColor Gray
    Expand-Archive -Path $zipPath -DestinationPath $GradleDir -Force
    Remove-Item $zipPath
    Write-Host "  Gradle ready." -ForegroundColor Gray
}

# ── Pick Minecraft version ────────────────────────────────────
Write-Host ""
Write-Host "Which Minecraft version are you using?" -ForegroundColor Cyan
Write-Host "  1) 1.21.4 (default)"
Write-Host "  2) 1.21.1"
Write-Host "  3) 1.21"
Write-Host "  4) 1.20.4"
Write-Host "  5) 1.20.1"
$choice = Read-Host "Enter number (or press Enter for 1.21.4)"
switch ($choice) {
    "2" { $McVersion = "1.21.1"; $Yarn = "1.21.1+build.3";  $Loader = "0.16.5";  $Fabric = "0.102.0+1.21.1" }
    "3" { $McVersion = "1.21";   $Yarn = "1.21+build.9";    $Loader = "0.15.11"; $Fabric = "0.100.8+1.21"   }
    "4" { $McVersion = "1.20.4"; $Yarn = "1.20.4+build.3";  $Loader = "0.15.9";  $Fabric = "0.97.2+1.20.4"  }
    "5" { $McVersion = "1.20.1"; $Yarn = "1.20.1+build.10"; $Loader = "0.14.24"; $Fabric = "0.92.2+1.20.1"  }
    default { $McVersion = "1.21.4"; $Yarn = "1.21.4+build.8"; $Loader = "0.16.9"; $Fabric = "0.119.4+1.21.4" }
}
Write-Host "  Building for Minecraft $McVersion" -ForegroundColor Gray

# Write gradle.properties
$Props = @"
org.gradle.jvmargs=-Xmx2G
minecraft_version=$McVersion
yarn_mappings=$Yarn
loader_version=$Loader
fabric_version=$Fabric
"@
Set-Content -Path "$ModDir\gradle.properties" -Value $Props

# ── Build ─────────────────────────────────────────────────────
Write-Host ""
Write-Host "Compiling mod (first run downloads MC mappings, ~2 min)..." -ForegroundColor Cyan
Push-Location $ModDir
& $GradleExe build --no-daemon
$exitCode = $LASTEXITCODE
Pop-Location

if ($exitCode -ne 0) {
    Write-Host ""
    Write-Host "ERROR: Gradle build failed (exit code $exitCode)." -ForegroundColor Red
    Write-Host "Scroll up to see the full error." -ForegroundColor Yellow
    Read-Host "`nPress Enter to exit"
    exit 1
}

# ── Find JAR ──────────────────────────────────────────────────
$LibsDir = "$ModDir\build\libs"
$Jar = Get-ChildItem "$LibsDir\*.jar" -ErrorAction SilentlyContinue |
       Where-Object { $_.Name -notmatch "sources|javadoc" } |
       Select-Object -First 1

if (-not $Jar) {
    Write-Host "ERROR: JAR not found in $LibsDir" -ForegroundColor Red
    Read-Host "`nPress Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "Build successful! JAR: $($Jar.Name)" -ForegroundColor Green

# ── Find mods folder ──────────────────────────────────────────
Write-Host ""
Write-Host "Finding your Minecraft mods folder..." -ForegroundColor Cyan

$candidates = @(
    "$env:APPDATA\.minecraft\mods",
    "$env:APPDATA\.leaf-client\mods",
    "$env:APPDATA\.feather\mods"
)

$ModsDir = $null
foreach ($c in $candidates) {
    if (Test-Path $c) {
        $ModsDir = $c
        Write-Host "  Auto-detected: $ModsDir" -ForegroundColor Gray
        break
    }
}

if (-not $ModsDir) {
    Write-Host ""
    Write-Host "Could not auto-detect your mods folder." -ForegroundColor Yellow
    Write-Host "Open your Minecraft launcher -> Edit Profile -> Game Directory" -ForegroundColor Yellow
    Write-Host "then add \mods to the end of that path." -ForegroundColor Yellow
    Write-Host ""
    $ModsDir = Read-Host "Paste your mods folder path here"
    $ModsDir = $ModsDir.Trim('"').Trim("'").Trim()
}

# Check for version-specific subfolder
$versionModsDir = "$ModsDir\$McVersion"
if (Test-Path $versionModsDir) {
    $ModsDir = $versionModsDir
    Write-Host "  Using version subfolder: $ModsDir" -ForegroundColor Gray
}

# Remove old copies of this mod
Get-ChildItem "$ModsDir\leaf-titlescreen*.jar" -ErrorAction SilentlyContinue | ForEach-Object {
    Write-Host "  Removing old: $($_.Name)" -ForegroundColor Gray
    Remove-Item $_.FullName -Force
}

# Install
New-Item -ItemType Directory -Force -Path $ModsDir | Out-Null
$Dest = "$ModsDir\leaf-titlescreen-$McVersion.jar"
Copy-Item -Path $Jar.FullName -Destination $Dest -Force

Write-Host ""
Write-Host "================================" -ForegroundColor Green
Write-Host "  SUCCESS!" -ForegroundColor Green
Write-Host "================================" -ForegroundColor Green
Write-Host "Installed to:" -ForegroundColor Green
Write-Host "  $Dest" -ForegroundColor White
Write-Host ""
Write-Host "Now launch Minecraft with Fabric $McVersion." -ForegroundColor Cyan
Write-Host ""

} catch {
    # Catch-all so the window never silently closes
    Write-Host ""
    Write-Host "================================" -ForegroundColor Red
    Write-Host "  UNEXPECTED ERROR" -ForegroundColor Red
    Write-Host "================================" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    Write-Host $_.ScriptStackTrace -ForegroundColor DarkRed
    Write-Host ""
}

Read-Host "Press Enter to exit"
