package dev.whersss.altarLegendaryWH.weapons.nukeremote.listeners;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.weapons.nukeremote.tasks.NukeCountdownTask;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

import java.util.HashSet;
import java.util.Set;

public final class NukeRemoteListener implements Listener {
    private final AltarLegendaryWH plugin;
    private final Set<NukeCountdownTask> countdowns = new HashSet<>();
    private final AbilityCooldowns cooldowns;
    private final AbilityEffects effects;

    public NukeRemoteListener(AltarLegendaryWH plugin) {
        this.plugin = plugin;
        cooldowns = new AbilityCooldowns(plugin);
        effects = new AbilityEffects(plugin);
    }

    public void resetCooldowns(Player player) {
        cooldowns.reset(player);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        var player = event.getPlayer();
        var held = player.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAltarWeapon(held, "nuke_remote")) return;
        event.setCancelled(true);
        mark(player);
    }

    private void mark(Player player) {
        var block = player.getTargetBlockExact(100);
        if (block == null) {
            player.sendActionBar(Component.text(plugin.tr("Наведи на блок в пределах 100 блоков.", "Aim at a block within 100 blocks.")));
            return;
        }
        Location position = block.getLocation().add(0.5, 1, 0.5);
        if (!effects.allowed(player, position) || !cooldowns.use(player, "nuke-remote.cooldown", 600)) return;
        String coords = position.getWorld().getName() + " (" + block.getX() + ", " + block.getY() + ", " + block.getZ() + ")";
        int countdown = Math.clamp(plugin.getWeaponsConfig().getInt("nuke-remote.countdown", 30), 1, 300);
        var task = new NukeCountdownTask(plugin, effects, player, position, coords, countdown, countdowns::remove);
        countdowns.add(task);
        task.runTaskTimer(plugin, 0, 20);
    }

    public void cleanup() {
        countdowns.forEach(NukeCountdownTask::clearVisuals);
        countdowns.clear();
    }
}
