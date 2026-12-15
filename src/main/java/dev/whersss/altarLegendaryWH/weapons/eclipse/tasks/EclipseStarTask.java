package dev.whersss.altarLegendaryWH.weapons.eclipse.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Sound;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public final class EclipseStarTask extends BukkitRunnable {
    private final AltarLegendaryWH plugin;
    private final AbilityEffects effects;
    private final Player caster;
    private final Location position;
    private final TextDisplay star;
    private final Vector direction;
    private final double radius;
    private final double damage;
    private int ticks;

    public EclipseStarTask(AltarLegendaryWH plugin, AbilityEffects effects, Player caster, double radius, double damage) {
        this.plugin = plugin;
        this.effects = effects;
        this.caster = caster;
        this.radius = radius;
        this.damage = damage;
        position = caster.getEyeLocation();
        direction = position.getDirection();
        star = display(plugin, position);
        position.getWorld().playSound(position, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1.5f);
    }

    private static TextDisplay display(AltarLegendaryWH plugin, Location position) {
        var star = position.getWorld().spawn(position, TextDisplay.class, item -> {
            item.setPersistent(false);
            item.text(Component.text("\uE810", net.kyori.adventure.text.format.TextColor.color(0xFFFF00)));
            item.setDefaultBackground(false);
            item.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
            item.setShadowed(false);
            var transform = item.getTransformation();
            transform.getScale().set(2.8f);
            item.setTransformation(transform);
            item.setBillboard(Display.Billboard.CENTER);
            item.setBrightness(new Display.Brightness(15, 15));
            item.setTeleportDuration(1);
        });
        plugin.getVisualCleanupManager().track(star);
        return star;
    }

    public static void leaveTrail(AltarLegendaryWH plugin, Location position) {
        var star = display(plugin, position);
        var random = java.util.concurrent.ThreadLocalRandom.current();
        var drift = new Vector(random.nextDouble(-0.09, 0.09), random.nextDouble(0.06, 0.16),
                random.nextDouble(-0.09, 0.09));
        new BukkitRunnable() {
            int age;
            public void run() {
                position.add(drift);
                drift.setY(drift.getY() - 0.018);
                if (++age > 16 || !star.isValid() || !position.isChunkLoaded() || !position.getBlock().isPassable()) {
                    remove(plugin, star);
                    cancel();
                    return;
                }
                star.teleport(position);
            }
        }.runTaskTimer(plugin, 1, 1);
    }

    private static void remove(AltarLegendaryWH plugin, TextDisplay star) {
        star.remove();
        plugin.getVisualCleanupManager().untrack(star);
    }

    public void run() {
        Location next = position.clone().add(direction.clone().multiply(1.6));
        if (++ticks <= 32 && star.isValid() && effects.allowed(caster, position) && effects.allowed(caster, next)) {
            var hit = position.getWorld().rayTrace(position, direction, 1.6, FluidCollisionMode.NEVER, true, 0.35,
                    entity -> entity instanceof LivingEntity living && effects.enemy(caster, living));
            if (hit == null) {
                position.add(direction.clone().multiply(1.6));
                star.teleport(position);
                return;
            }
            effects.burst(caster, hit.getHitPosition().toLocation(position.getWorld()), radius, damage);
        }
        remove(plugin, star);
        cancel();
    }
}
