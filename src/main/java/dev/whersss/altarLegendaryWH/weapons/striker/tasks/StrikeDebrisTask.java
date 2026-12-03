package dev.whersss.altarLegendaryWH.weapons.striker.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.util.BoundingBox;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashSet;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

final class StrikeDebrisTask extends BukkitRunnable {
    private record Shard(BlockDisplay display, Vector velocity, Vector3f axis, float spin) {}
    private final List<Shard> shards = new ArrayList<>();
    private final AltarLegendaryWH plugin;
    private int ticks;

    private StrikeDebrisTask(AltarLegendaryWH plugin) {
        this.plugin = plugin;
    }

    static void scatter(AltarLegendaryWH plugin, Location impact) {
        var task = new StrikeDebrisTask(plugin);
        var random = ThreadLocalRandom.current();
        var sampled = new HashSet<org.bukkit.block.Block>();
        for (int i = 0; i < 90 && task.shards.size() < 24; i++) {
            double angle = random.nextDouble(Math.PI * 2);
            double distance = random.nextDouble(2, 6);
            double dx = Math.cos(angle), dz = Math.sin(angle);
            Location point = impact.clone().add(dx * distance, 4, dz * distance);
            if (!point.isChunkLoaded()) continue;
            var ground = point.getBlock();
            for (int depth = 0; depth < 15 && ground.isPassable(); depth++) ground = ground.getRelative(0, -1, 0);
            if (!ground.getType().isOccluding() || ground.getType().getHardness() < 0 || !sampled.add(ground)) continue;
            Location start = ground.getLocation().add(0.5, 1.53, 0.5);
            if (blocked(start, new Quaternionf())) continue;
            var data = ground.getBlockData();
            var display = impact.getWorld().spawn(start, BlockDisplay.class, e -> {
                e.setBlock(data);
                e.setPersistent(false);
                e.setTeleportDuration(1);
                e.setInterpolationDuration(1);
                var pose = e.getTransformation();
                pose.getTranslation().set(-0.5f);
                e.setTransformation(pose);
            });
            plugin.getVisualCleanupManager().track(display);
            double speed = random.nextDouble(0.35, 0.85);
            var axis = new Vector3f(random.nextFloat(-1, 1), 1, random.nextFloat(-1, 1)).normalize();
            task.shards.add(new Shard(display, new Vector(dx * speed, random.nextDouble(0.55, 1.2), dz * speed),
                    axis, random.nextFloat(-0.14f, 0.14f)));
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
            var rotation = new Quaternionf().rotationAxis(ticks * shard.spin, shard.axis);
            if (ticks >= 60 || !display.isValid() || blocked(at.clone().add(velocity.clone().multiply(0.5)), rotation)
                    || blocked(next, rotation)) {
                display.remove();
                plugin.getVisualCleanupManager().untrack(display);
                return true;
            }
            var pose = display.getTransformation();
            pose.getLeftRotation().set(rotation);
            pose.getTranslation().set(-0.5f);
            rotation.transform(pose.getTranslation());
            display.setInterpolationDelay(0);
            display.setTransformation(pose);
            display.teleport(next);
            velocity.multiply(0.98);
            velocity.setY(velocity.getY() - 0.065);
            return false;
        });
        if (shards.isEmpty()) cancel();
    }

    private static boolean blocked(Location center, Quaternionf rotation) {
        World world = center.getWorld();
        // The turning cube's corners extend past a fixed one-block axis-aligned box.
        var half = rotation.transform(new Vector3f(0.5f, 0, 0)).absolute()
                .add(rotation.transform(new Vector3f(0, 0.5f, 0)).absolute())
                .add(rotation.transform(new Vector3f(0, 0, 0.5f)).absolute());
        var box = BoundingBox.of(center, half.x, half.y, half.z);
        for (int x = (int) Math.floor(box.getMinX()); x <= (int) Math.floor(box.getMaxX()); x++) {
            for (int z = (int) Math.floor(box.getMinZ()); z <= (int) Math.floor(box.getMaxZ()); z++) {
                if (!world.isChunkLoaded(x >> 4, z >> 4)) return true;
                for (int y = (int) Math.floor(box.getMinY()); y <= (int) Math.floor(box.getMaxY()); y++) {
                    if (y < world.getMinHeight() || y >= world.getMaxHeight()) return true;
                    var block = world.getBlockAt(x, y, z);
                    if (!block.isPassable() && block.getCollisionShape().overlaps(box.clone().shift(-x, -y, -z))) return true;
                }
            }
        }
        return false;
    }
}
