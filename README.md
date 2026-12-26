# ASTRO CLIENT — Minecraft Java 1.21.11 / Fabric

This is the renamed Fabric project supplied by the user, prepared as a clean client-mod starter.

## Build on Windows 11
1. Install a 64-bit JDK 21.
2. Extract this ZIP to a normal folder (not inside `.minecraft`).
3. Open PowerShell in the extracted folder.
4. Run: `.\gradlew.bat build`
5. The remapped mod JAR should be in `build\libs`.

The first build needs internet access to download Gradle, Minecraft and Fabric dependencies.

## Current state
This is a clean, minimal Fabric client entrypoint, not a finished cheat client. It does not yet implement Fly, Speed, X-Ray, Night Vision, No Fall Damage, Fullbright, Auto Sprint, Freecam, Creative controls, command panel or KillAura. Those features need separate implementation and testing against the exact 1.21.11 mappings and APIs.

## Multiplayer note
Client-side code cannot grant operator permissions or change a server's game mode. Creative mode and commands require the appropriate permissions. This starter is intended for single-player or servers where the relevant modifications are permitted.
