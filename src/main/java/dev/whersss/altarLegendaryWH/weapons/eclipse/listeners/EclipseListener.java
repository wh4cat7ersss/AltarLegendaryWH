package dev.whersss.altarLegendaryWH.weapons.eclipse.listeners;

import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.weapons.eclipse.managers.EclipseManager;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public final class EclipseListener implements Listener {
    private final EclipseManager manager;

    public EclipseListener(EclipseManager manager) {
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        var player = event.getPlayer();
        var held = player.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAltarWeapon(held, "eclipse")) return;
        event.setCancelled(true);
        manager.cast(player);
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplosionDamage(EntityDamageEvent event) {
        var cause = event.getCause();
        if ((cause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                || cause == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION)
                && event.getEntity() instanceof LivingEntity target && manager.shieldSolarTarget(target)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplosion(EntityExplodeEvent event) {
        if (manager.solarExplosionActive()) event.blockList().removeIf(manager::shieldSolarBlock);
    }

    @EventHandler(ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent event) {
        if (manager.shieldSolarBlock(event.getBlock())) event.setCancelled(true);
    }
}
