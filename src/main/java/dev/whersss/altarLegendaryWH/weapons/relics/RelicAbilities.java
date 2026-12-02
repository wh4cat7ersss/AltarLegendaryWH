package dev.whersss.altarLegendaryWH.weapons.relics;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public final class RelicAbilities implements Listener {
    final AltarLegendaryWH plugin;
    private final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();
    private final SiegeWeapons siege;
    private final IllusionWand wand;

    public RelicAbilities(AltarLegendaryWH plugin) {
        this.plugin = plugin;
        siege = new SiegeWeapons(this);
        wand = new IllusionWand(this);
        for (Listener listener : List.of(this, siege, wand)) {
            Bukkit.getPluginManager().registerEvents(listener, plugin);
        }
    }

    public void reset(Player p) { cooldowns.remove(p.getUniqueId()); }
    public void close() { wand.close(); }

    boolean use(Player p, String ability, int defaultSeconds) {
        var timers = cooldowns.computeIfAbsent(p.getUniqueId(), ignored -> new HashMap<>());
        long now = System.currentTimeMillis();
        long remaining = timers.getOrDefault(ability, 0L) - now;
        if (remaining > 0) {
            p.sendActionBar(net.kyori.adventure.text.Component.text(plugin.tr("Перезарядка ", "Cooldown ") + (remaining + 999) / 1000 + "s"));
            return false;
        }
        int seconds = Math.max(0, plugin.getWeaponsConfig().getInt(ability + ".cooldown", defaultSeconds));
        timers.put(ability, now + 1000L * seconds);
        return true;
    }

    boolean allowed(Player p, Location loc) {
        return p.isOnline() && !p.isDead() && p.getWorld().equals(loc.getWorld()) && loc.isChunkLoaded()
                && plugin.getWorldGuardManager().canUseAbilities(p) && plugin.getWorldGuardManager().isLocationAllowed(loc, p);
    }

    boolean enemy(Player p, LivingEntity target) {
        if (target == p || target.isDead() || target.isInvulnerable() || target instanceof ArmorStand
                || !plugin.getWorldGuardManager().canAffectTarget(p, target)) return false;
        if (!(target instanceof Player other)) return true;
        return other.getGameMode() != GameMode.SPECTATOR && other.getGameMode() != GameMode.CREATIVE
                && !plugin.getFriendManager().isFriend(p.getUniqueId(), other.getUniqueId());
    }

    void burst(Player p, Location center, double radius, double damage) {
        if (!allowed(p, center)) return;
        center.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, center, 1);
        center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.8f, 0.8f);
        for (LivingEntity target : center.getWorld().getNearbyLivingEntities(center, radius)) {
            if (target.getLocation().distanceSquared(center) <= radius * radius && enemy(p, target)) {
                plugin.getCleanDamageManager().apply(target, p, damage);
            }
        }
    }

    void beam(Player p, double range, double damage, Particle particle) {
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection();
        var hit = p.getWorld().rayTrace(eye, dir, range, FluidCollisionMode.NEVER, true, 0.5,
                e -> e instanceof LivingEntity living && enemy(p, living));
        double length = hit == null ? range : hit.getHitPosition().distance(eye.toVector());
        for (double d = 0.5; d <= length; d += 0.75) {
            Location point = eye.clone().add(dir.clone().multiply(d));
            if (!allowed(p, point)) return;
            p.getWorld().spawnParticle(particle, point, 2, 0.06, 0.06, 0.06, 0);
        }
        if (hit != null && hit.getHitEntity() instanceof LivingEntity victim && allowed(p, victim.getLocation())) {
            plugin.getCleanDamageManager().apply(victim, p, damage);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void swap(PlayerSwapHandItemsEvent event) {
        var p = event.getPlayer();
        ItemStack held = p.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAnyAltarWeapon(held)) return;
        if (WeaponFactory.isAltarWeapon(held, "echo")) {
            event.setCancelled(true);
            if (allowed(p, p.getLocation())) echo(p, held);
        } else if (WeaponFactory.isAltarWeapon(held, "eclipse")) {
            event.setCancelled(true);
            if (allowed(p, p.getLocation())) eclipse(p);
        } else if (WeaponFactory.isAltarWeapon(held, "striker")) {
            event.setCancelled(true);
            siege.switchMode(p, held);
        } else if (WeaponFactory.isAltarWeapon(held, "nuke_remote")) {
            event.setCancelled(true);
            siege.mark(p);
        }
    }

    private void echo(Player p, ItemStack held) {
        if (p.isSneaking()) {
            if (!use(p, "echo.shriek", 60)) return;
            p.getWorld().playSound(p.getLocation(), Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, 1.5f, 0.9f);
            p.getWorld().spawnParticle(Particle.SONIC_BOOM, p.getEyeLocation(), 1);
            for (LivingEntity target : p.getWorld().getNearbyLivingEntities(p.getLocation(), 12)) {
                double d = target.getLocation().distanceSquared(p.getLocation());
                if (d > 144 || !enemy(p, target)) continue;
                target.removePotionEffect(PotionEffectType.INVISIBILITY);
                target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 0));
                if (d <= 49) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 200, 0));
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 1));
                }
            }
            return;
        }
        if (!use(p, "echo.blast", 40)) return;
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WARDEN_SONIC_CHARGE, 1, 1);
        var world = p.getWorld();
        ItemStack model = held.clone();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline() || p.getWorld() != world || !allowed(p, p.getLocation())) return;
            Location pos = p.getEyeLocation();
            Vector dir = pos.getDirection().normalize();
            var blade = world.spawn(pos, ItemDisplay.class, e -> {
                e.setItemStack(model);
                e.setPersistent(false);
                e.setTeleportDuration(1);
            });
            plugin.getVisualCleanupManager().track(blade);
            world.playSound(pos, Sound.ENTITY_WARDEN_SONIC_BOOM, 1, 1);
            new BukkitRunnable() {
                final Set<UUID> hit = new HashSet<>();
                int ticks;
                public void run() {
                    if (++ticks > 30 || !blade.isValid() || !allowed(p, pos) || !allowed(p, pos.clone().add(dir.clone().multiply(2)))) {
                        finish();
                        return;
                    }
                    var block = world.rayTraceBlocks(pos, dir, 2, FluidCollisionMode.NEVER, true);
                    double step = block == null ? 2 : block.getHitPosition().distance(pos.toVector());
                    for (double d = 0; d <= step; d += 0.5) {
                        Location at = pos.clone().add(dir.clone().multiply(d));
                        for (var target : world.getNearbyLivingEntities(at, 0.85)) {
                            if (enemy(p, target) && hit.add(target.getUniqueId())) plugin.getCleanDamageManager().apply(target, p, 10);
                        }
                    }
                    pos.add(dir.clone().multiply(step));
                    pos.setYaw(ticks * 30f);
                    blade.teleport(pos);
                    world.spawnParticle(Particle.SCULK_SOUL, pos, 3, 0.1, 0.1, 0.1, 0.01);
                    if (block != null) {
                        burst(p, pos, 4, 6);
                        finish();
                    }
                }
                private void finish() {
                    blade.remove();
                    plugin.getVisualCleanupManager().untrack(blade);
                    cancel();
                }
            }.runTaskTimer(plugin, 0, 1);
        }, 30);
    }

    private void eclipse(Player p) {
        boolean day = p.getWorld().isDayTime();
        Location pos = p.getLocation();
        if (day && p.isSneaking()) {
            if (!use(p, "eclipse.leap", 30)) return;
            p.setVelocity(pos.getDirection().multiply(1.6).setY(1.2));
            p.getWorld().spawnParticle(Particle.FLAME, pos, 45, 0.3, 0.2, 0.3, 0.06);
            p.getWorld().playSound(pos, Sound.ITEM_TRIDENT_RIPTIDE_2, 1, 1.2f);
        } else if (day) {
            if (!use(p, "eclipse.inferno", 30)) return;
            p.getWorld().spawnParticle(Particle.FLAME, pos, 120, 2, 0.6, 2, 0.1);
            burst(p, pos, 5, 8);
        } else if (p.isSneaking()) {
            if (!use(p, "eclipse.shadows", 30)) return;
            p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 80, 0, false, false));
            wand.cloak(p, 80);
            p.getWorld().playSound(pos, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 0.7f);
        } else if (use(p, "eclipse.stars", 30)) {
            p.getWorld().playSound(pos, Sound.ENTITY_BLAZE_SHOOT, 1, 1.6f);
            beam(p, 50, 6, Particle.END_ROD);
        }
    }
}
