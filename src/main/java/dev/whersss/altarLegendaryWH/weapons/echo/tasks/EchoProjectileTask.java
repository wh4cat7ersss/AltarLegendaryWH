package dev.whersss.altarLegendaryWH.weapons.echo.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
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
        if (++ticks > 30 || !blade.isValid() || !effects.allowed(player, position)) {
            finish();
            return;
        }
        var blocks = new LinkedHashSet<Block>();
        for (int step = 0; step < 4; step++) {
            position.add(direction.clone().multiply(0.5));
            if (!effects.allowed(player, position)) {
                finish();
                return;
            }
            Block center = position.getBlock();
            for (var face : BlockFace.values()) {
                if (!face.isCartesian() && face != BlockFace.SELF) continue;
                int x = center.getX() + face.getModX(), z = center.getZ() + face.getModZ();
                if (world.isChunkLoaded(x >> 4, z >> 4)) {
                    var block = center.getRelative(face);
                    if (block.getType().isSolid()) blocks.add(block);
                }
            }
            for (var target : world.getNearbyLivingEntities(position, 0.85)) {
                if (effects.enemy(player, target) && hit.add(target.getUniqueId())) {
                    plugin.getCleanDamageManager().apply(target, player, 10);
                }
            }
        }
        effects.breakBlocks(player, position, new ArrayList<>(blocks));
        blade.teleport(position);
        world.spawnParticle(Particle.SONIC_BOOM, position, 1);
        world.spawnParticle(Particle.SOUL_FIRE_FLAME, position, 6, 0.22, 0.22, 0.22, 0.015);
    }

    private void finish() {
        blade.remove();
        plugin.getVisualCleanupManager().untrack(blade);
        cancel();
    }
}
