package dev.whersss.altarLegendaryWH.weapons.striker.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.concurrent.ThreadLocalRandom;

public final class StrikerStrikeTask extends BukkitRunnable {
    private final AltarLegendaryWH plugin;
    private final AbilityEffects effects;
    private final Player player;
    private final Location position;
    private final boolean orbital;
    private int strikes;

    public StrikerStrikeTask(AltarLegendaryWH plugin, AbilityEffects effects, Player player, Location position, boolean orbital) {
        this.plugin = plugin;
        this.effects = effects;
        this.player = player;
        this.position = position;
        this.orbital = orbital;
    }

    @Override
    public void run() {
        if (!effects.allowed(player, position)) {
            cancel();
            return;
        }
        if (!orbital) {
            double top = Math.min(position.getWorld().getMaxHeight() - 1, position.getY() + 100);
            for (double y = position.getY(); y <= top; y += 1.5) {
                position.getWorld().spawnParticle(Particle.END_ROD, position.getX(), y, position.getZ(), 3, 0.2, 0.2, 0.2, 0);
            }
            position.getWorld().playSound(position, Sound.BLOCK_ANVIL_LAND, 1, 0.65f);
            for (var target : position.getWorld().getNearbyLivingEntities(position, 5, 100, 5)) {
                if (effects.enemy(player, target)) plugin.getCleanDamageManager().apply(target, player, 8);
            }
            cancel();
        } else {
            var random = ThreadLocalRandom.current();
            Location hit = position.clone().add(random.nextDouble(-14, 14), 0, random.nextDouble(-14, 14));
            if (effects.allowed(player, hit)) {
                var ground = position.getWorld().rayTraceBlocks(hit.clone().add(0, 12, 0), new Vector(0, -1, 0), 24);
                if (ground != null) hit.setY(ground.getHitPosition().getY());
                effects.burst(player, hit, 3.5, 4);
            }
            if (++strikes >= 40) cancel();
        }
    }
}
