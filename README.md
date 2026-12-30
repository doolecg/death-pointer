<h1 align="center"><a href="https://www.curseforge.com/minecraft/mc-mods/death-pointer"><img src="media/banner.png" alt="Death Pointer"></a></h1>

<p align="center">A skull on your screen marks the spot where you died, so you can get your items back.</p>

<p align="center">
<a href="https://www.curseforge.com/minecraft/mc-mods/death-pointer"><img src="https://img.shields.io/curseforge/dt/1850101?style=flat-square&label=downloads&labelColor=0f1113&color=FF5555" alt="Downloads on CurseForge"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/death-pointer/files"><img src="https://img.shields.io/badge/Minecraft-26.4.1-FF5555?style=flat-square&labelColor=0f1113" alt="Minecraft 26.4.1"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/licence-MIT-FF5555?style=flat-square&labelColor=0f1113" alt="MIT licence"></a>
<a href="https://discord.gg/2vVK69Byt2"><img src="https://img.shields.io/badge/Discord-join-FF5555?style=flat-square&labelColor=0f1113" alt="Join the Discord"></a>
</p>

## What you get

- A skull over the spot, visible through walls and terrain, with the distance in blocks underneath.
- It works on any server, and in singleplayer.
- It goes away when you get within 5 blocks, or moves if you die again somewhere else. For the first 3 seconds after a death it stays, however close you are.
- It hides while you are in another dimension, and with F1.

<table>
<tr>
<td width="50%"><img src="media/edge.png" alt="The skull at the edge of the screen"></td>
<td width="50%"><img src="media/chat.png" alt="Coordinates in chat"></td>
</tr>
<tr>
<td>Spot behind you? The skull slides to the side you need to turn to.</td>
<td>The coordinates go in your own chat. Nobody else sees them.</td>
</tr>
</table>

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

## Download

Get it from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/death-pointer/files). It is client-side only: put it in your own `mods` folder. No other mods are needed.

| Minecraft | Fabric | NeoForge | Forge |
| --- | :---: | :---: | :---: |
| 26.4.1 | Yes | Yes | |
| 26.4 | Yes | Yes | |
| 26.3 | Yes | Yes | Yes |
| 26.2 | Yes | Yes | Yes |
| 26.1.2 | Yes | Yes | Yes |
| 1.21.1 | Yes | Yes | Yes |

This repository holds the source of the 26.4.1 jars, version 1.0.0.

## Building

Needs JDK 25. The Minecraft and NeoForge versions are set in `gradle.properties`.

    ./gradlew build
    ./gradlew -p ports/26.4.1-fabric build

The first command builds the NeoForge jar into `build/libs`, the second the Fabric jar into `ports/26.4.1-fabric/build/libs`. Both use the code in `src/main`.

## Licence

[MIT](LICENSE). Use it in any modpack.
