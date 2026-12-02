package dev.whersss.altarLegendaryWH.commands;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.TextUtils;
import dev.whersss.altarLegendaryWH.managers.FriendManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;

public class FriendListCommand implements CommandExecutor {

    private final AltarLegendaryWH plugin;

    public FriendListCommand(AltarLegendaryWH plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(TextUtils.legacy(plugin.tr("Только для игроков.", "Players only.")));
            return true;
        }

        FriendManager fm = plugin.getFriendManager();

        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            p.sendMessage(TextUtils.legacy(plugin.tr("§eПомощь по друзьям:", "§eTrusted players")));
            p.sendMessage(TextUtils.legacy("§f/" + label + plugin.tr(" <ник> §7- Добавить/удалить друга", " <player> §7- Toggle trust")));
            p.sendMessage(TextUtils.legacy("§f/" + label + plugin.tr(" add <ник> §7- Добавить друга (макс 2)", " add <player> §7- Trust a player (up to 2)")));
            p.sendMessage(TextUtils.legacy("§f/" + label + plugin.tr(" remove <ник> §7- Удалить друга", " remove <player> §7- Remove trust")));
            p.sendMessage(TextUtils.legacy("§f/" + label + plugin.tr(" list §7- Список друзей", " list §7- List trusted players")));
            return true;
        }

        if (args.length == 1 && !args[0].equalsIgnoreCase("list") && !args[0].equalsIgnoreCase("add") && !args[0].equalsIgnoreCase("remove") && !args[0].equalsIgnoreCase("help")) {
            Player targetAdd = Bukkit.getPlayer(args[0]);
            if (targetAdd == null) {
                OfflinePlayer offline = Bukkit.getOfflinePlayer(args[0]);
                if (fm.isFriend(p.getUniqueId(), offline.getUniqueId())) {
                    fm.removeFriend(p.getUniqueId(), offline.getUniqueId());
                    p.sendMessage(TextUtils.legacy(plugin.tr("§aИгрок §e", "§aPlayer §e") + offline.getName() + plugin.tr(" §aудален из френдлиста.", " §awas removed from your trust list.")));
                    return true;
                }
                p.sendMessage(TextUtils.legacy(plugin.tr("§cИгрок не найден (он должен быть онлайн для добавления).", "§cThat player must be online to be added.")));
                return true;
            }
            if (targetAdd.equals(p)) {
                p.sendMessage(TextUtils.legacy(plugin.tr("§cВы не можете добавить самого себя.", "§cYou cannot add yourself.")));
                return true;
            }
            if (fm.isFriend(p.getUniqueId(), targetAdd.getUniqueId())) {
                fm.removeFriend(p.getUniqueId(), targetAdd.getUniqueId());
                p.sendMessage(TextUtils.legacy(plugin.tr("§aИгрок §e", "§aPlayer §e") + targetAdd.getName() + plugin.tr(" §aудален из френдлиста.", " §awas removed from your trust list.")));
                return true;
            }
            if (fm.addFriend(p.getUniqueId(), targetAdd.getUniqueId())) {
                p.sendMessage(TextUtils.legacy(plugin.tr("§aВы добавили §e", "§aYou added §e") + targetAdd.getName() + plugin.tr(" §aв френдлист! Легендарные оружия его больше не заденут.", " §ato your trust list. Your legendary abilities will spare them.")));
            } else {
                p.sendMessage(TextUtils.legacy(plugin.tr("§cУ вас уже максимум друзей (2/2). Удалите кого-то сначала.", "§cYour trust list is full (2/2). Remove a player first.")));
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "add":
                if (args.length < 2) {
                    p.sendMessage(TextUtils.legacy(plugin.tr("§cУкажите ник игрока.", "§cEnter a player name.")));
                    return true;
                }
                Player targetAdd = Bukkit.getPlayer(args[1]);
                if (targetAdd == null) {
                    p.sendMessage(TextUtils.legacy(plugin.tr("§cИгрок не найден (он должен быть онлайн).", "§cThat player is offline.")));
                    return true;
                }
                if (targetAdd.equals(p)) {
                    p.sendMessage(TextUtils.legacy(plugin.tr("§cВы не можете добавить самого себя.", "§cYou cannot add yourself.")));
                    return true;
                }

                if (fm.isFriend(p.getUniqueId(), targetAdd.getUniqueId())) {
                    p.sendMessage(TextUtils.legacy(plugin.tr("§cЭтот игрок уже в вашем френдлисте.", "§cYou already trust that player.")));
                    return true;
                }

                if (fm.addFriend(p.getUniqueId(), targetAdd.getUniqueId())) {
                    p.sendMessage(TextUtils.legacy(plugin.tr("§aВы добавили §e", "§aYou added §e") + targetAdd.getName() + plugin.tr(" §aв френдлист! Легендарные оружия его больше не заденут.", " §ato your trust list. Your legendary abilities will spare them.")));
                } else {
                    p.sendMessage(TextUtils.legacy(plugin.tr("§cУ вас уже максимум друзей (2/2). Удалите кого-то сначала.", "§cYour trust list is full (2/2). Remove a player first.")));
                }
                break;

            case "remove":
                if (args.length < 2) {
                    p.sendMessage(TextUtils.legacy(plugin.tr("§cУкажите ник игрока.", "§cEnter a player name.")));
                    return true;
                }
                OfflinePlayer targetRemove = Bukkit.getOfflinePlayer(args[1]);
                if (!fm.isFriend(p.getUniqueId(), targetRemove.getUniqueId())) {
                    p.sendMessage(TextUtils.legacy(plugin.tr("§cЭтого игрока нет в вашем френдлисте.", "§cThat player is not on your trust list.")));
                    return true;
                }
                fm.removeFriend(p.getUniqueId(), targetRemove.getUniqueId());
                p.sendMessage(TextUtils.legacy(plugin.tr("§aИгрок §e", "§aPlayer §e") + targetRemove.getName() + plugin.tr(" §aудален из френдлиста.", " §awas removed from your trust list.")));
                break;

            case "list":
                Set<UUID> friends = fm.getFriends(p.getUniqueId());
                if (friends.isEmpty()) {
                    p.sendMessage(TextUtils.legacy(plugin.tr("§cВаш френдлист пуст.", "§cYour trust list is empty.")));
                    return true;
                }
                p.sendMessage(TextUtils.legacy(plugin.tr("§aВаши друзья:", "§aTrusted players")));
                for (UUID uuid : friends) {
                    OfflinePlayer op = Bukkit.getOfflinePlayer(uuid);
                    p.sendMessage(TextUtils.legacy("§f- §e" + op.getName()));
                }
                break;

            default:
                p.sendMessage(TextUtils.legacy(plugin.tr("§cНеизвестный аргумент. Пишите /friendlist", "§cUnknown argument. Use /friendlist.")));
                break;
        }
        return true;
    }
}