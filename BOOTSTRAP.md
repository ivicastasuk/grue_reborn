# Build bootstrap - Minecraft 1.21.1

This project targets Minecraft **1.21.1 only** and is aligned with the official NeoForge 1.21.1 ModDevGradle MDK baseline.

Current development versions:

- Java 21
- Minecraft 1.21.1
- NeoForge 21.1.249
- ModDevGradle 2.0.146
- Gradle 9.2.1 wrapper distribution

The repository includes the Gradle Wrapper. Set your development environment to JDK 21, then run:

```bash
./gradlew build
./gradlew runClient
```

On Windows:

```bat
gradlew.bat build
gradlew.bat runClient
```
