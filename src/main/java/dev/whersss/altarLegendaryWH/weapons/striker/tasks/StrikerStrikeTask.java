package dev.whersss.altarLegendaryWH.weapons.striker.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.function.Consumer;

public final class StrikerStrikeTask extends BukkitRunnable {
    private static final int SHRINK_START = 46;
    private static final int SHRINK_TICKS = 11;
    private static final int WHITE_START = SHRINK_START + SHRINK_TICKS + 1;
    private static final int IMPACT_TICK = WHITE_START + 3;
    private static final int WHITE_HALF = 11;
    private static final int WHITE_END = WHITE_START + 2 * WHITE_HALF;
    private final AltarLegendaryWH plugin;
    private final AbilityEffects effects;
    private final Player caster;
    private final Location impact;
    private final Location middle;
    private final int bottom;
    private final int top;
    private final Consumer<Location> explode;
    private ItemDisplay red;
    private ItemDisplay flash;
    private int age;

    public StrikerStrikeTask(AltarLegendaryWH plugin, AbilityEffects effects, Player caster, Location impact, Consumer<Location> explode) {
        this.plugin = plugin;
        this.effects = effects;
        this.caster = caster;
        this.impact = impact;
        this.explode = explode;
        bottom = Math.max(impact.getWorld().getMinHeight(), Math.min(-32, impact.getBlockY()));
        top = Math.min(impact.getWorld().getMaxHeight() - 1, impact.getBlockY() + 128);
        middle = impact.clone();
        middle.setYaw(0);
        middle.setPitch(0);
        middle.setY((bottom + top) * 0.5);
    }

    private ItemDisplay beam(Material material, int model) {
        var item = new ItemStack(material);
        item.editMeta(meta -> meta.setCustomModelData(model));
        var display = middle.getWorld().spawn(middle, ItemDisplay.class, entity -> {
            entity.setPersistent(false);
            entity.setItemStack(item);
            entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.NONE);
            entity.setBrightness(new Display.Brightness(15, 15));
            entity.setViewRange(6);
            entity.setInterpolationDuration(1);
            pose(entity, 0.02, 0);
        });
        plugin.getVisualCleanupManager().track(display);
        return display;
    }

    private void pose(ItemDisplay display, double width, double angle) {
        var transform = display.getTransformation();
        transform.getLeftRotation().rotationY((float) angle);
        transform.getScale().set((float) width, top - bottom, (float) width);
        display.setInterpolationDelay(0);
        display.setTransformation(transform);
    }

    private void corners(double width, double angle) {
        double half = width / 2;
        for (int ix : new int[]{-1, 1}) {
            for (int iz : new int[]{-1, 1}) {
                double x = middle.getX() + half * (ix * Math.cos(angle) + iz * Math.sin(angle));
                double z = middle.getZ() + half * (iz * Math.cos(angle) - ix * Math.sin(angle));
                int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
                var world = impact.getWorld();
                if (!world.isChunkLoaded(bx >> 4, bz >> 4)) continue;
                double surface = impact.getY();
                int start = Math.min(world.getMaxHeight() - 1, impact.getBlockY() + 3);
                int end = Math.max(world.getMinHeight(), impact.getBlockY() - 6);
                for (int y = start; y >= end; y--) {
                    var block = world.getBlockAt(bx, y, bz);
                    if (!block.isPassable()) {
                        surface = block.getBoundingBox().getMaxY();
                        break;
                    }
                }
                for (int i = 0; i < 26; i++) {
                    world.spawnParticle(Particle.ELECTRIC_SPARK, x, surface + 0.04 + i * 0.15, z, 1, 0, 0, 0, 0);
                }
            }
        }
    }

    @Override
    public void run() {
        if (!effects.allowed(caster, impact)) {
            remove(red);
            remove(flash);
            cancel();
            return;
        }
        if (age == 0) {
            red = beam(Material.RED_CONCRETE, 1);
            impact.getWorld().playSound(impact, Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 2, 0.65f);
        }
        if (age < WHITE_START) {
            double width = age <= SHRINK_START ? 8 * Math.min(1, (age + 0.1) / 22.0)
                    : Math.max(0.02, 8.0 * (WHITE_START - 1 - age) / SHRINK_TICKS);
            double angle = age * 0.048;
            pose(red, width, angle);
            if ((age & 1) == 0) corners(width, angle);
        } else if (age == WHITE_START) {
            remove(red);
            red = null;
            flash = beam(Material.CLAY_BALL, 5);
        }
        if (flash != null) {
            if (age >= WHITE_END) {
                remove(flash);
                flash = null;
            } else {
                int t = age - WHITE_START;
                double width = Math.max(0.02, 10.0 * Math.min(t, WHITE_END - age) / WHITE_HALF);
                pose(flash, width, WHITE_START * 0.048 + t * 0.014);
            }
        }
        if (age == IMPACT_TICK) StrikeDebrisTask.scatter(plugin, impact);
        if (age >= IMPACT_TICK) {
            // Propagate above and below the mark together. Bound native explosions per server tick.
            int first = (age - IMPACT_TICK) * 3;
            for (int tier = first; tier < first + 3; tier++) {
                int up = impact.getBlockY() + 3 * tier, down = impact.getBlockY() - 3 * tier;
                if (up <= top) blastTier(up, tier);
                if (tier != 0 && down >= bottom) blastTier(down, tier);
            }
            if (age >= WHITE_END && impact.getBlockY() + 3 * first > top
                    && impact.getBlockY() - 3 * first < bottom) { cancel(); return; }
        }
        age++;
    }

    private void blastTier(int y, int tier) {
        for (int i = 0; i < 3; i++) {
            double angle = tier * Math.PI / 3 + i * 2 * Math.PI / 3;
            Location at = impact.clone().add(1.35 * Math.cos(angle), 0, 1.35 * Math.sin(angle));
            at.setY(y + 0.5);
            if (effects.allowed(caster, at)) explode.accept(at);
        }
    }

    private void remove(ItemDisplay display) {
        if (display != null) {
            display.remove();
            plugin.getVisualCleanupManager().untrack(display);
        }
    }
}
