# Practical Mod (超级实用模组)

[简体中文](README.md) | [English](README_EN.md)

Minecraft **1.20.1 / 1.20.4 / 1.21.1** · **Fabric** (Quilt compatible) · All-in-one client-side utility mod · Supports configuration via **Mod Menu**

A complete set of client-side utilities: survival automation + combat/movement enhancements + X-Ray + ore radar + minimap + waypoints. Everything runs on the client and works out of the box on vanilla servers or single-player worlds.

## Supported Minecraft Versions

| Minecraft | Loader | Build Artifact | Java |
| --- | --- | --- | --- |
| 1.20.1 | Fabric (Quilt compatible) | `practicalmod-1.0.1.jar` | 17+ |
| 1.20.4 | Fabric (Quilt compatible) | `practicalmod-1.20.4-1.0.1.jar` | 17+ |
| 1.21.1 | Fabric (Quilt compatible) | `practicalmod-1.21.1-1.0.1.jar` | 21+ |

All three versions share the same source tree (`src/main/java` in the root directory). Version differences are marked with `//#if MC >= ...` conditional compilation blocks and pruned at build time by `gradle/preprocess.gradle` for the target version. Quilt Loader can load the Fabric builds directly (requires Quilted Fabric API).

> Currently only Fabric builds are provided. Forge / NeoForge would require rewriting the platform layer and event system and are not supported yet.

## Features

### Automation
| Feature | Description |
| --- | --- |
| **Auto Replant** | Automatically plants seeds from your inventory after breaking a mature crop |
| **Right-Click Harvest** | Right-click a mature crop to harvest and replant it immediately; does not trigger while sneaking or holding bone meal |
| **Tree Felling (Vein Cut)** | Break a log while sneaking to fell the whole tree (can require nearby leaves to avoid felling wooden houses) |
| **Vein Mining** | Break an ore while sneaking to mine connected blocks of the same ore type (includes deepslate variants and Ancient Debris) |
| **Auto Tool Switch** | Automatically switches to the best tool in your hotbar when mining |
| **Auto Eat** | Automatically eats the best food in your hotbar when hunger drops below a threshold, then switches back |
| **Item Magnet** | Pulls nearby dropped items toward you (range is configurable) |
| **Auto Fishing** | Reels in and recasts automatically when the bobber gets a bite |
| **Auto Respawn** | Respawns immediately after death without clicking any button |
| **Inventory / Container Sort** | Press `R` to sort the main inventory; press `R` inside chest, barrel, shulker box, or dispenser screens to sort the container |

### Combat and Movement
| Feature | Description |
| --- | --- |
| **Kill Aura** | Automatically attacks entities within range; range, target type (players/mobs), and attack interval are configurable |
| **No Fall Damage** | Grants immunity to fall damage |
| **Auto Jump** | Automatically jumps over obstacles while moving (auto parkour) |
| **Auto Sprint** | Automatically sprints while moving |
| **Speed Boost** | Increases movement speed (multiplier is configurable) |
| **Extended Reach** | Extends block and entity interaction reach (configurable) |
| **X-Ray** | Hides normal blocks and shows only ores/containers/fluids; faces of visible blocks are still drawn next to hidden ones, so ores no longer disappear underground; chunks rebuild automatically after toggling |

### Visuals and HUD
| Feature | Description |
| --- | --- |
| **Fullbright Night Vision** | Press `G` to toggle; boosts gamma to maximum and restores it automatically on exit |
| **Zoom** | Hold `C` to zoom (zoom factor is configurable) |
| **Info HUD** | Top-left readout of coordinates, facing direction, light level, game time, real-world time, FPS, and last death location |
| **Ore Radar** | Shows nearby ore types and counts on the HUD (scan range is configurable) |
| **Minimap** | Top-right minimap with configurable size and zoom (1–4 blocks per pixel). Follows the surface heightmap with elevation shading by default; turn "Follow Surface" off to scan a fixed Y layer (-64 to 256) where ores are highlighted in distinct colors. Also shows waypoint markers and a player facing arrow with a north label |
| **Waypoints** | Press `J` to save coordinates; HUD shows direction and distance, and waypoints in the same dimension are marked on the minimap |
| **Durability Warning** | Action-bar warning and sound alert when the held tool's durability gets low |
| **Chat Timestamps** | Prepends real-world time to every chat message |
| **Custom Game Time** | Locks the client-side time of day in single-player (sunrise / noon / sunset) |

## Default Keybinds

| Key | Function |
| --- | --- |
| `R` | Sort inventory / open container |
| `G` | Toggle night vision |
| `C` | Hold to zoom |
| `K` | Open settings screen |
| `X` | Toggle X-Ray |
| `V` | Toggle kill aura |
| `M` | Toggle item magnet |
| `F` | Toggle auto-fishing |
| `J` | Add waypoint |

All keys can be changed under Options → Controls → Key Binds → Practical Mod category.

## Dependencies

- Minecraft **1.20.1 / 1.20.4 / 1.21.1** (Fabric)
- Fabric Loader **≥ 0.15.0**
- Fabric API: `0.92.13+1.20.1` for 1.20.1; `0.97.3+1.20.4` for 1.20.4; `0.116.19+1.21.1` for 1.21.1
- Java: **17+** for 1.20.x; **21+** for 1.21.1
- Mod Menu (optional; adds a "Configure" button in the mod list): `7.2.2` for 1.20.1; `9.2.0` for 1.20.4; `11.0.5` for 1.21.1

## Download

Download the jar for your Minecraft version from the [Releases](https://github.com/yangchen-kuang/practicalmod/releases) page.

## Installation

1. Install Fabric Loader and Fabric API for your Minecraft version.
2. Place the matching jar into `.minecraft/mods/`:
   - 1.20.1 → `practicalmod-1.0.1.jar`
   - 1.20.4 → `practicalmod-1.20.4-1.0.1.jar`
   - 1.21.1 → `practicalmod-1.21.1-1.0.1.jar`
3. Installing Mod Menu is recommended so you can configure the mod directly from the mod list after launch.

Build outputs are located in `build/libs/` (1.20.1), `versions/1.20.4/build/libs/`, and `versions/1.21.1/build/libs/`.

## Configuration

- GUI: Mod Menu → Practical Mod → Configure, or press `K` in-game.
- Config file: `config/practicalmod.json` (generated on first launch and saved immediately whenever a setting changes).
- Death locations: `config/practicalmod_death.json`.

The settings screen has four tabs:
- **Automation**: Replanting, harvesting, tree felling, vein mining, tool switching, auto-eat, item magnet, auto-fishing, auto-respawn, and their sliders
- **Combat & Movement**: Kill aura, no fall damage, auto-jump, auto-sprint, speed boost, interaction reach, X-Ray and its target blocks
- **Visuals & Radar**: Night vision, zoom, HUD sub-options, ore radar, minimap (enable, size, zoom, follow surface, Y layer, waypoint markers, facing arrow), chat timestamps, custom time of day
- **Keys & Info**: Keybind and feature reference, plus buttons to clear waypoints or death locations

## Building from Source

The root directory is the 1.20.1 project; `versions/1.20.4` and `versions/1.21.1` are subprojects for the other two versions.

```bash
# 1.20.1 (JDK 17)
gradlew.bat build

# 1.20.4 (JDK 17)
gradlew.bat -p versions/1.20.4 build

# 1.21.1 (JDK 21)
gradlew.bat -p versions/1.21.1 build
```

On Linux / macOS, replace `gradlew.bat` with `./gradlew`.

Artifacts:
- `build/libs/practicalmod-1.0.1.jar`
- `versions/1.20.4/build/libs/practicalmod-1.20.4-1.0.1.jar`
- `versions/1.21.1/build/libs/practicalmod-1.21.1-1.0.1.jar`

To run a development client, use `gradlew.bat runClient` (use JDK 21 for 1.21.1).
The first build requires an internet connection to download Minecraft, Yarn mappings, Fabric API, and Mod Menu dependencies.

### Version Preprocessing

Source files can use conditional blocks:

```java
//#if MC >= 1.20.5
// code for 1.20.5+
//#else
// code for older versions
//#endif
```

`gradle/preprocess.gradle` prunes blocks according to `minecraft_version` at build time. JSON resources (such as `practicalmod.mixins.json`) are supported too. Supported operators: `>=`, `<=`, `>`, `<`, `==`.

Version-specific API differences currently handled:
- `Screen.renderBackground`: 4-argument overload on 1.20.2+
- `FoodComponent`: moved to `net.minecraft.component.type` on 1.20.5+; read via `DataComponentTypes.FOOD`
- `ItemStack` NBT: `getComponents()` replaces `getNbt()` on 1.20.5+
- `FishingBobberEntity.getPlayerOwner()`: replaces `getOwner()` on 1.21+
- `HudRenderCallback.onHudRender`: second parameter is `RenderTickCounter` on 1.21+
- Interaction reach: uses `PlayerEntity.getBlockInteractionRange()` / `getEntityInteractionRange()` on 1.20.5+ (`ReachMixin` is only used for 1.20.1 / 1.20.4)

## Implementation Notes (for Secondary Development)

- Entry points: `PracticalModClient` (`client` entrypoint); `ModMenuIntegration` (`modmenu` entrypoint, loaded only when Mod Menu is present).
- Mixins (`practicalmod.mixins.json`):
  - `ClientPlayerInteractionManagerMixin`: intercepts block breaking, right-click harvesting, and suppresses cancellation of vein-mining breaks
  - `ReachMixin`: extends interaction reach
  - `AbstractBlockStateMixin`: hides non-target blocks for X-Ray
  - `BlockMixin`: forces faces of visible blocks to be drawn when the adjacent block is hidden by X-Ray (fixes ore faces being culled underground)
  - `LivingEntityMixin`: cancels fall damage
  - `PlayerEntityMixin`: movement speed boost
  - `ClientPlayerEntityMixin`: auto-jump and auto-sprint
  - `ChatHudMixin`: chat timestamps
  - `HandledScreenMixin`: container sort key handling
  - `GameRendererMixin`: zoom FOV multiplier
  - `SimpleOptionAccessor`: bypasses the vanilla gamma 0–1 limit
- X-Ray is implemented by returning `INVISIBLE` from `getRenderType()`, combined with a `Block.shouldDrawSide` hook so that visible blocks keep their faces next to hidden ones; it calls `WorldRenderer.reload()` when toggled to rebuild chunks.
- Minimap (`MapFeatures`): colors a grid of blocks from the surface heightmap (`getTopY(...) - 1`, since `getTopY` returns the air block above the surface) with elevation shading, or from a fixed Y layer when "Follow Surface" is off (ores get distinct highlight colors). Results are cached and refreshed every 10 ticks or when the player moves at least 2 blocks; the player marker shows facing direction and waypoints in the same dimension are drawn as markers.
- Sorting algorithm: treats item reordering as a permutation, resolves each cycle with `SWAP` clicks using one hotbar slot as temporary buffer, without merging stacks, then restores all slots.
- Vein mining / tree felling: calls `updateBlockBreakingProgress` every tick to simulate holding the attack button, working with survival/creative rules and server checks.
- Auto-replant: when seeds are only in the main inventory, they are temporarily swapped into the current hotbar slot with `SWAP` and swapped back after planting.

## Notes

- This is a client-side utility mod. Some servers may forbid X-Ray, kill aura, speed boosts, etc.; please follow the rules of the server you play on.
- Tree felling and vein mining require **sneaking** by default; disable the "Require Sneaking" option in settings if you prefer not to sneak.
- Toggling X-Ray may take 1–2 seconds to rebuild chunks before fully taking effect.
- Ore radar and the minimap scan blocks periodically and may slightly affect FPS in large worlds; you can turn them off, reduce the scan range, or raise the minimap zoom.
- The minimap's default X key for X-Ray conflicts with vanilla's creative-mode "Load Toolbar Activator" keybind; if pressing `X` in creative mode opens the hotbar save/load prompt instead of toggling X-Ray, rebind either key under Options → Controls → Key Binds.
- The mod icon (`assets/practicalmod/icon.png`, 128×128 pixel art) is bundled inside every jar.
- Custom game time and auto-respawn work best in single-player; in multiplayer, server behavior prevails.

## License

MIT
