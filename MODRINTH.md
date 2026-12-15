# AltarLegendaryWH

![Frost Scythe above its altar in AltarLegendaryWH](https://raw.githubusercontent.com/wh4cat7ersss/AltarLegendaryWH/main/docs/modrinth/preview.jpg)

**AltarLegendaryWH** brings AltarSMP-inspired legendary weapons to Minecraft Java servers. Every altar shows its reward above the pedestal, along with the ingredients players need to bring. A server owner can make a weapon a one-time prize, let it return after a cooldown or design an entirely new recipe.

## In-game menus

| Weapons · `/al show weapons` | Items · `/al show items` |
| :---: | :---: |
| ![Weapons menu with the legendary weapon models](https://raw.githubusercontent.com/wh4cat7ersss/AltarLegendaryWH/main/docs/modrinth/weapons-menu.png) | ![Items menu with crafting materials and copper armor](https://raw.githubusercontent.com/wh4cat7ersss/AltarLegendaryWH/main/docs/modrinth/items-menu.png) |

## Legendary Weapons

Each weapon lists its controls in its in-game description.

| Weapon | Abilities |
| --- | --- |
| **Bone Blade** | Dash in the direction you look with Skeleton Leap. Fire Bone Cage to stun a player on impact. |
| **Vulcan's Crossbow** | Fire a spread of shield-piercing bolts with an incendiary shot at the center. Charge Vulcan's Wrath to turn the next shot into an explosive fireball. |
| **BloodLust** | Hits can cause bleeding. Kills unlock speed, the ability to track nearby players by their blood, a blood-pool form, strength and a hook that pulls targets toward you. |
| **Frost Scythe** | Draw and release to throw a scythe that slows enemies. Command of Ice summons three ice blocks above you and sends them toward your targets. |
| **Pure Blade** | Send Shade of Soul through walls to reveal and slow enemies. Cyclone Slash strikes on all sides and cuts through cobwebs. |
| **Nightpiercer** | Regenerate at night while holding the blade. Use Crimson Bite to drain an enemy's health or take flight as a swarm of bats. |
| **Shadow Blade** | Aim your teleport with Shadow Leap, then throw three daggers that blind and slow. Backstabs have a chance to pull the target toward you. |
| **Cutlass** | Hundred Cuts finishes a flurry of slashes with a forward lunge. Pirate's Parry lets you deflect projectiles and parry melee attacks. |
| **Knightfall** | Crushing mace strikes can briefly cloak you. Kills unlock Wind Burst, a grappling hook, Speed, Density and a hammer throw that pulls enemies toward you. |
| **Earth Gauntlet** | Meteor Strike empowers your next hit with a stun and knockback. Hit an enemy with Mudslide and you can pull them back while they're marked. |
| **Withered Bone Blade** | Chain up to three leaps and deal wither damage on contact. Dealing damage fills the wither gauge. Discharge it to fire black slime that slows enemies. |
| **Pale Gun** | Fire an explosive pale timber round with Resin Burst. Summon Pale Roots to damage enemies and knock them back. |
| **Windweaver** | Wind Leap propels you in the direction you look. Hold sneak to charge Wind Burst, then release to knock nearby enemies away. |
| **Hyperion** | Holding the blade protects you from fire. Scorching Blade sends fire from your next swing, and Holy Lance calls down a beam of light where you aim. |
| **Paladin's Battle Axe** | Earthshatter summons a spectral axe that sends a shockwave across the ground. Stalwart Absorption stores incoming damage and releases it in another shockwave. |
| **Crazy Slots** | Roll a random legendary weapon from the server's configured pool. You get its abilities for 30 seconds by default before it turns back into Crazy Slots. |
| **Wand of Illusion** | Defeat a mob or player with the wand, then draw and release to take their form. A Wither can fly and fire skulls. A Warden can send a sonic boom through walls. Other players see your disguise. Mob forms last ten minutes by default. |
| **Echo** | Throw the blade with a Warden sonic boom to hit enemies through intact walls. Echo Shriek blinds, slows and darkens enemies within 7 blocks and reveals targets out to 16. |
| **Eclipse** | By day, dash with a trail of yellow stars or unleash a sphere of flame. By night, launch exploding stars or disappear for four seconds. |
| **Striker** | Shoot primed TNT. Aim and press the swap-hand key for Stab Shot, which blasts a column through the terrain. Sneak and press it for Orbital Shot, which rains TNT around the target. |
| **Nuke Remote** | Mark a location for an orbital strike. The countdown announces the coordinates, players inside the blast radius get a warning, and the impact carves a crater. |

![Frost Scythe tooltip showing Command of Ice and Scythe Throw, their controls and cooldowns](https://raw.githubusercontent.com/wh4cat7ersss/AltarLegendaryWH/main/docs/modrinth/frost-scythe-tooltip.png)

## Copper gear and crafting

Wear the Copper Helmet to breathe underwater or the Copper Chestplate to shrug off lightning and summon a lightning ring every seven hits by default. The Copper Leggings turn a fall into a shockwave, and the Copper Boots give you extra speed on copper blocks. The Copper Pickaxe has a switchable 3×3 mining mode.

The Weapon Handle, Illusion Core and Vulcan's Skull have crafting-table recipes that unlock in the recipe book when players join. Other custom materials include the Warden Heart, Vampire Shard, Pale Shard and Hyperion Shard.

## Set up an altar

Run `/al altar load echo` to place a working Echo altar at your location. The other built-in presets are `eclipse`, `wand_of_illusion`, `striker` and `nuke_remote`.

![Echo altar showing its trident and the ingredients needed to claim it](https://raw.githubusercontent.com/wh4cat7ersss/AltarLegendaryWH/main/docs/modrinth/echo-altar.jpg)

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

Open `/al help` in game to read the guide and jump to Weapons, Items or Altars.

![The in-game tutorial guide with altar commands, ally commands and menu buttons](https://raw.githubusercontent.com/wh4cat7ersss/AltarLegendaryWH/main/docs/modrinth/command-guide.png)

AltarLegendaryWH is in active development. Follow WHersss's updates, share feedback or report a bug on [Discord](https://dsc.gg/whersssdevnotes).
