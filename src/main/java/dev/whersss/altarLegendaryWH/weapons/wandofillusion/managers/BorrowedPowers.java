package dev.whersss.altarLegendaryWH.weapons.wandofillusion.managers;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.weapons.wandofillusion.listeners.BorrowedAttackListener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.Vector;

import java.util.function.BooleanSupplier;

final class BorrowedPowers {
    private final AltarLegendaryWH plugin;
    private final AbilityEffects effects;
    private final AbilityCooldowns cooldowns;
    private final NamespacedKey ownerKey;

    BorrowedPowers(AltarLegendaryWH plugin, AbilityEffects effects, AbilityCooldowns cooldowns) {
        this.plugin = plugin;
        this.effects = effects;
        this.cooldowns = cooldowns;
        ownerKey = new NamespacedKey(plugin, "borrowed_attack_owner");
        plugin.getServer().getPluginManager().registerEvents(new BorrowedAttackListener(ownerKey, effects, plugin), plugin);
    }

    void cast(Player player, EntityType type, BooleanSupplier wearingForm) {
        switch (type) {
            case WITHER -> shot(player, WitherSkull.class, 1.15, Sound.ENTITY_WITHER_SHOOT);
            case GHAST -> shot(player, LargeFireball.class, 0.9, Sound.ENTITY_GHAST_SHOOT);
            case ENDER_DRAGON -> shot(player, DragonFireball.class, 0.85, Sound.ENTITY_ENDER_DRAGON_SHOOT);
            case BREEZE -> shot(player, BreezeWindCharge.class, 1.2, Sound.ENTITY_BREEZE_SHOOT);
            case DROWNED -> shot(player, Trident.class, 2, Sound.ENTITY_DROWNED_SHOOT);
            case LLAMA, TRADER_LLAMA -> shot(player, LlamaSpit.class, 1.5, Sound.ENTITY_LLAMA_SPIT);
            case SNOW_GOLEM -> shot(player, Snowball.class, 1.6, Sound.ENTITY_SNOW_GOLEM_SHOOT);
            case BLAZE -> {
                if (!ready(player)) return;
                fire(player, SmallFireball.class, 0.95, Sound.ENTITY_BLAZE_SHOOT);
                for (int delay : new int[]{5, 10}) plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    if (wearingForm.getAsBoolean() && effects.allowed(player, player.getLocation()))
                        fire(player, SmallFireball.class, 0.95, Sound.ENTITY_BLAZE_SHOOT);
                }, delay);
            }
            case SKELETON, STRAY, BOGGED, PARCHED, PILLAGER, PIGLIN -> {
                if (!ready(player)) return;
                Arrow arrow = fire(player, Arrow.class, 2.6, type == EntityType.PILLAGER || type == EntityType.PIGLIN
                        ? Sound.ITEM_CROSSBOW_SHOOT : Sound.ENTITY_SKELETON_SHOOT);
                if (type == EntityType.STRAY) arrow.addCustomEffect(effect(PotionEffectType.SLOWNESS, 160), true);
                if (type == EntityType.BOGGED) arrow.addCustomEffect(effect(PotionEffectType.POISON, 80), true);
                if (type == EntityType.PARCHED) arrow.addCustomEffect(effect(PotionEffectType.WEAKNESS, 160), true);
            }
            case WITCH -> {
                if (!ready(player)) return;
                var potion = new ItemStack(Material.SPLASH_POTION);
                potion.editMeta(PotionMeta.class, m -> m.setBasePotionType(PotionType.HARMING));
                fire(player, SplashPotion.class, 0.95, Sound.ENTITY_WITCH_THROW).setItem(potion);
            }
            case SHULKER -> {
                LivingEntity target = target(player, 24);
                if (target != null && ready(player))
                    fire(player, ShulkerBullet.class, 0.4, Sound.ENTITY_SHULKER_SHOOT).setTarget(target);
            }
            case WARDEN -> {
                if (!ready(player)) return;
                sound(player, Sound.ENTITY_WARDEN_SONIC_CHARGE);
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    if (wearingForm.getAsBoolean() && effects.allowed(player, player.getLocation())) sonicBoom(player);
                }, 16);
            }
            case GUARDIAN, ELDER_GUARDIAN -> {
                if (!ready(player)) return;
                sound(player, Sound.ENTITY_GUARDIAN_ATTACK);
                effects.beam(player, 24, type == EntityType.ELDER_GUARDIAN ? 9 : 6, Particle.BUBBLE);
                if (type == EntityType.ELDER_GUARDIAN) {
                    var target = target(player, 24);
                    if (target != null) target.addPotionEffect(effect(PotionEffectType.MINING_FATIGUE, 160));
                }
            }
            case EVOKER, ILLUSIONER -> fangs(player, type);
            case ENDERMAN -> {
                var block = player.getTargetBlockExact(24);
                if (block == null) return;
                Location dest = block.getLocation().add(0.5, 1, 0.5);
                dest.setDirection(player.getEyeLocation().getDirection());
                if (dest.getBlock().isPassable() && dest.clone().add(0, 1, 0).getBlock().isPassable()
                        && effects.allowed(player, dest) && ready(player)) {
                    sound(player, Sound.ENTITY_ENDERMAN_TELEPORT);
                    player.teleport(dest);
                }
            }
            case CREEPER -> {
                if (ready(player)) effects.burst(player, player.getLocation(), 5, 8);
            }
            case RAVAGER -> {
                if (!ready(player)) return;
                sound(player, Sound.ENTITY_RAVAGER_ROAR);
                Location at = player.getLocation();
                for (LivingEntity enemy : player.getWorld().getNearbyLivingEntities(at, 4)) {
                    if (!effects.enemy(player, enemy)) continue;
                    enemy.damage(6, player);
                    Vector push = enemy.getLocation().toVector().subtract(at.toVector());
                    if (push.lengthSquared() > 0.001) enemy.setVelocity(push.normalize().multiply(1.35).setY(0.35));
                }
            }
            case IRON_GOLEM, GOAT, HOGLIN, ZOGLIN, FROG, CAVE_SPIDER, BEE, HUSK, CAMEL_HUSK, WITHER_SKELETON ->
                    melee(player, type);
            case PUFFERFISH, SQUID, GLOW_SQUID -> {
                if (!ready(player)) return;
                var at = player.getLocation();
                boolean spikes = type == EntityType.PUFFERFISH;
                player.getWorld().spawnParticle(spikes ? Particle.CRIT : type == EntityType.SQUID ? Particle.SQUID_INK : Particle.GLOW_SQUID_INK,
                        at.clone().add(0, 0.8, 0), 40, 0.9, 0.45, 0.9, 0.08);
                sound(player, spikes ? Sound.ENTITY_PUFFER_FISH_STING : Sound.ENTITY_SQUID_SQUIRT);
                for (var enemy : player.getWorld().getNearbyLivingEntities(at, 3))
                    if (effects.enemy(player, enemy)) enemy.addPotionEffect(effect(spikes ? PotionEffectType.POISON : PotionEffectType.BLINDNESS, 60));
            }
            case DOLPHIN -> {
                if (!ready(player)) return;
                player.addPotionEffect(effect(PotionEffectType.DOLPHINS_GRACE, 160));
                sound(player, Sound.ENTITY_DOLPHIN_SPLASH);
            }
            case ARMADILLO -> {
                if (!ready(player)) return;
                sound(player, Sound.ENTITY_ARMADILLO_ROLL);
                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 2));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 4));
            }
            case AXOLOTL -> {
                if (!player.isInWater() || !ready(player)) return;
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 0));
                sound(player, Sound.ENTITY_AXOLOTL_IDLE_WATER);
            }
            case NAUTILUS, ZOMBIE_NAUTILUS -> {
                if (player.isInWater() && ready(player))
                    player.setVelocity(player.getEyeLocation().getDirection().multiply(1.8));
            }
            case SPIDER -> {
                Location at = player.getLocation();
                boolean wall = false;
                for (var face : java.util.List.of(org.bukkit.block.BlockFace.NORTH, org.bukkit.block.BlockFace.SOUTH,
                        org.bukkit.block.BlockFace.WEST, org.bukkit.block.BlockFace.EAST))
                    if (!at.getBlock().getRelative(face).isPassable()) wall = true;
                if (wall && ready(player)) player.setVelocity(player.getVelocity().setY(0.9));
            }
            case CAMEL, RABBIT, SLIME, MAGMA_CUBE, PHANTOM, FOX, HORSE, DONKEY, MULE, SKELETON_HORSE, ZOMBIE_HORSE -> {
                if (!ready(player)) return;
                var velocity = player.getEyeLocation().getDirection().multiply(type == EntityType.CAMEL ? 1.9 : 0.95);
                if (type != EntityType.PHANTOM) velocity.setY(type == EntityType.CAMEL ? 0.42 : 0.82);
                player.setVelocity(velocity);
            }
            default -> player.sendActionBar(Component.text(plugin.tr("У этого облика нет активной способности.",
                    "This form has no active ability."), NamedTextColor.GRAY));
        }
    }

    private boolean ready(Player p) { return cooldowns.useSilently(p, "wand-of-illusion.power.cooldown", 1); }

    private static void sound(Player p, Sound sound) { p.getWorld().playSound(p.getLocation(), sound, 1, 1); }

    private static PotionEffect effect(PotionEffectType type, int ticks) { return new PotionEffect(type, ticks, 0); }

    private void shot(Player p, Class<? extends Projectile> type, double speed, Sound sound) {
        if (ready(p)) fire(p, type, speed, sound);
    }

    private <T extends Projectile> T fire(Player p, Class<T> type, double speed, Sound sound) {
        sound(p, sound);
        Vector velocity = p.getEyeLocation().getDirection().multiply(speed);
        return p.launchProjectile(type, velocity, projectile -> {
            mark(projectile, p);
            if (projectile instanceof AbstractArrow arrow) arrow.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
        });
    }

    private void mark(Entity attack, Player p) {
        attack.setPersistent(false);
        attack.getPersistentDataContainer().set(ownerKey, PersistentDataType.STRING, p.getUniqueId().toString());
    }

    private LivingEntity target(Player p, double range) {
        Location eye = p.getEyeLocation();
        var hit = p.getWorld().rayTrace(eye, eye.getDirection(), range, FluidCollisionMode.NEVER, true, 0.25,
                e -> e instanceof LivingEntity living && effects.enemy(p, living));
        return hit != null && hit.getHitEntity() instanceof LivingEntity living ? living : null;
    }

    private void sonicBoom(Player p) {
        Location eye = p.getEyeLocation();
        Vector direction = eye.getDirection();
        var hit = p.getWorld().rayTraceEntities(eye, direction, 24, 0.6,
                e -> e instanceof LivingEntity living && effects.enemy(p, living));
        double length = hit == null ? 24 : hit.getHitPosition().distance(eye.toVector());
        sound(p, Sound.ENTITY_WARDEN_SONIC_BOOM);
        for (double d = 0.5; d <= length; d += 1) {
            Location pos = eye.clone().add(direction.clone().multiply(d));
            if (!effects.allowed(p, pos)) return;
            p.getWorld().spawnParticle(Particle.SONIC_BOOM, pos, 1);
        }
        if (hit != null && hit.getHitEntity() instanceof LivingEntity victim && effects.allowed(p, victim.getLocation())) {
            victim.damage(10, DamageSource.builder(DamageType.SONIC_BOOM).withCausingEntity(p).withDirectEntity(p).build());
            victim.setVelocity(victim.getVelocity().add(direction.multiply(0.65)));
        }
    }

    private void fangs(Player p, EntityType type) {
        LivingEntity victim = target(p, 24);
        var block = victim == null ? p.getTargetBlockExact(24) : null;
        if (victim == null && block == null) return;
        Location point = victim == null ? block.getLocation().add(0.5, 1, 0.5) : victim.getLocation();
        if (!effects.allowed(p, point) || !ready(p)) return;
        sound(p, type == EntityType.ILLUSIONER ? Sound.ENTITY_ILLUSIONER_CAST_SPELL : Sound.ENTITY_EVOKER_CAST_SPELL);
        for (int i = 0; i < 7; i++) {
            double angle = (i - 1) * Math.PI / 3;
            Location fang = point.clone();
            if (i > 0) fang.add(1.3 * Math.cos(angle), 0, 1.3 * Math.sin(angle));
            if (!effects.allowed(p, fang)) continue;
            var ground = fang.getWorld().rayTraceBlocks(fang.clone().add(0, 1, 0), new Vector(0, -1, 0), 5, FluidCollisionMode.NEVER, true);
            if (ground == null) continue;
            fang.setY(ground.getHitPosition().getY());
            int delay = i == 0 ? 0 : 4;
            fang.getWorld().spawn(fang, EvokerFangs.class, f -> {
                f.setOwner(p);
                f.setAttackDelay(delay);
                mark(f, p);
            });
        }
    }

    private void melee(Player p, EntityType type) {
        LivingEntity victim = target(p, type == EntityType.FROG || type == EntityType.GOAT ? 8 : 4);
        if (victim == null || !ready(p)) return;
        var away = victim.getLocation().toVector().subtract(p.getLocation().toVector());
        if (away.lengthSquared() < 0.001) away = p.getEyeLocation().getDirection();
        away.normalize();
        switch (type) {
            case FROG -> {
                sound(p, Sound.ENTITY_FROG_TONGUE);
                victim.setVelocity(away.multiply(-1.1).setY(0.25));
            }
            case WITHER_SKELETON, HUSK, CAMEL_HUSK, BEE, CAVE_SPIDER -> {
                victim.damage(3, p);
                PotionEffectType debuff = type == EntityType.WITHER_SKELETON ? PotionEffectType.WITHER
                        : type == EntityType.HUSK || type == EntityType.CAMEL_HUSK ? PotionEffectType.HUNGER : PotionEffectType.POISON;
                victim.addPotionEffect(effect(debuff, 100));
            }
            default -> {
                sound(p, type == EntityType.IRON_GOLEM ? Sound.ENTITY_IRON_GOLEM_ATTACK : Sound.ENTITY_GOAT_RAM_IMPACT);
                victim.damage(6, p);
                victim.setVelocity(away.multiply(type == EntityType.IRON_GOLEM ? 0.25 : 1.4)
                        .setY(type == EntityType.IRON_GOLEM ? 0.95 : 0.4));
            }
        }
    }
}
