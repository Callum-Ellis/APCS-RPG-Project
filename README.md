# 2D RPG Starter

A top-down Java project for jMonkeyEngine. Explore the woodland room with the arrow keys or WASD. Water, trees, and stone block movement. Press Esc to close the window.

## Run it

Use JDK 21 or newer. Open the folder as a Gradle project and run the Gradle `run` task, or run the wrapper from a terminal in this folder. The first run needs internet access for Gradle and the engine dependencies.

- macOS and Linux: `./gradlew run`
- Windows PowerShell: `.\gradlew.bat run`

The Gradle task supplies the first-thread JVM flag needed on macOS.

## Start building

- Edit `src/main/resources/maps/woodland.txt` to reshape the room. Keep each row the same width and place exactly one `S` where the player should start.
- Replace the placeholder PNGs under `src/main/resources/art/` using the same filenames. Put 16 × 16 tile PNGs in `tiles/` and 16 × 24 player PNGs with transparent backgrounds in `hero/`. Player frame 0 is idle and frames 1 and 2 alternate on steps.
- `Main.java` draws the map and handles input. `TileMap.java` holds the tile types and collision rules. `Walker.java` handles movement and animation timing.

| Symbol | Tile | Walkable |
| --- | --- | --- |
| `g` | Grass | Yes |
| `*` | Flowers | Yes |
| `.` | Trail | Yes |
| `S` | Player start on trail | Yes |
| `T` | Trees | No |
| `~` | Water | No |
| `#` | Stone | No |
