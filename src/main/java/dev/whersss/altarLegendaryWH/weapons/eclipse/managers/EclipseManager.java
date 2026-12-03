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
            new BukkitRunnable() {
                int age;
                Location shell;

                public void run() {
                    age++;
                    if (age <= 10) {
                        Location feet = player.getLocation();
                        if (feet.getWorld() != position.getWorld() || !effects.allowed(player, feet)) {
                            cancel();
                            return;
                        }
                        boolean grounded = player.isOnGround() || !feet.clone().subtract(0, 0.15, 0).getBlock().isPassable();
                        shell = feet.clone().add(0, grounded ? 2.55 : 0.9, 0);
                        if (age == 10) {
                            solarCaster = player;
                            try {
                                feet.getWorld().createExplosion(feet.clone().add(0, 0.8, 0), 2f, true, true, player);
                            } finally {
                                solarCaster = null;
                            }
                        }
                    }
                    if (!shell.isChunkLoaded() || age > 28) {
                        cancel();
                        return;
                    }
                    if (age % 3 == 1) flameSphere(shell, Math.min(1, 0.58 + age * 0.042));
                }
            }.runTaskTimer(plugin, 1, 1);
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
            for (int i = 0; i < 6; i++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (player.getWorld() == position.getWorld() && effects.allowed(player, player.getLocation())) {
                        new EclipseStarTask(plugin, effects, player).runTaskTimer(plugin, 0, 1);
                    }
                }, i * 3L);
            }
        }
    }

    private static void flameSphere(Location center, double growth) {
        var random = java.util.concurrent.ThreadLocalRandom.current();
        double radius = 2.5 * growth;
        double phase = random.nextDouble(2 * Math.PI);
        // Keep the outline readable from the caster's eye level without stacking latitude rings.
        for (int i = 0; i < 48; i++) {
            double angle = phase + 2 * Math.PI * i / 48;
            flame(center, radius * Math.cos(angle), random.nextDouble(-0.06, 0.06), radius * Math.sin(angle));
        }
        // Rotate and jitter an equal-area spiral so every pulse covers both poles and the far side.
        for (int i = 0; i < 144; i++) {
            double y = 1 - 2 * (i + random.nextDouble()) / 144;
            double angle = phase + i * Math.PI * (3 - Math.sqrt(5)) + random.nextDouble(-0.065, 0.065);
            double distance = radius * random.nextDouble(0.97, 1);
            double horizontal = distance * Math.sqrt(1 - y * y);
            flame(center, horizontal * Math.cos(angle), distance * y, horizontal * Math.sin(angle));
        }
    }

    private static void flame(Location center, double x, double y, double z) {
        center.getWorld().spawnParticle(Particle.FLAME, center.getX() + x, center.getY() + y, center.getZ() + z,
                1, 0, 0, 0, 0, null, true);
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
