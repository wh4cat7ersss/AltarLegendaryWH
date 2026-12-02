package dev.whersss.altarLegendaryWH.weapons.echo.tasks;

import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class EchoShriekTask extends BukkitRunnable {
    private final Player caster;
    private final AbilityEffects effects;
    private final Location origin;
    private final Set<UUID> reached = new HashSet<>();
    private int radius;

    public EchoShriekTask(Player caster, AbilityEffects effects) {
        this.caster = caster;
        this.effects = effects;
        this.origin = caster.getLocation().add(0, 0.15, 0);
    }

    @Override
    public void run() {
        if (!effects.allowed(caster, origin)) {
            cancel();
            return;
        }
        radius++;
        int points = 12 + radius * 2;
        for (int i = 0; i < points; i++) {
            double angle = i * 2 * Math.PI / points;
            double x = Math.cos(angle), z = Math.sin(angle);
            origin.getWorld().spawnParticle(Particle.SCULK_SOUL, origin.getX() + x * (radius - 1),
                    origin.getY(), origin.getZ() + z * (radius - 1), 0, x, 0.12, z, 0.22);
        }
        for (var target : origin.getWorld().getNearbyLivingEntities(origin, radius + 1)) {
            double distance = target.getLocation().distance(origin);
            if (distance > radius || distance < radius - 1.5 || !effects.enemy(caster, target)
                    || !reached.add(target.getUniqueId())) continue;
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 0));
            if (distance <= 7) {
                target.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 200, 0));
                target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 0));
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 1));
            }
        }
        if (radius == 16) cancel();
    }
}
