package dev.whersss.altarLegendaryWH.weapons.eclipse.managers;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.managers.PlayerVisibilityManager;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.weapons.eclipse.tasks.EclipseStarTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public final class EclipseManager {
    private final AltarLegendaryWH plugin;
    private final AbilityCooldowns cooldowns;
    private final AbilityEffects effects;
    private final PlayerVisibilityManager visibility;

    public EclipseManager(AltarLegendaryWH plugin, PlayerVisibilityManager visibility) {
        this.plugin = plugin;
        this.visibility = visibility;
        cooldowns = new AbilityCooldowns(plugin);
        effects = new AbilityEffects(plugin);
    }

    public void resetCooldowns(Player player) {
        cooldowns.reset(player);
    }

    public void cast(Player player) {
        if (!effects.allowed(player, player.getLocation())) return;
        boolean day = player.getWorld().isDayTime();
        Location position = player.getLocation();
        if (day && !player.isSneaking()) {
            if (!cooldowns.use(player, "eclipse.leap.cooldown", 30)) return;
            player.swingMainHand();
            player.setVelocity(position.getDirection().normalize().multiply(1.7));
            player.getWorld().playSound(position, Sound.ITEM_TRIDENT_RIPTIDE_2, 1, 1.2f);
            new BukkitRunnable() {
                Location previous = position;
                int ticks;

                public void run() {
                    Location next = player.getLocation();
                    if (++ticks > 100 || !effects.allowed(player, next) || next.getWorld() != previous.getWorld()
                            || previous.distanceSquared(next) > 64 || ticks > 5 && player.isOnGround()) {
                        cancel();
                        return;
                    }
                    if (next.distanceSquared(previous) >= 0.015) {
                        var random = java.util.concurrent.ThreadLocalRandom.current();
                        Location origin = previous.clone().add(random.nextDouble(-0.25, 0.25),
                                0.7, random.nextDouble(-0.25, 0.25));
                        EclipseStarTask.leaveTrail(plugin, origin);
                        previous = next;
                    }
                }
            }.runTaskTimer(plugin, 1, 1);
        } else if (day) {
            if (!cooldowns.use(player, "eclipse.inferno.cooldown", 40)) return;
            player.getWorld().playSound(position, Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 1, 1.4f);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.getWorld() != position.getWorld() || !effects.allowed(player, player.getLocation())) return;
                Location center = player.getLocation().add(0, 0.8, 0);
                for (int i = 0; i < 160; i++) {
                    double y = 1 - 2 * (i + 0.5) / 160;
                    double ring = Math.sqrt(1 - y * y);
                    double theta = i * Math.PI * (3 - Math.sqrt(5));
                    center.getWorld().spawnParticle(Particle.FLAME, center.getX() + 2.5 * ring * Math.cos(theta),
                            center.getY() + 2.5 * y, center.getZ() + 2.5 * ring * Math.sin(theta), 1, 0, 0, 0, 0);
                }
                solarCaster = player;
                try {
                    center.getWorld().createExplosion(center, 2f, true, true, player);
                } finally {
                    solarCaster = null;
                }
            }, 10);
        } else if (player.isSneaking()) {
            if (!cooldowns.use(player, "eclipse.shadows.cooldown", 30)) return;
            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 80, 0, false, false));
            visibility.cloak(player, 80);
            player.getWorld().playSound(position, Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1, 1);
            Location center = position.add(0, 0.9, 0);
            for (int i = 0; i < 48; i++) {
                double y = 1 - 2 * (i + 0.5) / 48;
                double ring = Math.sqrt(1 - y * y);
                double theta = i * Math.PI * (3 - Math.sqrt(5));
                player.getWorld().spawnParticle(Particle.LARGE_SMOKE, center, 0, ring * Math.cos(theta),
                        y, ring * Math.sin(theta), 0.22);
            }
        } else if (cooldowns.use(player, "eclipse.stars.cooldown", 40)) {
            player.getWorld().playSound(position, Sound.ENTITY_BLAZE_SHOOT, 1, 1.6f);
            var config = plugin.getWeaponsConfig();
            int count = Math.clamp(config.getInt("eclipse.stars.count", 6), 1, 32);
            double radius = Math.clamp(config.getDouble("eclipse.stars.radius", 2.5), 0.1, 32);
            double damage = Math.max(0, config.getDouble("eclipse.stars.damage", 2.0));
            for (int i = 0; i < count; i++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (player.getWorld() == position.getWorld() && effects.allowed(player, player.getLocation())) {
                        new EclipseStarTask(plugin, effects, player, radius, damage).runTaskTimer(plugin, 0, 1);
                    }
                }, i * 3L);
            }
        }
    }

    // Bukkit delivers the native explosion events synchronously during createExplosion.
    private Player solarCaster;

    public boolean solarExplosionActive() {
        return solarCaster != null;
    }

    public boolean shieldSolarTarget(LivingEntity target) {
        return solarCaster != null && !effects.enemy(solarCaster, target);
    }

    public boolean shieldSolarBlock(Block block) {
        return solarCaster != null && !plugin.getWorldGuardManager().isLocationAllowed(block.getLocation(), solarCaster);
    }
}
