package dev.whersss.altarLegendaryWH.weapons.echo.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class EchoProjectileTask extends BukkitRunnable {
    private final AltarLegendaryWH plugin;
    private final AbilityEffects effects;
    private final Player player;
    private final ItemDisplay blade;
    private final Location position;
    private final Vector direction;
    private final World world;
    private final Vector side;
    private final Vector up;
    private final Set<UUID> hit = new HashSet<>();
    private int ticks;

    public EchoProjectileTask(AltarLegendaryWH plugin, AbilityEffects effects, Player player,
                              ItemDisplay blade, Location position, Vector direction) {
        this.plugin = plugin;
        this.effects = effects;
        this.player = player;
        this.blade = blade;
        this.position = position;
        this.direction = direction;
        this.world = position.getWorld();
        Vector axis = Math.abs(direction.getY()) < 0.9 ? new Vector(0, 1, 0) : new Vector(1, 0, 0);
        side = direction.clone().crossProduct(axis).normalize();
        up = direction.clone().crossProduct(side).normalize();
    }

    @Override
    public void run() {
        if (++ticks > 30 || !blade.isValid() || !effects.allowed(player, position)) {
            finish();
            return;
        }
        for (int step = 0; step < 4; step++) {
            position.add(direction.clone().multiply(0.5));
            if (!effects.allowed(player, position)) {
                finish();
                return;
            }
            for (var target : world.getNearbyLivingEntities(position, 0.85)) {
                if (effects.enemy(player, target) && hit.add(target.getUniqueId())) {
                    plugin.getCleanDamageManager().apply(target, player, 10);
                }
            }
        }
        blade.teleport(position);
        world.spawnParticle(Particle.SONIC_BOOM, position, 1);
        for (int i = 0; i < 6; i++) {
            double angle = ticks * 0.57 + i * Math.PI / 3;
            Vector outward = side.clone().multiply(Math.cos(angle)).add(up.clone().multiply(Math.sin(angle)));
            world.spawnParticle(Particle.SOUL_FIRE_FLAME, position, 0, outward.getX(), outward.getY(), outward.getZ(), 0.19);
        }
    }

    private void finish() {
        blade.remove();
        plugin.getVisualCleanupManager().untrack(blade);
        cancel();
    }
}
