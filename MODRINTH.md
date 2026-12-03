# AltarLegendaryWH

AltarLegendaryWH by **WHersss** brings 21 AltarSMP-inspired legendary weapons to Minecraft Java Edition. Each altar displays its reward and the ingredients it takes to claim it. To earn Echo, for example, hunt Wardens for three Warden Hearts and gather the remaining ingredients shown above its pedestal. Bring everything in your inventory and right-click the altar to claim the weapon.

## Legendary weapons

| Weapon | What it does |
| --- | --- |
| **Echo** | Throw the blade with a Warden sonic boom. It passes through walls, leaves them intact and hits enemies on the other side. Its shriek blinds nearby enemies and reveals targets up to 16 blocks away. |
| **Eclipse** | Dash with a trail of yellow stars or unleash a sphere of flame during the day. At night, fire exploding stars or disappear for four seconds. |
| **Wand of Illusion** | Defeat a mob or player with the wand, then draw and release it to take their form. A Wither can fly and fire skulls. A Warden can send a sonic boom through a wall. Mob disguises last ten minutes by default. |
| **Striker** | Fire primed TNT from a bow. Aim and press the swap-hand key for Stab Shot, which blasts a column through the terrain. Sneak and press it for Orbital Shot, which rains TNT around the target. |
| **Nuke Remote** | Mark a location for an orbital strike. The countdown announces the coordinates, warns players inside the blast radius and ends with a crater. |

The other 16 weapons are **Bone Blade**, **Withered Bone Blade**, **Vulcan's Crossbow**, **BloodLust**, **Frost Scythe**, **Pure Blade**, **Nightpiercer**, **Shadow Blade**, **Cutlass**, **Knightfall**, **Earth Gauntlet**, **Pale Gun**, **Windweaver**, **Hyperion**, **Paladin's Battle Axe** and **Crazy Slots**. Each weapon shows its controls in its item description.

## Copper gear and crafting

Wear the Copper Helmet to breathe underwater or the Copper Chestplate to shrug off lightning. The Copper Leggings turn a fall into a shockwave, and the Copper Boots give you extra speed on copper blocks. The Copper Pickaxe has a switchable 3×3 mining mode.

The Weapon Handle, Illusion Core and Vulcan's Skull have crafting-table recipes that unlock in the recipe book when players join. Other custom materials include the Warden Heart, Vampire Shard, Pale Shard and Hyperion Shard.

## Set up an altar

Run `/al altar load echo` to place a working Echo altar at your location. The other built-in presets are `eclipse`, `wand_of_illusion`, `striker` and `nuke_remote`.

For a custom altar, use its ID in the following commands.

1. Run `/al altar create` and note the altar ID.
2. Hold the reward in your main hand and run `/al altar set item <id>`. Set the reward first because changing it clears the previous recipe.
3. Hold a stack of each ingredient and run `/al altar set recipe <id>` once per stack. The stack size sets the quantity players must bring.

You can also set a cooldown, limit the number of uses or save the altar as a reusable template. Run `/al altar help` for the editing commands. If your server uses WorldGuard, the `altar-weapons` region flag controls where players can use their abilities.

## Compatibility and installation

| Minecraft Java Edition | Tested server software | Java |
| --- | --- | --- |
| 1.21.11 | Paper and Purpur | 21 |
| 26.1.2, 26.2, 26.3 | Purpur | 25 |

1. Put the universal plugin JAR in the server's `plugins` folder and restart the server.
2. Enable the matching resource pack ZIP to see the custom weapon models, icons and tooltips. Players can load the ZIP locally, or the server can distribute it through `server.properties`. [Download the plugin and resource pack](https://github.com/wh4cat7ersss/AltarLegendaryWH/releases/latest)
3. In `plugins/AltarLegendaryWH/config.yml`, set `lang` to `en_US` for English or `ru_RU` for Russian. Apply the change with `/al reload`.

## Commands

| Command | Purpose |
| --- | --- |
| `/al help` | Open the in-game guide. The full command name is `/altarlegendary`. |
| `/trust add <player>`, `/trust remove <player>`, `/trust list` | Choose which allies your abilities should spare. `/friendlist` is an alias. |
| `/al show weapons`, `/al show items` | Open the admin menus for weapons and materials. |
| `/al give <item> <player>` | Give a player a weapon or item. |
| `/al cooldown reset <player>` | Reset a player's ability cooldowns. |
| `/al reload` | Reload the plugin settings. |
| `/al discord` | Get the community invite. |

AltarLegendaryWH is in active development. Follow WHersss's updates, share feedback or report a bug on [Discord](https://dsc.gg/whersssdevnotes).
