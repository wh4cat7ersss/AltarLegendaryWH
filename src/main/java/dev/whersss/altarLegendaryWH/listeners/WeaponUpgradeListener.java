package dev.whersss.altarLegendaryWH.listeners;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.ItemUtils;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class WeaponUpgradeListener implements Listener {
    private final NamespacedKey revision;
    private final NamespacedKey weapon;
    private final AltarLegendaryWH plugin;

    public WeaponUpgradeListener(AltarLegendaryWH plugin) {
        this.plugin = plugin;
        revision = new NamespacedKey(plugin, "weapon_lore_revision");
        weapon = new NamespacedKey(plugin, WeaponFactory.ALTAR_WEAPON_KEY);
    }

    private boolean oldWeapon(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        var data = item.getPersistentDataContainer();
        int version = data.getOrDefault(revision, PersistentDataType.INTEGER, 0);
        String id = data.getOrDefault(weapon, PersistentDataType.STRING, "");
        if (version >= WeaponFactory.CURRENT_LORE_REVISION) return false;
        if (version >= 2 && (id.equals("echo") || id.equals("nuke_remote"))) return false;
        if (version >= 3 && id.equals("eclipse")) return false;
        return switch (id) {
            case "echo", "eclipse", "striker", "nuke_remote", "wand_of_illusion" -> true;
            default -> false;
        };
    }

    private void upgrade(Player player, int slot) {
        if (slot < 0 || slot >= player.getInventory().getSize()) return;
        var item = player.getInventory().getItem(slot);
        if (!oldWeapon(item)) {
            if (ItemUtils.upgradeItemModel(item)) player.getInventory().setItem(slot, item);
            return;
        }
        String id = item.getPersistentDataContainer().get(weapon, PersistentDataType.STRING);
        var reference = switch (id) {
            case "echo" -> WeaponFactory.getEcho();
            case "eclipse" -> WeaponFactory.getEclipse();
            case "striker" -> WeaponFactory.getStriker();
            case "nuke_remote" -> WeaponFactory.getNukeRemote();
            case "wand_of_illusion" -> WeaponFactory.getWandOfIllusion();
            default -> throw new IllegalStateException(id);
        };
        var template = reference.getItemMeta();
        if (id.equals("wand_of_illusion")) item = item.withType(Material.TRIDENT);
        item.editMeta(meta -> {
            if (id.equals("eclipse") && meta.hasDisplayName()) {
                String name = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(meta.displayName());
                if (name.equals("Затмение") || name.equals("ᴇᴄʟɪᴘsᴇ")) meta.displayName(template.displayName());
            }
            meta.lore(template.lore());
            meta.setTooltipStyle(template.getTooltipStyle());
            if (template.hasItemModel()) meta.setItemModel(template.getItemModel());
            if (id.equals("wand_of_illusion")) meta.setAttributeModifiers(template.getAttributeModifiers());
            meta.getPersistentDataContainer().set(revision, PersistentDataType.INTEGER, WeaponFactory.CURRENT_LORE_REVISION);
        });
        player.getInventory().setItem(slot, item);
    }

    public void upgradeInventory(Player player) {
        for (int i = 0; i < player.getInventory().getSize(); i++) upgrade(player, i);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        upgradeInventory(event.getPlayer());
    }

    @EventHandler
    public void onSlot(PlayerInventorySlotChangeEvent event) {
        var item = event.getNewItemStack();
        if (!oldWeapon(item) && ItemUtils.pendingItemModel(item) == null) return;
        plugin.getServer().getScheduler().runTask(plugin, () -> upgrade(event.getPlayer(), event.getSlot()));
    }
}
