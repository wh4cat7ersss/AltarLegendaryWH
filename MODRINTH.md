# AltarLegendaryWH

Give your SMP a reason to explore an ancient city, hunt a Wither, or trade for the last ingredient. Players bring their materials to a physical altar, read the recipe floating above it, and claim the legendary item displayed on the pedestal. Server owners choose the reward, ingredients, cooldown and number of uses.

## Five legendary weapons in 1.5

| Weapon | What it does |
| --- | --- |
| **Wand of Illusion** | Capture a mob or player's form by killing them with the wand. Draw and release to transform. Sneak and left-click to use the captured mob’s innate power. Draw and release again to shed the disguise. Mob forms last ten minutes by default and persist when you change hotbar slots. Flying forms such as the Wither grant flight while disguised. |
| **Echo** | Launch Echo through walls with a Warden sonic boom that damages enemies and leaves terrain intact. Its expanding shriek blinds, slows and darkens enemies within 7 blocks and reveals targets out to 16. |
| **Eclipse** | By day, press F to dash with a trail of yellow stars. Sneak and press F to ignite the terrain in a sphere of flame. By night, launch exploding stars or disappear in smoke for four seconds. |
| **Striker** | Shoot primed TNT with the bow. Aim and press F for Stab Shot, or sneak and press F for Orbital Shot. Stab Shot contracts into a white flash before three power-4 blasts erupt on each level. Orbital Shot drops 36 power-5 charges around the target. |
| **Nuke Remote** | Aim at a block and press F. The server sees the coordinates, players in range get a warning bar, and an orbital charge descends. Everyone hears the impact. It deals lethal damage and clears a sphere above and below the mark. |

The full arsenal also includes Bone Blade, Withered Bone Blade, BloodLust, Frost Scythe, Vulcan’s Crossbow, Pure Blade, Nightpiercer, Shadow Blade, Cutlass, Knightfall, Earth Gauntlet, Pale Gun, Windweaver, Hyperion, Paladin’s Battle Axe and Crazy Slots. Each weapon lists its controls in its lore.

Players can collect four pieces of copper armor, the Copper Pickaxe, Warden Heart, Vulcan’s Skull, Illusion Core, Weapon’s Handle and three types of shards. Enabled crafting-table recipes unlock when players join. Each configured altar shows the ingredients above its pedestal.

## Set up an altar

Run `/al altar load echo` to place a ready-to-use Echo altar at your position. The other presets are `wand_of_illusion`, `eclipse`, `striker` and `nuke_remote`.

To build your own, run `/al altar create` and note the ID. Hold the reward and run `/al altar set item <id>` **first**. Then hold each stack of ingredients and run `/al altar set recipe <id>` once per stack. The amount in your hand becomes the required quantity.

## Install

1. Place the plugin JAR in the server’s `plugins` directory and restart it. For upgrades, replace the previous JAR and keep the plugin data folder.
2. Download the matching resource pack ZIP from the same release. Players can enable it locally, or the server can distribute it through `resource-pack` in `server.properties`. [Plugin and resource pack downloads](https://github.com/wh4cat7ersss/AltarLegendaryWH/releases/latest)
3. Set `lang` to `en_US` or `ru_RU` in `plugins/AltarLegendaryWH/config.yml` and run `/al reload`.

The universal JAR targets Paper and Purpur. Tested servers include Paper 1.21.11 and Purpur 1.21.11, 26.1.2, 26.2 and 26.3. Use Java 21 for 1.21.11 and Java 25 for 26.x.

## Commands

| Command | Purpose |
| --- | --- |
| `/al help` | Open the plugin guide |
| `/trust add <player>` · `/trust remove <player>` · `/trust list` | Manage trusted players |
| `/al show weapons` · `/al show items` | Open the admin item menus |
| `/al give <item> <player>` | Give a legendary weapon or material |
| `/al altar help` | Show altar editing and template commands |
| `/al cooldown reset <player>` · `/al reload` | Reset cooldowns or reload configuration |
| `/al discord` | Open the community link |

Created by **WHersss**. Development updates and player bug reports are welcome on [Discord](https://dsc.gg/whersssdevnotes).
