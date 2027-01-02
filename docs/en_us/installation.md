# Installation

Downloads are available in [Release (stable)](https://github.com/TreeOfSelf/CarpetSkyAdditions-Reborn/releases) and in [Actions (dev)](https://github.com/TreeOfSelf/CarpetSkyAdditions-Reborn/actions/workflows/gradle.yml).


## Additional Datapacks

If you want a harder challenge, enable the datapack `"carpetskyadditions/skyblock_acacia"` to start with an Acacia
tree instead of an Oak tree.

If you want an even harder challenge, enable the datapack `"carpetskyadditions/skyblock_no_tree"` to start with only
a platform without any tree.

`skyblock_acacia` and `skyblock_no_tree` must be placed above `skyblock` in the datapack list, and they cannot be used at the same time.

The datapack `"carpetskyadditions/skyblock_mmh"` adds More Mob Heads (Vanilla Tweaks) and can be enabled together with any of the other datapacks, in any order.

## Singleplayer

- Install [Fabric](https://fabricmc.net/use/installer/)
- Download [fabric-api](https://www.curseforge.com/minecraft/mc-mods/fabric-api/files),
  [fabric-carpet](https://www.curseforge.com/minecraft/mc-mods/carpet/files),
  [cloth-config](https://www.curseforge.com/minecraft/mc-mods/cloth-config/files), and Carpet Sky Additions
- Place downloaded mods into `<minecraft-directory>/mods/`
- Start Minecraft and `Create New World`
- Set Allow Cheats to `ON` so you will be able to enable/disable mod features
- Enable the Datapack `carpetskyadditions/skyblock`
- Optionally enable the Datapack `carpetskyadditions/skyblock_acacia` for an Acacia Tree start, or `carpetskyadditions/skyblock_no_tree` for a start without a tree (only one of them), placed above `carpetskyadditions/skyblock` (or check out any of the other datapacks)
- Choose `World Type: SkyBlock`
- Create the World

## Multiplayer

The mod is only required server-side.

- Create a [Fabric Server](https://fabricmc.net/use/server/)
- Download [fabric-api](https://www.curseforge.com/minecraft/mc-mods/fabric-api/files),
  [fabric-carpet](https://www.curseforge.com/minecraft/mc-mods/carpet/files),
  [cloth-config](https://www.curseforge.com/minecraft/mc-mods/cloth-config/files), and Carpet Sky Additions
- Place downloaded mods into `<server-directory>/mods/`
- Start the server to generate a template `server.properties` and `eula.txt` file
- Agree to the EULA
- Open `server.properties`
- Change `level-type=minecraft\:normal` to `level-type=carpetskyadditions\:skyblock`
- Move `carpetskyadditions\:skyblock` from `initial-disabled-packs` to `initial-enabled-packs`
- Optionally move `carpetskyadditions\:skyblock_acacia` (for an Acacia Tree start) or `carpetskyadditions\:skyblock_no_tree` (for a start without a tree), or any other additional packs, from `initial-disabled-packs` to `initial-enabled-packs`. List `carpetskyadditions\:skyblock` before the variant in `initial-enabled-packs`
- Start the server

## Configuration

The mod has a config file: `carpetskyadditions.toml`

### `defaultToSkyBlockWorld`

*Defaults to false*

When `true`, the `SkyBlock` world type is selected by default when creating a new world.

---

### `enableDatapackByDefault`

*Defaults to false*

When `true`, the `skyblock` datapack is enabled by default when creating a new world.

---

### `enableMoreMobHeadsByDefault`

*Defaults to false*

When `true`, the `skyblock_mmh` datapack is enabled by default when creating a new world. Works with or without the `skyblock` datapack.

---

### `initialTreeType`

*Defaults to OAK*

When set to `ACACIA`, the `skyblock_acacia` datapack is also enabled by default when creating a new world.
When set to `NO_TREE`, the `skyblock_no_tree` datapack is enabled in the same way.

Only takes effect when `enableDatapackByDefault` is `true`

---

### `autoEnableDefaultSettings`

*Defaults to true*

When `true`, the default SkyBlock settings are enabled when first starting a world with `SkyBlock` generation.
Other worlds are left alone: no `carpetskyadditions.conf` is written for them, and every rule keeps its Carpet default (off).
Changes made in an existing world are kept. When an update adds new SkyBlock settings, they are turned on once the next time the world starts. Turning them off again sticks.
The world's `carpetskyadditions_known_settings.txt` lists the settings it was already given.
