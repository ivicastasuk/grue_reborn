$ErrorActionPreference = 'Stop'

$gradleVersion = '9.2.1'
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$toolsDir = Join-Path $projectRoot '.build-tools'
$gradleZip = Join-Path $toolsDir "gradle-$gradleVersion-bin.zip"
$gradleHome = Join-Path $toolsDir "gradle-$gradleVersion"
$gradleBat = Join-Path $gradleHome 'bin\gradle.bat'
$distributionUrl = "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip"

Write-Host 'Grue Reborn build helper' -ForegroundColor Cyan
Write-Host 'Target: Minecraft 1.21.1 / NeoForge 21.1.249 / Java 21'

$javaVersionOutput = cmd /c "java -version 2>&1" | Out-String

if ($LASTEXITCODE -ne 0) {
    throw 'Java was not found. Install Java 21 JDK and make sure java.exe is available on PATH.'
}

if ($javaVersionOutput -notmatch 'version "21(?:\.|\")') {
    throw "Java 21 is required. Detected version:`n$javaVersionOutput"
}

Write-Host 'Java 21 detected.' -ForegroundColor Green

New-Item -ItemType Directory -Force -Path $toolsDir | Out-Null

if (-not (Test-Path $gradleBat)) {
    if (-not (Test-Path $gradleZip)) {
        Write-Host "Downloading Gradle $gradleVersion..." -ForegroundColor Cyan
        Invoke-WebRequest -Uri $distributionUrl -OutFile $gradleZip -UseBasicParsing
    }

    Write-Host 'Extracting Gradle...' -ForegroundColor Cyan

    if (Test-Path $gradleHome) {
        Remove-Item -Recurse -Force $gradleHome
    }

    Expand-Archive -Path $gradleZip -DestinationPath $toolsDir -Force
}

if (-not (Test-Path $gradleBat)) {
    throw "Gradle executable was not found: $gradleBat"
}

Push-Location $projectRoot

try {
    Write-Host 'Running clean build...' -ForegroundColor Cyan

    & $gradleBat --no-daemon clean build

    if ($LASTEXITCODE -ne 0) {
        throw "Gradle build failed with exit code $LASTEXITCODE."
    }

    $libsDir = Join-Path $projectRoot 'build\libs'

    if (-not (Test-Path $libsDir)) {
        throw 'Gradle reported success, but build\libs was not created.'
    }

    $jar = Get-ChildItem -Path $libsDir -Filter '*.jar' -File |
        Where-Object { $_.Name -notmatch '(sources|javadoc)' } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1

    if (-not $jar) {
        throw 'Gradle reported success, but no mod JAR was found in build\libs.'
    }

    $distDir = Join-Path $projectRoot 'dist'
    New-Item -ItemType Directory -Force -Path $distDir | Out-Null

    $modVersion = (Select-String -LiteralPath (Join-Path $projectRoot 'gradle.properties') -Pattern '^mod_version=(.+)$').Matches.Groups[1].Value.Trim()
    $minecraftVersion = (Select-String -LiteralPath (Join-Path $projectRoot 'gradle.properties') -Pattern '^minecraft_version=(.+)$').Matches.Groups[1].Value.Trim()
    $target = Join-Path $distDir "grue-reborn-$modVersion-mc$minecraftVersion.jar"
    Copy-Item -Path $jar.FullName -Destination $target -Force

    Write-Host ''
    Write-Host 'Build successful.' -ForegroundColor Green
    Write-Host "JAR: $target" -ForegroundColor Green
}
finally {
    Pop-Location
}
