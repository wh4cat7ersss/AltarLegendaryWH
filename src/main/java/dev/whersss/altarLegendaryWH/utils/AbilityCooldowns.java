package dev.whersss.altarLegendaryWH.utils;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AbilityCooldowns {
    private final AltarLegendaryWH plugin;
    private final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();

    public AbilityCooldowns(AltarLegendaryWH plugin) {
        this.plugin = plugin;
    }

    public void reset(Player player) {
        cooldowns.remove(player.getUniqueId());
    }

    public boolean use(Player player, String configPath, int defaultSeconds) {
        var timers = cooldowns.computeIfAbsent(player.getUniqueId(), ignored -> new HashMap<>());
        long now = System.currentTimeMillis();
        long remaining = timers.getOrDefault(configPath, 0L) - now;
        if (remaining > 0) {
            long secondsLeft = (remaining + 999) / 1000;
            player.sendActionBar(Component.text(plugin.tr("Перезарядка ", "Cooldown ") + secondsLeft + "s"));
            return false;
        }
        int seconds = Math.max(0, plugin.getWeaponsConfig().getInt(configPath, defaultSeconds));
        timers.put(configPath, now + 1000L * seconds);
        return true;
    }
}
