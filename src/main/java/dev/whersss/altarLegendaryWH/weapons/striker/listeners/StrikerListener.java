package dev.whersss.altarLegendaryWH.weapons.striker.listeners;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.weapons.striker.tasks.StrikerStrikeTask;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class StrikerListener implements Listener {
    private final AltarLegendaryWH plugin;
    private final AbilityCooldowns cooldowns;
    private final AbilityEffects effects;
    private final NamespacedKey mode;

    public StrikerListener(AltarLegendaryWH plugin) {
        this.plugin = plugin;
        cooldowns = new AbilityCooldowns(plugin);
        effects = new AbilityEffects(plugin);
        mode = new NamespacedKey(plugin, "striker_orbital");
    }

    public void resetCooldowns(Player player) {
        cooldowns.reset(player);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        var player = event.getPlayer();
        var held = player.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAltarWeapon(held, "striker")) return;
        event.setCancelled(true);
        switchMode(player, held);
    }

    private void switchMode(Player player, ItemStack bow) {
        var meta = bow.getItemMeta();
        boolean orbital = !meta.getPersistentDataContainer().has(mode);
        if (orbital) meta.getPersistentDataContainer().set(mode, PersistentDataType.BYTE, (byte) 1);
        else meta.getPersistentDataContainer().remove(mode);
        bow.setItemMeta(meta);
        player.getInventory().setItemInMainHand(bow);
        player.sendActionBar(Component.text(orbital
                ? plugin.tr("Орбитальный залп", "Orbital Shot") : plugin.tr("Пробивающий луч", "Stab Shot")));
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, orbital ? 1.4f : 0.8f);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player) || !WeaponFactory.isAltarWeapon(event.getBow(), "striker")) return;
        boolean orbital = event.getBow().getItemMeta().getPersistentDataContainer().has(mode);
        if (effects.allowed(player, player.getLocation()) && cooldowns.use(player, orbital ? "striker.orbital.cooldown" : "striker.stab.cooldown", orbital ? 120 : 60)) {
            event.getProjectile().getPersistentDataContainer().set(mode, PersistentDataType.BYTE, (byte) (orbital ? 1 : 0));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(ProjectileHitEvent event) {
        var arrow = event.getEntity();
        Byte shot = arrow.getPersistentDataContainer().get(mode, PersistentDataType.BYTE);
        if (shot == null || !(arrow.getShooter() instanceof Player player)) return;
        arrow.getPersistentDataContainer().remove(mode);
        Location position = arrow.getLocation();
        if (!effects.allowed(player, position)) return;
        position.getWorld().playSound(position, Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, 1, 0.7f);
        new StrikerStrikeTask(plugin, effects, player, position, shot != 0).runTaskTimer(plugin, 20L, 3L);
    }
}
