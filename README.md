# District Client (Minecraft 26.2, Fabric)

PvP quality-of-life client. No cheats: no reach, aim assist, auto-click, x-ray or hitbox changes.

## Build
Needs JDK 25.
- Windows: `gradlew.bat build`
- macOS / Linux: `chmod +x gradlew && ./gradlew build`
- No Java setup: push this folder to GitHub; the included workflow builds it (Actions > Artifacts).

The mod is `build/libs/district-client-1.0.0.jar` (not the `-sources` one).

## Install
Install Fabric Loader for 26.2, then put the jar and Fabric API in `.minecraft/mods`.

## Controls
- Right Shift: Client Mods menu (toggles, FPS Boost, Move HUD)
- C (hold): zoom

## More FPS
Add Sodium and Lithium (26.2 versions) to the mods folder. They do far more than settings can.
