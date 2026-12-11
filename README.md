# МОР (Mor)

Relationship-driven horror companion mod for Minecraft 1.20.1 Forge.

## Target
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17

## Current prototype
- Server-side registered companion entity.
- First interaction binds the companion to the player.
- Right-clicking again raises trust slightly and displays its current range.
- Hitting the companion lowers trust; very low trust temporarily suspends following.
- Owner UUID, trust and temporary departure timer are saved in entity NBT.
- `/mor summon` creates a companion; `/mor help` shows the command.
- Basic placeholder appearance currently reuses the vanilla zombie renderer.

## Build
Run `gradle build` with Java 17. The output JAR is in `build/libs/`.
GitHub Actions builds on pushes and pull requests and uploads the JAR as a workflow artifact.

## Important prototype limits
This is an early gameplay foundation, not the finished horror experience. The V relationship screen, C radial command menu, custom Steve-like model/skin, richer dialogue, multiplayer relationship rules for shared companions, stalking appearances and chase events are not implemented yet. They are intentionally staged after the first compile-and-test pass.
