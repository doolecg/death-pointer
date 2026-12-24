# Death Pointer

When you die, a small skull appears on your screen over the place it happened, with the distance to it. Follow it back to your items. It goes away when you get there.

- A skull on the HUD over the spot where you died, visible through walls and terrain. Hidden with F1.
- The distance in blocks underneath, e.g. `41m`.
- If the spot is beside or behind you, the skull slides to the edge of the screen on the side you need to turn to.
- The coordinates are also written in your own chat. Nobody else sees them.
- Goes away when you get within 5 blocks, or moves when you die again somewhere else. For the first 3 seconds after a death it stays, however close you are.
- Hidden while you are in a different dimension, and back when you return.
- Works on any server, and in singleplayer. Client-side only: no other mods needed, nothing needed on the server.

This source builds the NeoForge and Fabric jars for Minecraft 26.4.1.

## Good to know

- Only the latest death is kept.
- The spot is kept in memory. It is gone when you leave the server or close the game.
- It shows where you died. It cannot know whether your items are still there.

## Config

Edit `config/deathpointer.json`, then restart the game. A value the mod cannot use is ignored and the default is used instead.

| Option | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Master switch. |
| `chatMessage` | `true` | Write the coordinates in your chat when you die. |
| `showDistance` | `true` | Show the distance under the skull. |
| `color` | `"FF5555"` | Colour of the skull (RRGGBB). |
| `clearDistance` | `5` | How close, in blocks (1 to 64), you must get for the skull to go away. |
| `expireMinutes` | `0` | Remove the skull after this many minutes (up to 1440). `0` keeps it until you reach it. |

## Building

Needs JDK 25. The Minecraft and NeoForge versions are set in `gradle.properties`.

    ./gradlew build
    ./gradlew -p ports/26.4.1-fabric build

The first command builds the NeoForge jar into `build/libs`, the second the Fabric jar into `ports/26.4.1-fabric/build/libs`. Both use the code in `src/main`.
