package dev.whersss.altarLegendaryWH.weapons.nukeremote.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public final class NukeCountdownTask extends BukkitRunnable {
    private final AltarLegendaryWH plugin;
    private final AbilityEffects effects;
    private final Player player;
    private final Location position;
    private final String coordinates;
    private final int countdown;
    private int left;

    public NukeCountdownTask(AltarLegendaryWH plugin, AbilityEffects effects, Player player,
                             Location position, String coordinates, int countdown) {
        this.plugin = plugin;
        this.effects = effects;
        this.player = player;
        this.position = position;
        this.coordinates = coordinates;
        this.countdown = countdown;
        left = countdown;
    }

    @Override
    public void run() {
        if (!effects.allowed(player, position)) {
            cancel();
            return;
        }
        if (left == 0) {
            double radius = Math.clamp(plugin.getWeaponsConfig().getDouble("nuke-remote.radius", 100), 1, 100);
            effects.burst(player, position, radius, 100);
            cancel();
            return;
        }
        if (left == countdown || left % 10 == 0 || left <= 3) {
            Bukkit.broadcast(Component.text("[Nuke Remote] " + coordinates + " · " + left + "s"));
            position.getWorld().playSound(position, Sound.ENTITY_ELDER_GUARDIAN_CURSE, 2, 1.4f);
        }
        position.getWorld().spawnParticle(Particle.FIREWORK, position, 25, 0.3, 2, 0.3, 0.02);
        left--;
    }
}
