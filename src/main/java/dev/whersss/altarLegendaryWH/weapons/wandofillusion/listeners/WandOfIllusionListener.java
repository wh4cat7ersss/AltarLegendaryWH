package dev.whersss.altarLegendaryWH.weapons.wandofillusion.listeners;

import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.weapons.wandofillusion.managers.WandOfIllusionManager;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Trident;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.entity.Player;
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
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onRelease(PlayerLaunchProjectileEvent event) {
        if (!(event.getProjectile() instanceof Trident) || !WeaponFactory.isAltarWeapon(event.getItemStack(), "wand_of_illusion")) return;
        event.setShouldConsume(false);
        event.setCancelled(true);
        manager.use(event.getPlayer(), event.getItemStack());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwap(PlayerSwapHandItemsEvent event) {
        var player = event.getPlayer();
        var wand = player.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAltarWeapon(wand, "wand_of_illusion")) return;
        event.setCancelled(true);
        manager.useFormPower(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAvatarDamage(EntityDamageEvent event) {
        var ownerId = manager.getAvatarOwner(event.getEntity());
        if (ownerId == null) return;
        event.setCancelled(true);
        var owner = Bukkit.getPlayer(ownerId);
        if (owner != null && event instanceof EntityDamageByEntityEvent attack && attack.getDamager() != owner) {
            if (attack.getDamager() instanceof Player attacker) attacker.attack(owner);
            else owner.damage(event.getDamage(), attack.getDamager());
        }
    }

    @EventHandler
    public void onDragonPart(com.destroystokyo.paper.event.player.PlayerUseUnknownEntityEvent event) {
        if (event.isAttack()) manager.attackDragonPart(event.getPlayer(), event.getEntityId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        manager.moved(event.getPlayer(), event.getTo());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSwing(PlayerAnimationEvent event) {
        manager.swung(event.getPlayer(), event.getAnimationType() == PlayerAnimationType.OFF_ARM_SWING);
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
