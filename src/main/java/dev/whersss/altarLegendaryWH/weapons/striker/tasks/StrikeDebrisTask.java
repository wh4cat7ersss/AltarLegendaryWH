package dev.whersss.altarLegendaryWH.weapons.striker.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

final class StrikeDebrisTask extends BukkitRunnable {
    private record Shard(BlockDisplay display, Vector velocity) {}
    private final List<Shard> shards = new ArrayList<>();
    private final AltarLegendaryWH plugin;
    private int ticks;

    private StrikeDebrisTask(AltarLegendaryWH plugin) {
        this.plugin = plugin;
    }

    static void scatter(AltarLegendaryWH plugin, Location impact) {
        var task = new StrikeDebrisTask(plugin);
        var random = ThreadLocalRandom.current();
        for (int i = 0; i < 80 && task.shards.size() < 24; i++) {
            double angle = i * 2.4;
            double dx = Math.cos(angle), dz = Math.sin(angle);
            var point = impact.clone().add(dx * random.nextDouble(2, 5), random.nextDouble(-5, 2), dz * random.nextDouble(2, 5));
            if (!point.isChunkLoaded()) continue;
            Block block = point.getBlock();
            if (!block.getType().isSolid() || block.getType().getHardness() < 0) continue;
            var display = impact.getWorld().spawn(point.add(0, 0.6, 0), BlockDisplay.class, e -> {
                e.setBlock(block.getBlockData());
                e.setPersistent(false);
                e.setTeleportDuration(1);
                var pose = e.getTransformation();
                pose.getScale().set(random.nextFloat(0.25f, 0.65f));
                e.setTransformation(pose);
            });
            plugin.getVisualCleanupManager().track(display);
            task.shards.add(new Shard(display, new Vector(dx * 0.55, random.nextDouble(0.4, 1.0), dz * 0.55)));
        }
        if (!task.shards.isEmpty()) task.runTaskTimer(plugin, 1, 1);
    }

    public void run() {
        ticks++;
        shards.removeIf(shard -> {
            var display = shard.display;
            var velocity = shard.velocity;
            Location at = display.getLocation();
            Location next = at.clone().add(velocity);
            if (ticks >= 24 || !display.isValid() || !next.isChunkLoaded()
                    || velocity.getY() < 0 && at.getWorld().rayTraceBlocks(at, velocity, velocity.length(), FluidCollisionMode.NEVER, true) != null) {
                display.remove();
                plugin.getVisualCleanupManager().untrack(display);
                return true;
            }
            next.setYaw(ticks * 12);
            display.teleport(next);
            velocity.multiply(0.97).setY(velocity.getY() - 0.065);
            return false;
        });
        if (shards.isEmpty()) cancel();
    }
}
