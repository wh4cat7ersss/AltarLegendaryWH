package dev.whersss.altarLegendaryWH.weapons.wandofillusion.listeners;

import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.weapons.wandofillusion.managers.WandOfIllusionManager;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class WandOfIllusionListener implements Listener {
    private final WandOfIllusionManager manager;

    public WandOfIllusionListener(WandOfIllusionManager manager) {
        this.manager = manager;
    }

    @EventHandler(ignoreCancelled = true)
    public void onCapture(EntityDeathEvent event) {
        manager.capture(event.getEntity());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !WeaponFactory.isAltarWeapon(event.getItem(), "wand_of_illusion")) return;
        var player = event.getPlayer();
        if (player.isSneaking() && event.getAction().isLeftClick()) {
            manager.clear(player);
        } else if (event.getAction().isRightClick() && manager.use(player, event.getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAvatarDamage(EntityDamageEvent event) {
        var ownerId = manager.getAvatarOwner(event.getEntity());
        if (ownerId == null) return;
        event.setCancelled(true);
        var owner = Bukkit.getPlayer(ownerId);
        if (owner != null && event instanceof EntityDamageByEntityEvent attack && attack.getDamager() != owner) {
            owner.damage(event.getDamage(), attack.getDamager());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        manager.clear(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        manager.clear(event.getEntity());
    }
}
