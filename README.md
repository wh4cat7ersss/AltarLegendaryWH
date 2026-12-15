# AltarLegendaryWH

![AltarLegendaryWH icon](src/main/resources/icon.png)

AltarLegendaryWH by **WHersss** adds 21 legendary weapons, customizable altars, copper equipment and crafting materials to Minecraft SMP servers. [Player guide and Modrinth description](MODRINTH.md)

## Installation

1. Download the universal JAR and resource pack ZIP from [GitHub Releases](https://github.com/wh4cat7ersss/AltarLegendaryWH/releases/latest).
2. Put one JAR in the server’s `plugins` directory. When upgrading, keep `plugins/AltarLegendaryWH/data/altars.yml` and replace the previous JAR.
3. Enable the ZIP in the client or set the server’s `resource-pack` URL and `resource-pack-sha1` to the values for this release. The pack includes legacy CustomModelData overrides and modern item definitions.
4. Set `lang: en_US` or `lang: ru_RU` in the plugin’s `config.yml`. Run `/al reload` after changing settings.

Tested servers include Paper 1.21.11 and Purpur 1.21.11, 26.1.2, 26.2 and 26.3. Use Java 21 for Minecraft 1.21.11 and Java 25 for 26.x.

Nuke Remote clears a sphere with the radius set by `nuke-remote.radius` in `weapons.yml`. By default it scans up to 32,768 positions per tick and checks a 12 ms time budget between batches. Tune `nuke-remote.blocks-per-tick` and `nuke-remote.millis-per-tick` for your server. Setting the block budget to `0` clears the entire sphere in a single tick, which can pause the server during a large strike.

## Altar recipes

Use `/al altar load echo` for a ready-made altar. Other built-in presets are `wand_of_illusion`, `eclipse`, `striker` and `nuke_remote`. Each configured altar shows its ingredients above the pedestal.

For a custom altar, use `/al altar create`, hold the reward and run `/al altar set item <id>`. Then hold each ingredient stack and use `/al altar set recipe <id>`. Setting a new reward clears the previous ingredients. Players right-click the altar with the ingredients in their inventory.

## Quick Start

- `/al show` — open the legendary item menu.
- `/al give <id> <player> [kills]` — give an item to a player.
- `/al cooldown reset <player>` — reset a player's ability cooldowns.
- `/al reload` — reload plugin settings, language files and recipes.
- `/fl add <player>` — add a friend who will not be affected by friendly abilities.
- `/fl remove <player>` — remove a friend.
- `/fl list` — display the friend list.

Administrative commands require the `altarlegendary.admin` permission, which is granted to server operators by default.

## Item IDs

| Category | IDs for `/al give` |
| --- | --- |
| Weapons | `boneblade`, `bloodlust`, `nightpiercer`, `vulcan`, `pale_gun`, `frost_scythe`, `pure_blade`, `knightfall`, `shadow_blade`, `hyperion`, `wither_blade`, `earth_gauntlet`, `cutlass`, `windweaver`, `paladins_battle_axe`, `crazyslots`, `wand_of_illusion`, `echo`, `eclipse`, `striker`, `nuke_remote` |
| Materials | `warden_heart`, `vulcan_skull`, `weapons_handle`, `illusion_core`, `copper_pickaxe`, `vampire_shard`, `pale_shard`, `hyperion_shard` |
| Copper armor | `copper_helmet`, `copper_chestplate`, `copper_leggings`, `copper_boots` |

For `bloodlust` and `knightfall`, the fourth argument sets the initial kill count. Example: `/al give bloodlust Steve 5`.

## Weapons

The main controls are swap-hand, Shift + swap-hand, right-click, and Shift + right-click. The exact controls and ability descriptions are always shown in each item's lore.

| Weapon | Main mechanics |
| --- | --- |
| Bone Blade | Directional dash and a stunning bone cage |
| Bloodlust | Infection, blood trail, and hook; new passives unlock through kills |
| Night Piercer | Crimson bite and transformation into a swarm of bats |
| Vulcan Crossbow | Explosive magma shot and arrow volley |
| Pale Weapon | Explosive projectile and pale roots |
| Frost Scythe | Controllable scythe throw and ice command |
| Pure Blade | Soul shadow and spinning slash |
| Knightfall | Cloak, hook, passives, and hammer throw unlocked through kills |
| Shadow Blade | Shadow leap, three daggers, and a passive backstab |
| Hyperion | Scorching blade and holy spear |
| Wither Blade | Three jump charges and release of accumulated wither energy |
| Earth Gauntlet | Meteor strike and a pulling mudslide |
| Cutlass | Rapid slash sequence and parry stance |

## Copper Armor

- The helmet grants infinite Water Breathing while underwater. Holding Shift for nine seconds activates Copper Vision, making other players glow only for the wearer. It uses Paper's per-viewer API and does not enable global glowing.
- The chestplate grants infinite Resistance, protects against lightning, and creates a lightning ring after a configurable number of hits.
- The leggings cancel fall damage and create a shockwave whose power depends on fall height.
- The boots grant infinite Fire Resistance and Speed, with a separate boosted speed level on copper blocks.

Armor effects are tracked by their source. Removing an armor piece only removes effects applied by this plugin. Infinite effects from commands, beacons, or other plugins are preserved.

## Configuration

`config.yml` controls the language, global restrictions, damage, durations, radii, charges, and weapon cooldowns.

Important settings:

- `lang`: `ru_RU` or `en_US`.
- `limits.enabled`: enables item-count restrictions.
- `limits.max-legendary-weapons`: maximum number of legendary weapons in an inventory.
- `limits.max-copper-armor`: maximum number of copper armor pieces equipped at once.
- `bone-blade`, `bloodlust`, `nightpiercer`, `vulcan_crossbow`, `pale-gun`, `frost-scythe`, `pure-blade`, `knightfall`, `shadow-blade`, `hyperion`, `wither-blade`, `earth-gauntlet`, and `cutlass` configure their respective abilities.

`items.yml` controls Warden Heart drops, material recipes, and every copper armor setting. The plugin adds missing settings in `items.yml`, `weapons.yml` and `models.yml` on startup and `/al reload`. Existing custom values and lists are preserved.

In `weapons.yml`, `eclipse.stars.damage` is the damage per star in health points. The defaults are 2 points per star, 6 stars per cast and a 2.5-block impact radius. Adjust `eclipse.stars.count` and `eclipse.stars.radius` to change the volley.

## BLOCK and BLOCK_CRUMBLE Particles

Bukkit provides a special vanilla directional mode when `count` is set to `0`: `offsetX`, `offsetY`, and `offsetZ` become the direction of a single particle, while `extra` controls its speed. Bloodlust and Earth Gauntlet use this mode for their impact debris.

After spawning, a regular `BLOCK` particle is still affected by client-side gravity, which the server cannot disable. Continuously rendered straight lines therefore use short-lived `BLOCK_CRUMBLE` particles with zero initial speed. This reduces the falling trail while preserving the block texture.

## Project Structure

```text
src/main/java/dev/whersss/altarLegendaryWH
├── AltarLegendaryWH.java       — startup, configuration, recipes, and registration
├── commands/                   — administrative menu and friend list
├── items/                      — materials and copper armor
├── listeners/                  — shared game events and item protection
├── managers/                   — friend storage
├── utils/                      — weapon factory, direct damage, and text components
└── weapons/<weapon>/           — listeners, managers, and scheduled tasks for each weapon
```

Plugin resources are located in `src/main/resources`: `plugin.yml`, `config.yml`, and `items.yml`.

## Building from Source

```bash
git clone <repository-url>
cd AltarLegendaryWH
mvn clean package
```

The compiled plugin will be available in `target`. The project builds only against the public `paper-api` and does not require a local server jar.

The resource pack source lives in `resource-pack/`. ZIP its contents with `pack.mcmeta` and `pack.png` at the archive root. The pack includes legacy Java 1.21 CustomModelData overrides and modern item definitions through Java 26.3.

## License and Attribution

Copyright (c) 2026 **WHersss**. The original plugin and its source code were created by WHersss.

This project is licensed under the [MIT License](LICENSE). You may use, copy, modify, publish, and distribute the code, including in commercial projects. The copyright notice and MIT permission notice must remain in all copies or substantial portions of the source code.
