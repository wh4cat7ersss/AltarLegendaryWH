package dev.whersss.altarLegendaryWH.weapons.striker.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.utils.OrbitalCraterTask;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public final class StrikerStrikeTask extends BukkitRunnable {
    private final AltarLegendaryWH plugin;
    private final AbilityEffects effects;
    private final Player player;
    private final Location position;
    private final boolean orbital;
    private final List<BlockDisplay> charges = new ArrayList<>();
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
        var world = position.getWorld();
        if (!orbital) {
            Location drill = position.clone().subtract(0, strikes * 2, 0);
            if (strikes == 0) {
                for (int i = 1; i <= 5; i++) spawnCharge(position.clone().add(0, i * 2, 0));
                for (double y = position.getY(); y < Math.min(world.getMaxHeight(), position.getY() + 80); y += 1.5) {
                    world.spawnParticle(Particle.END_ROD, position.getX(), y, position.getZ(), 3, 0.2, 0.2, 0.2, 0);
                }
            }
            if (drill.getBlockY() < world.getMinHeight() || !effects.allowed(player, drill)) {
                cancel();
                return;
            }
            var blocks = new ArrayList<Block>();
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    if (x * x + z * z > 5) continue;
                    for (int y = -1; y <= 1; y++) {
                        Location at = drill.clone().add(x, y, z);
                        if (at.getBlockY() >= world.getMinHeight() && at.isChunkLoaded()) blocks.add(at.getBlock());
                    }
                }
            }
            for (int i = 0; i < charges.size(); i++) charges.get(i).teleport(drill.clone().add(0, i * 2, 0));
            effects.breakBlocks(player, drill, blocks);
            effects.burst(player, drill, 3.5, 8);
            if (++strikes == 12) cancel();
            return;
        }
        // Concentric rings descend on the arrow mark before the crater opens.
        double height = 36 - strikes * 4;
        for (int ring = 1; ring <= 3; ring++) {
            double radius = ring * 3.5;
            for (int i = 0; i < ring * 12; i++) {
                double angle = 2 * Math.PI * i / (ring * 12) + strikes * 0.16;
                if (i % 3 == 0) {
                    var point = position.clone().add(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
                    if (strikes == 0) spawnCharge(point);
                    else charges.get(2 * (ring - 1) * ring + i / 3).teleport(point);
                }
                world.spawnParticle(Particle.FLAME, position.getX() + Math.cos(angle) * radius,
                        position.getY() + height, position.getZ() + Math.sin(angle) * radius, 1, 0, 0, 0, 0);
            }
        }
        if (++strikes == 10) {
            effects.burst(player, position, 16, 100);
            new OrbitalCraterTask(plugin, player, position, 16).runTaskTimer(plugin, 0, 1);
            cancel();
        }
    }

    private void spawnCharge(Location at) {
        var charge = at.getWorld().spawn(at, BlockDisplay.class, display -> {
            display.setPersistent(false);
            display.setBlock(Material.TNT.createBlockData());
            display.setBrightness(new Display.Brightness(15, 15));
            display.setTeleportDuration(3);
        });
        plugin.getVisualCleanupManager().track(charge);
        charges.add(charge);
    }

    @Override
    public synchronized void cancel() {
        for (var charge : charges) {
            charge.remove();
            plugin.getVisualCleanupManager().untrack(charge);
        }
        charges.clear();
        super.cancel();
    }
}
