# Building Grue Reborn for Minecraft 1.21.1

Requirements:

- Windows 10/11
- Java 21 JDK on `PATH`
- Internet access on the first build so Gradle, NeoForge and Minecraft development dependencies can be downloaded

## One-click Windows build

Run:

```text
build-windows.bat
```

The helper downloads Gradle 9.2.1 into the local `.build-tools` directory, executes a clean NeoForge build and copies the resulting mod to:

```text
dist/grue-reborn-<mod_version>-mc<minecraft_version>.jar
```

The file name uses the versions in `gradle.properties`. The first build downloads the NeoForge/Minecraft dependency chain and will therefore require network access. Later builds reuse Gradle's local cache.

## Manual build

Use the included Gradle Wrapper with JDK 21:

```sh
./gradlew build
```

On Windows, run `gradlew.bat build`. The Gradle output JAR is produced under `build/libs/`.

## GitHub Actions

The build workflow runs on pushes and pull requests and can also be started manually. Download the NeoForge JAR from the run's **Artifacts** section.
