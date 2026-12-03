package dev.whersss.altarLegendaryWH.weapons.striker.listeners;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.weapons.striker.tasks.StrikerStrikeTask;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.util.Vector;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.persistence.PersistentDataType;

public final class StrikerListener implements Listener {
    private final AltarLegendaryWH plugin;
    private final AbilityCooldowns cooldowns;
    private final AbilityEffects effects;
    private final NamespacedKey chargeKey;
    private static final int ORBITAL_COUNT = 36;
    private Player beamCaster;

    public StrikerListener(AltarLegendaryWH plugin) {
        this.plugin = plugin;
        cooldowns = new AbilityCooldowns(plugin);
        effects = new AbilityEffects(plugin);
        chargeKey = new NamespacedKey(plugin, "striker_charge");
    }

    public void resetCooldowns(Player player) {
        cooldowns.reset(player);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        var player = event.getPlayer();
        var held = player.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAltarWeapon(held, "striker")) return;
        event.setCancelled(true);
        var eye = player.getEyeLocation();
        var hit = player.getWorld().rayTrace(eye, eye.getDirection(), 100, org.bukkit.FluidCollisionMode.NEVER, true,
                0.15, e -> e instanceof LivingEntity living && effects.enemy(player, living));
        if (hit == null) {
            player.sendActionBar(Component.text(plugin.tr("Наведи прицел на цель в пределах 100 блоков.", "Aim at a target within 100 blocks.")));
            return;
        }
        Location impact = hit.getHitPosition().toLocation(player.getWorld());
        boolean orbital = player.isSneaking();
        if (!effects.allowed(player, player.getLocation()) || !effects.allowed(player, impact)
                || !cooldowns.use(player, orbital ? "striker.orbital.cooldown" : "striker.stab.cooldown", orbital ? 120 : 60)) return;
        player.swingMainHand();
        if (orbital) orbitalShot(player, impact);
        else new StrikerStrikeTask(plugin, effects, player, impact, at -> blast(player, at)).runTaskTimer(plugin, 1, 1);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player) || !WeaponFactory.isAltarWeapon(event.getBow(), "striker")) return;
        var arrow = event.getProjectile();
        if (!effects.allowed(player, arrow.getLocation())) {
            event.setCancelled(true);
            return;
        }
        var charge = spawnCharge(player, arrow.getLocation(), arrow.getVelocity(), 4f);
        event.setProjectile(charge);
        player.getWorld().playSound(charge.getLocation(), Sound.ENTITY_TNT_PRIMED, 1, 1.3f);
    }

    private TNTPrimed spawnCharge(Player caster, Location at, Vector velocity, float power) {
        var tnt = at.getWorld().spawn(at, TNTPrimed.class, e -> {
            e.setSource(caster);
            e.setPersistent(false);
            e.setYield(power);
            e.setFuseTicks(80);
            e.setVelocity(velocity);
            e.getPersistentDataContainer().set(chargeKey, PersistentDataType.BYTE, (byte) 1);
        });
        plugin.getVisualCleanupManager().track(tnt);
        return tnt;
    }

    @EventHandler
    public void onRemove(EntityRemoveFromWorldEvent event) {
        if (tagged(event.getEntity())) plugin.getVisualCleanupManager().untrack(event.getEntity());
    }

    private boolean tagged(Entity entity) {
        return entity instanceof TNTPrimed && entity.getPersistentDataContainer().has(chargeKey, PersistentDataType.BYTE);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPrime(ExplosionPrimeEvent event) {
        if (!tagged(event.getEntity())) return;
        var charge = (TNTPrimed) event.getEntity();
        if (!(charge.getSource() instanceof Player player) || !effects.allowed(player, charge.getLocation())) event.setCancelled(true);
    }

    private Player explosionOwner(Entity source) {
        if (source == beamCaster) return beamCaster;
        if (tagged(source) && ((TNTPrimed) source).getSource() instanceof Player player) return player;
        return null;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_EXPLOSION && event.getCause() != EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) return;
        Player owner = explosionOwner(event.getDamageSource().getDirectEntity());
        if (owner != null && event.getEntity() instanceof LivingEntity target && !effects.enemy(owner, target)) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlocks(EntityExplodeEvent event) {
        Player owner = explosionOwner(event.getEntity());
        if (owner != null && plugin.getWorldGuardManager().isAvailable()) {
            event.blockList().removeIf(block -> !plugin.getWorldGuardManager().isLocationAllowed(block.getLocation(), owner));
        }
    }

    private void blast(Player caster, Location at) {
        beamCaster = caster;
        try {
            at.getWorld().createExplosion(at, 4f, false, true, caster);
        } finally {
            beamCaster = null;
        }
    }

    private void orbitalShot(Player caster, Location impact) {
        var random = ThreadLocalRandom.current();
        double rotation = random.nextDouble(Math.PI * 2);
        // Equal-area annuli keep the middle filled while varying each drop's heading and height.
        for (int i = 0; i < ORBITAL_COUNT; i++) {
            double radius = 19 * Math.sqrt((i + random.nextDouble()) / ORBITAL_COUNT);
            double angle = rotation + i * Math.PI * (3 - Math.sqrt(5)) + random.nextDouble(-0.45, 0.45);
            Location sky = impact.clone().add(radius * Math.cos(angle), 0, radius * Math.sin(angle));
            sky.setY(Math.min(impact.getWorld().getMaxHeight() - 1, impact.getY() + random.nextDouble(24, 39)));
            if (effects.allowed(caster, sky)) {
                Vector drift = new Vector(random.nextDouble(-0.11, 0.11), -random.nextDouble(0.12, 0.42),
                        random.nextDouble(-0.11, 0.11));
                spawnCharge(caster, sky, drift, 5f);
            }
        }
    }
}
