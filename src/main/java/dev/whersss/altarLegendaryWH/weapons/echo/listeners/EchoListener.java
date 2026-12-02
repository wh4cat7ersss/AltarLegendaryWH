package dev.whersss.altarLegendaryWH.weapons.echo.listeners;

import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.weapons.echo.managers.EchoManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public final class EchoListener implements Listener {
    private final EchoManager manager;

    public EchoListener(EchoManager manager) {
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        var player = event.getPlayer();
        var held = player.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAltarWeapon(held, "echo")) return;
        event.setCancelled(true);
        manager.cast(player, held);
    }
}
