package dev.whersss.altarLegendaryWH.weapons.wandofillusion.listeners;

import com.destroystokyo.paper.event.entity.EnderDragonFireballHitEvent;
import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.entity.*;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

/** Apply the wand's friend and region rules to vanilla attacks after they leave the caster. */
public final class BorrowedAttackListener implements Listener {
    private final NamespacedKey key;
    private final AbilityEffects effects;
    private final AltarLegendaryWH plugin;

    public BorrowedAttackListener(NamespacedKey key, AbilityEffects effects, AltarLegendaryWH plugin) {
        this.key = key;
        this.effects = effects;
        this.plugin = plugin;
    }

    private boolean tagged(Entity source) {
        return source != null && source.getPersistentDataContainer().has(key, PersistentDataType.STRING);
    }

    private Player owner(Entity source) {
        return Bukkit.getPlayer(UUID.fromString(source.getPersistentDataContainer().get(key, PersistentDataType.STRING)));
    }

    private boolean protectedTarget(Player player, LivingEntity target) {
        return player == null || !effects.allowed(player, target.getLocation()) || !effects.enemy(player, target);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(ProjectileHitEvent event) {
        var shot = event.getEntity();
        if (!tagged(shot)) return;
        var p = owner(shot);
        if (p == null || !effects.allowed(p, shot.getLocation())
                || event.getHitBlock() != null && !effects.allowed(p, event.getHitBlock().getLocation())
                || event.getHitEntity() instanceof LivingEntity living && protectedTarget(p, living)) {
            event.setCancelled(true);
            shot.remove();
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        var source = event.getDamageSource().getDirectEntity();
        if (tagged(source) && event.getEntity() instanceof LivingEntity target && protectedTarget(owner(source), target))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBurn(EntityCombustByEntityEvent event) {
        if (tagged(event.getCombuster()) && event.getEntity() instanceof LivingEntity target
                && protectedTarget(owner(event.getCombuster()), target)) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent event) {
        var source = event.getIgnitingEntity();
        if (!tagged(source)) return;
        var p = owner(source);
        if (p == null || !effects.allowed(p, event.getBlock().getLocation())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPrime(ExplosionPrimeEvent event) {
        if (!tagged(event.getEntity())) return;
        var p = owner(event.getEntity());
        if (p == null || !effects.allowed(p, event.getEntity().getLocation())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if (!tagged(event.getEntity())) return;
        var p = owner(event.getEntity());
        if (p == null || !effects.allowed(p, event.getLocation())) event.setCancelled(true);
        else if (plugin.getWorldGuardManager().isAvailable()) event.blockList().removeIf(b -> !effects.allowed(p, b.getLocation()));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSplash(PotionSplashEvent event) {
        if (!tagged(event.getEntity())) return;
        var p = owner(event.getEntity());
        for (var target : event.getAffectedEntities()) {
            if (protectedTarget(p, target)) event.setIntensity(target, 0);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDragonBreath(EnderDragonFireballHitEvent event) {
        if (!tagged(event.getEntity())) return;
        var p = owner(event.getEntity());
        var cloud = event.getAreaEffectCloud();
        if (p == null || !effects.allowed(p, cloud.getLocation())) event.setCancelled(true);
        else {
            cloud.setPersistent(false);
            cloud.getPersistentDataContainer().set(key, PersistentDataType.STRING, p.getUniqueId().toString());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCloud(AreaEffectCloudApplyEvent event) {
        if (!tagged(event.getEntity())) return;
        var p = owner(event.getEntity());
        event.getAffectedEntities().removeIf(target -> protectedTarget(p, target));
    }
}
