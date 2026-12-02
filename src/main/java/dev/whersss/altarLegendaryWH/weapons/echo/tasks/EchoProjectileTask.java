package dev.whersss.altarLegendaryWH.weapons.echo.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import org.bukkit.FluidCollisionMode;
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
    }

    @Override
    public void run() {
        if (++ticks > 30 || !blade.isValid() || !effects.allowed(player, position) || !effects.allowed(player, position.clone().add(direction.clone().multiply(2)))) {
            finish();
            return;
        }
        var block = world.rayTraceBlocks(position, direction, 2, FluidCollisionMode.NEVER, true);
        double step = block == null ? 2 : block.getHitPosition().distance(position.toVector());
        for (double d = 0; d <= step; d += 0.5) {
            Location at = position.clone().add(direction.clone().multiply(d));
            for (var target : world.getNearbyLivingEntities(at, 0.85)) {
                if (effects.enemy(player, target) && hit.add(target.getUniqueId())) plugin.getCleanDamageManager().apply(target, player, 10);
            }
        }
        position.add(direction.clone().multiply(step));
        position.setYaw(ticks * 30f);
        blade.teleport(position);
        world.spawnParticle(Particle.SCULK_SOUL, position, 3, 0.1, 0.1, 0.1, 0.01);
        if (block != null) {
            effects.burst(player, position, 4, 6);
            finish();
        }
    }

    private void finish() {
        blade.remove();
        plugin.getVisualCleanupManager().untrack(blade);
        cancel();
    }
}
