# Nightmare GothamChess (Fabric, Minecraft 1.21.11)

Unofficial fan-parody horror mod for machinima. Original placeholder art and synthetic sounds.

**Status:** not compiled or tested in game. Class and method names were checked by hand and
script against the 1.21.11 Yarn mappings and Fabric API source. If the build reports errors,
send the full log.

## Build
1. Install JDK 21 and set JAVA_HOME to it.
2. In this folder run `./gradlew build` (Windows: `gradlew.bat build`). The first run downloads a lot.
3. The mod is `build/libs/nightmare_chess-1.0.0.jar` (not the `-sources` jar).

Test with `./gradlew runClient` (open to LAN with cheats on to use the commands).
If a dependency version is not found, copy the current 1.21.11 values from
https://fabricmc.net/develop into `gradle.properties`.

## Install
Put the jar and Fabric API into `mods/` on the server **and on every client**, including camera accounts.

## Use
- `/morph_gotham <player>` and `/unmorph_gotham [player]` (OP level 2).
- Morphing saves hotbar slots 1-7 and unmorphing restores them. The morph survives relog, restart and death.

| Slot | Item | Use |
|---|---|---|
| 1 | The Rook | Right-click drops a rook on the targeted block (32 blocks). Sneak to throw. No damage. |
| 2 | Knight's Blink | Straight dash up to 12 blocks. Sneak for an L (8 + 4). Silent, stops at walls. |
| 3 | Jumpscare Scream | Lunge, scream, 3 s of Blindness/Darkness/Slowness within 8 blocks (spectators skipped). |
| 4-6 | Soundboard | THE ROOK, BLUNDER, CHECKMATE, all with cave echo, 40 block range. |
| 7 | Chess Trap Block | Locks non-morphed players for 4 s. Step off before it can trigger again. |

## Your sound files
Overwrite the placeholders in `src/main/resources/assets/nightmare_chess/sounds/`:
`the_rook.ogg`, `blunder.ogg`, `checkmate.ogg`, `scream.ogg`, `trap_alarm.ogg`.

They must be **mono** OGG Vorbis (stereo files do not fade with distance):

    ffmpeg -i input.mp3 -ac 1 -c:a libvorbis the_rook.ogg

Use your own voice or audio you have permission for, not ripped or AI-cloned voice of a real person.

## Textures
All in `src/main/resources/assets/nightmare_chess/textures/`:

| File | Size | Notes |
|---|---|---|
| `entity/nightmare_levy.png` | 512x512 | 4x scale of a 128x128 UV layout (see `getTexturedModelData`) |
| `entity/nightmare_levy_glow.png` | 512x512 | Only opaque pixels glow (the lenses) |
| `entity/nightmare_arms.png` | 64x64 | First-person arms, player skin layout |
| `item/*.png` | 16x16 | Ability icons |
| `block/chess_trap_block.png` | 16x16 | Trap |

The 3D rook is `models/item/the_rook_item.json` and uses the vanilla stone texture.

## Filming notes
- The nametag is hidden, but the name still shows in the Tab list, chat, join messages and command suggestions. Press F1 while recording.
- The model is about 2.5 blocks tall; the hitbox stays player-sized, so it can clip through 2-block doorways.
- While morphed, armor and held items are not drawn.
- Cameras that use the normal player renderer should show the morph. SecurityCraft has not been tested.
- Shader packs may change how strongly the glasses glow.

## Design note
There is no separate `NightmareLevyEntity`: the player stays a real player, and the client swaps the
renderer (`NightmareLevyRenderer` + `NightmareLevyModel`). Animations use native Fabric models, no GeckoLib.
