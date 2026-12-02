package dev.whersss.altarLegendaryWH.utils;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class AbilityEffects {
    private final AltarLegendaryWH plugin;

    public AbilityEffects(AltarLegendaryWH plugin) {
        this.plugin = plugin;
    }

    public boolean allowed(Player player, Location loc) {
        return player.isOnline() && !player.isDead() && player.getWorld().equals(loc.getWorld()) && loc.isChunkLoaded()
                && plugin.getWorldGuardManager().canUseAbilities(player) && plugin.getWorldGuardManager().isLocationAllowed(loc, player);
    }

    public boolean enemy(Player player, LivingEntity target) {
        if (target == player || target.isDead() || target.isInvulnerable() || target instanceof ArmorStand
                || !plugin.getWorldGuardManager().canAffectTarget(player, target)) return false;
        if (!(target instanceof Player other)) return true;
        return other.getGameMode() != GameMode.SPECTATOR && other.getGameMode() != GameMode.CREATIVE
                && !plugin.getFriendManager().isFriend(player.getUniqueId(), other.getUniqueId());
    }

    public void burst(Player player, Location center, double radius, double damage) {
        if (!allowed(player, center)) return;
        center.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, center, 1);
        center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.8f, 0.8f);
        for (LivingEntity target : center.getWorld().getNearbyLivingEntities(center, radius)) {
            if (target.getLocation().distanceSquared(center) <= radius * radius && enemy(player, target)) {
                plugin.getCleanDamageManager().apply(target, player, damage);
            }
        }
    }

    public void beam(Player player, double range, double damage, Particle particle) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection();
        var hit = player.getWorld().rayTrace(eye, direction, range, FluidCollisionMode.NEVER, true, 0.5,
                e -> e instanceof LivingEntity living && enemy(player, living));
        double length = hit == null ? range : hit.getHitPosition().distance(eye.toVector());
        for (double d = 0.5; d <= length; d += 0.75) {
            Location point = eye.clone().add(direction.clone().multiply(d));
            if (!allowed(player, point)) return;
            player.getWorld().spawnParticle(particle, point, 2, 0.06, 0.06, 0.06, 0);
        }
        if (hit != null && hit.getHitEntity() instanceof LivingEntity victim && allowed(player, victim.getLocation())) {
            plugin.getCleanDamageManager().apply(victim, player, damage);
        }
    }
}
