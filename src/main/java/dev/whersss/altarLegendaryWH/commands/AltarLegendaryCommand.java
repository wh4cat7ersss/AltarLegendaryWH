package dev.whersss.altarLegendaryWH.commands;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.TextUtils;
import dev.whersss.altarLegendaryWH.utils.InventoryUtils;
import dev.whersss.altarLegendaryWH.items.copperarmor.utils.CopperArmorFactory;
import dev.whersss.altarLegendaryWH.items.copperpickaxe.CopperPickaxeItem;
import dev.whersss.altarLegendaryWH.items.shards.vampireshard.VampireShardItem;
import dev.whersss.altarLegendaryWH.items.shards.paleshard.PaleShardItem;
import dev.whersss.altarLegendaryWH.items.shards.hyperionshard.HyperionShardItem;
import dev.whersss.altarLegendaryWH.items.illusioncore.IllusionCoreItem;
import dev.whersss.altarLegendaryWH.items.vulcanskull.VulcanSkullItem;
import dev.whersss.altarLegendaryWH.items.wardenheart.WardenHeartItem;
import dev.whersss.altarLegendaryWH.items.weaponshandle.WeaponsHandleItem;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.menus.AltarHelpDialog;
import java.util.Arrays;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class AltarLegendaryCommand implements CommandExecutor {

    private final AltarLegendaryWH plugin;

    public AltarLegendaryCommand(AltarLegendaryWH plugin) {
        this.plugin = plugin;
    }

    private static ItemStack filler() {
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = glass.getItemMeta();
        if (meta != null) {
            meta.displayName(TextUtils.legacy(" "));
            glass.setItemMeta(meta);
        }
        return glass;
    }

    private static void openMenu(Player player, String titleText, List<ItemStack> items) {
        Component title = TextUtils.shadow(Component.text(titleText, NamedTextColor.GRAY));
        int size = ((items.size() + 8) / 9) * 9;
        Inventory inv = Bukkit.createInventory(null, size, title);

        for (int i = 0; i < size; i++) {
            inv.setItem(i, filler());
        }

        for (int i = 0; i < items.size() && i < size; i++) {
            inv.setItem(i, items.get(i));
        }

        player.openInventory(inv);
    }

    public static void openWeaponsMenu(Player player) {
        openMenu(player,
                "Weapons",
                List.of(
                        WeaponFactory.getBoneBlade(),
                        WeaponFactory.getBloodLust(0),
                        WeaponFactory.getNightpiercer(),
                        WeaponFactory.getVulcanCrossbow(),
                        WeaponFactory.getPaleGun(),
                        WeaponFactory.getFrostScythe(),
                        WeaponFactory.getPureBlade(),
                        WeaponFactory.getKnightfall(0),
                        WeaponFactory.getShadowBlade(),
                        WeaponFactory.getWindWeaver(),
                        WeaponFactory.getHyperion(),
                        WeaponFactory.getWitherBlade(),
                        WeaponFactory.getEarthGauntlet(),
                        WeaponFactory.getCutlass(),
                        WeaponFactory.getPaladinsBattleAxe(),
                        WeaponFactory.getCrazySlots(),
                        WeaponFactory.getWandOfIllusion(), WeaponFactory.getEcho(), WeaponFactory.getEclipse(),
                        WeaponFactory.getStriker(), WeaponFactory.getNukeRemote()
                ));
    }

    public static void openItemsMenu(Player player) {
        openMenu(player,
                "Items",
                List.of(
                        WeaponsHandleItem.create(),
                        IllusionCoreItem.create(),
                        WardenHeartItem.create(),
                        VulcanSkullItem.create(),
                        CopperArmorFactory.getHelmet(),
                        CopperArmorFactory.getChestplate(),
                        CopperArmorFactory.getLeggings(),
                        CopperArmorFactory.getBoots(),
                        CopperPickaxeItem.create(),
                        VampireShardItem.create(),
                        PaleShardItem.create(),
                        HyperionShardItem.create()
                ));
    }

    public static void openLegendaryMenu(Player player) {
        openWeaponsMenu(player);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(TextUtils.legacy("§e" + plugin.tr("Использование: /al <give|show weapons|show items|altar|help|reload|cooldown reset|discord> ...", "Usage: /al <give|show weapons|show items|altar|help|reload|cooldown reset|discord> ...")));
            return true;
        }

        String subCommand = args[0].toLowerCase();

        if (subCommand.equals("help")) {
            if (sender instanceof Player player) {
                AltarHelpDialog.open(player, plugin);
            } else {
                AltarHelpDialog.sendChatFallback(sender, !plugin.isEnglish());
            }
            return true;
        }

        if (subCommand.equals("altar")) {
            if (args.length == 1) {
                plugin.getEditAltarCommand().executeSubcommand(sender, new String[]{"help"});
            } else {
                String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
                plugin.getEditAltarCommand().executeSubcommand(sender, subArgs);
            }
            return true;
        }

        if (subCommand.equals("recipes")) {
            if (sender instanceof Player p) {
                dev.whersss.altarLegendaryWH.menus.AltarRecipeBook.open(p, plugin, args.length > 1 ? args[1] : null);
            } else {
                sender.sendMessage(plugin.tr("Только для игроков.", "Players only."));
            }
            return true;
        }

        if (subCommand.equals("discord")) {
            String text = plugin.tr(
                    "§6Заходите в мой дискорд чтобы скачать актуальный ресурспак к плагину: ",
                    "§6Join my discord to download the latest resource pack for the plugin: "
            );

            Component message = TextUtils.legacy(text)
                    .append(Component.text("DISCORD")
                            .color(NamedTextColor.DARK_AQUA)
                            .clickEvent(ClickEvent.openUrl("https://dsc.gg/WHersssDevNotes"))
                            .hoverEvent(HoverEvent.showText(TextUtils.legacy(plugin.tr("§aНажмите, чтобы перейти!", "§aClick to open!")))));

            sender.sendMessage(message);
            return true;
        }

        if (!sender.hasPermission("altarlegendary.admin")) {
            sender.sendMessage(TextUtils.legacy("§c" + plugin.tr("У вас нет прав.", "You do not have permission.")));
            return true;
        }

        switch (subCommand) {
            case "reload" -> {
                plugin.reloadConfig();
                plugin.reloadWeaponsConfig();
                plugin.reloadItemsConfig();
                plugin.reloadModelsConfig();
                plugin.reloadAltarsConfig();
                plugin.getAltarLanguageManager().reload();
                for (int id : plugin.getAltarManager().getAltarsIds()) plugin.getAltarManager().getAltar(id).spawnEntities();
                plugin.registerRecipes();
                sender.sendMessage(TextUtils.legacy("§2" + plugin.tr("Конфиг был перезагружен!", "Config reloaded!")));
            }
            case "cooldown" -> {
                if (args.length >= 2 && args[1].equalsIgnoreCase("reset")) {
                    if (args.length < 3) {
                        sender.sendMessage(TextUtils.legacy("§e" + plugin.tr("Использование: /al cooldown reset <игрок>", "Usage: /al cooldown reset <player>")));
                        return true;
                    }

                    Player target = Bukkit.getPlayer(args[2]);
                    if (target == null) {
                        sender.sendMessage(TextUtils.legacy("§c" + plugin.tr("Игрок не найден.", "Player not found.")));
                        return true;
                    }

                    plugin.resetAllCooldowns(target);
                    sender.sendMessage(TextUtils.legacy("§a" + plugin.tr("Перезарядки сброшены для ", "Cooldowns reset for ") + target.getName()));
                } else {
                    sender.sendMessage(TextUtils.legacy("§e" + plugin.tr("Использование: /al cooldown reset <игрок>", "Usage: /al cooldown reset <player>")));
                }
            }
            case "show" -> {
                if (sender instanceof Player player) {
                    if (args.length >= 2 && args[1].equalsIgnoreCase("items")) {
                        openItemsMenu(player);
                    } else if (args.length >= 2 && args[1].equalsIgnoreCase("weapons")) {
                        openWeaponsMenu(player);
                    } else {
                        sender.sendMessage(TextUtils.legacy("§e" + plugin.tr("Использование: /al show weapons|items", "Usage: /al show weapons|items")));
                    }
                } else {
                    sender.sendMessage(TextUtils.legacy(plugin.tr("§cКоманда доступна только игроку.", "§cThis command is only available to players.")));
                }
            }
            case "give" -> {
                if (args.length < 3) {
                    sender.sendMessage(TextUtils.legacy("§e" + plugin.tr("Использование: /al give <предмет> <игрок> [убийства]", "Usage: /al give <item> <player> [kills]")));
                    return true;
                }

                String weapon = args[1].toLowerCase();
                Player target = Bukkit.getPlayer(args[2]);
                if (target == null) {
                    sender.sendMessage(TextUtils.legacy("§c" + plugin.tr("Игрок не найден.", "Player not found.")));
                    return true;
                }

                int kills = 0;
                if (args.length >= 4) {
                    try {
                        kills = Math.max(0, Integer.parseInt(args[3]));
                    } catch (NumberFormatException ignored) {
                    }
                }

                ItemStack itemToGive = switch (weapon) {
                    case "boneblade" -> WeaponFactory.getBoneBlade();
                    case "bloodlust" -> WeaponFactory.getBloodLust(kills);
                    case "nightpiercer" -> WeaponFactory.getNightpiercer();
                    case "vulcan", "vulcans_crossbow", "vulcan_crossbow" -> WeaponFactory.getVulcanCrossbow();
                    case "pale_gun" -> WeaponFactory.getPaleGun();
                    case "frost_scythe" -> WeaponFactory.getFrostScythe();
                    case "pure_blade" -> WeaponFactory.getPureBlade();
                    case "knightfall" -> WeaponFactory.getKnightfall(kills);
                    case "shadow_blade" -> WeaponFactory.getShadowBlade();
                    case "windweaver" -> WeaponFactory.getWindWeaver();
                    case "hyperion" -> WeaponFactory.getHyperion();
                    case "wither_blade" -> WeaponFactory.getWitherBlade();
                    case "earth_gauntlet" -> WeaponFactory.getEarthGauntlet();
                    case "cutlass" -> WeaponFactory.getCutlass();
                    case "paladins_battle_axe", "paladin_axe", "battle_axe", "paladin" -> WeaponFactory.getPaladinsBattleAxe();
                    case "crazyslots", "crazy_slots", "slots" -> WeaponFactory.getCrazySlots();
                    case "warden_heart" -> WardenHeartItem.create();
                    case "vulcan_skull", "vulcans_skull" -> VulcanSkullItem.create();
                    case "weapons_handle" -> WeaponsHandleItem.create();
                    case "illusion_core" -> IllusionCoreItem.create();
                    case "copper_helmet" -> CopperArmorFactory.getHelmet();
                    case "copper_chestplate" -> CopperArmorFactory.getChestplate();
                    case "copper_leggings" -> CopperArmorFactory.getLeggings();
                    case "copper_boots" -> CopperArmorFactory.getBoots();
                    case "copper_pickaxe" -> CopperPickaxeItem.create();
                    case "vampire_shard" -> VampireShardItem.create();
                    case "pale_shard" -> PaleShardItem.create();
                    case "hyperion_shard" -> HyperionShardItem.create();
                    case "altar" -> plugin.getAltarManager().createAltarItem();
                    case "wand_of_illusion" -> WeaponFactory.getWandOfIllusion();
                    case "echo" -> WeaponFactory.getEcho();
                    case "eclipse" -> WeaponFactory.getEclipse();
                    case "striker" -> WeaponFactory.getStriker();
                    case "nuke_remote" -> WeaponFactory.getNukeRemote();
                    default -> null;
                };

                if (itemToGive == null) {
                    sender.sendMessage(TextUtils.legacy("§c" + plugin.tr("Неизвестный предмет.", "Unknown item.")));
                    return true;
                }

                InventoryUtils.giveOrDrop(target, itemToGive);

                String itemName = plugin.tr("предмет", "item");
                if (itemToGive.hasItemMeta() && itemToGive.getItemMeta().hasDisplayName()) {
                    itemName = PlainTextComponentSerializer.plainText().serialize(itemToGive.getItemMeta().displayName());
                }

                boolean needsKills = weapon.equals("bloodlust") || weapon.equals("knightfall");
                String suffix = needsKills
                        ? plugin.tr(" §2(Убийств: §6", " §2(Kills: §6") + kills + "§2)"
                        : "";
                sender.sendMessage(TextUtils.legacy("§2" + target.getName() + " " + plugin.tr("получил §6", "received §6") + itemName + suffix));
            }
            default -> sender.sendMessage(TextUtils.legacy("§e" + plugin.tr("Использование: /al <give|show weapons|show items|altar|help|reload|cooldown reset|discord> ...", "Usage: /al <give|show weapons|show items|altar|help|reload|cooldown reset|discord> ...")));
        }
        return true;
    }
}