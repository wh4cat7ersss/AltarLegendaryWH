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
    private static final int IMPACT_TICK = 50;
    private static final int CROSSFADE_TICKS = 13;
    private static final int END_TICK = IMPACT_TICK + 2 * CROSSFADE_TICKS;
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
                for (int y = bottom; y <= top; y += 3) {
                    middle.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, x, y, z, 1, 0, 0, 0, 0);
                }
            }
        }
    }

    @Override
    public void run() {
        if (!effects.allowed(caster, impact) || age >= END_TICK) {
            remove(red);
            remove(flash);
            cancel();
            return;
        }
        if (age == 0) {
            red = beam(Material.RED_CONCRETE, 1);
            impact.getWorld().playSound(impact, Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 2, 0.65f);
        }
        if (age == IMPACT_TICK) {
            flash = beam(Material.CLAY_BALL, 5);
            StrikeDebrisTask.scatter(plugin, impact);
            for (int y = bottom; y <= top; y += 3) {
                Location at = impact.clone();
                at.setY(y + 0.5);
                if (effects.allowed(caster, at)) explode.accept(at);
            }
        }
        int elapsed = age - IMPACT_TICK;
        if (elapsed < CROSSFADE_TICKS) {
            double width = elapsed < 0 ? 8 * Math.min(1, (age + 0.1) / 26.0)
                    : 8 * (1 - (double) elapsed / CROSSFADE_TICKS);
            double angle = age * 0.048;
            pose(red, width, angle);
            if ((age & 1) == 0) corners(width, angle);
        } else if (elapsed == CROSSFADE_TICKS) {
            remove(red);
            red = null;
        }
        if (flash != null) {
            double width = 10.0 * Math.min(elapsed, END_TICK - age) / CROSSFADE_TICKS;
            pose(flash, Math.max(0.02, width), IMPACT_TICK * 0.048 + elapsed * 0.014);
        }
        age++;
    }

    private void remove(ItemDisplay display) {
        if (display != null) {
            display.remove();
            plugin.getVisualCleanupManager().untrack(display);
        }
    }
}
