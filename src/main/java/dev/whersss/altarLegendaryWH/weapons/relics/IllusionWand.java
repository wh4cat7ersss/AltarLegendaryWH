package dev.whersss.altarLegendaryWH.weapons.relics;

import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.*;

import java.util.*;

final class IllusionWand implements Listener {
    private final RelicAbilities abilities;
    private final NamespacedKey formKey;
    private final NamespacedKey skinKey;
    private final NamespacedKey avatarKey;
    private final Map<UUID, LivingEntity> forms = new HashMap<>();
    private final Map<UUID, Long> cloaks = new HashMap<>();

    IllusionWand(RelicAbilities abilities) {
        this.abilities = abilities;
        formKey = new NamespacedKey(abilities.plugin, "illusion_form");
        skinKey = new NamespacedKey(abilities.plugin, "illusion_skin");
        avatarKey = new NamespacedKey(abilities.plugin, "illusion_owner");
        Bukkit.getScheduler().runTaskTimer(abilities.plugin, this::tick, 1, 2);
    }

    @EventHandler(ignoreCancelled = true)
    public void capture(EntityDeathEvent event) {
        var victim = event.getEntity();
        var p = victim.getKiller();
        if (p == null || victim.getPersistentDataContainer().has(avatarKey) || victim instanceof Player trusted
                && abilities.plugin.getFriendManager().isFriend(p.getUniqueId(), trusted.getUniqueId())) return;
        var item = p.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAltarWeapon(item, "wand_of_illusion")) return;
        var meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(formKey, PersistentDataType.STRING, victim.getType().name());
        if (victim instanceof Player target) meta.getPersistentDataContainer().set(skinKey, PersistentDataType.STRING, target.getUniqueId().toString());
        else meta.getPersistentDataContainer().remove(skinKey);
        item.setItemMeta(meta);
        clear(p);
        p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.4f);
        p.sendActionBar(net.kyori.adventure.text.Component.text(abilities.plugin.tr("Облик сохранён: ", "Form captured: ")).append(victim.name()));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void interact(PlayerInteractEvent event) {
        var p = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND || !WeaponFactory.isAltarWeapon(event.getItem(), "wand_of_illusion")) return;
        if (p.isSneaking() && event.getAction().isLeftClick()) {
            clear(p);
            return;
        }
        if (!event.getAction().isRightClick() || !abilities.allowed(p, p.getLocation())) return;
        var data = event.getItem().getItemMeta().getPersistentDataContainer();
        String stored = data.get(formKey, PersistentDataType.STRING);
        if (stored == null) {
            p.sendActionBar(net.kyori.adventure.text.Component.text(abilities.plugin.tr("Победи моба жезлом, чтобы сохранить облик.", "Defeat a mob with the wand to capture its form.")));
            return;
        }
        event.setCancelled(true);
        var type = EntityType.valueOf(stored);
        if (forms.containsKey(p.getUniqueId())) {
            power(p, type);
            return;
        }
        if (!abilities.use(p, "wand-of-illusion.transform", 2)) return;
        var world = p.getWorld();
        p.playSound(p.getLocation(), Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1, 1);
        Bukkit.getScheduler().runTaskLater(abilities.plugin, () -> {
            if (!p.isOnline() || p.getWorld() != world || !abilities.allowed(p, p.getLocation())
                    || !event.getItem().equals(p.getInventory().getItemInMainHand()) || forms.containsKey(p.getUniqueId())) return;
            transform(p, type, data.get(skinKey, PersistentDataType.STRING));
        }, 20);
    }

    private void transform(Player p, EntityType type, String skin) {
        Class<? extends Entity> cls = type.getEntityClass();
        boolean useMob = cls != null && Mob.class.isAssignableFrom(cls) && type.isSpawnable()
                && type != EntityType.ENDER_DRAGON && type != EntityType.WITHER;
        LivingEntity avatar;
        if (useMob) {
            avatar = p.getWorld().spawn(p.getLocation(), cls.asSubclass(Mob.class), mob -> {
                mob.setAware(false);
                mob.setSilent(true);
                mob.setAI(false);
                mob.setCanPickupItems(false);
                prepare(p, mob);
            });
        } else {
            avatar = p.getWorld().spawn(p.getLocation(), Mannequin.class, model -> {
                prepare(p, model);
                model.setDescription(null);
                if (skin != null) {
                    model.setProfile(ResolvableProfile.resolvableProfile().uuid(UUID.fromString(skin)).build());
                } else if (type == EntityType.ENDER_DRAGON || type == EntityType.WITHER) {
                    model.getEquipment().setHelmet(new ItemStack(type == EntityType.WITHER ? Material.WITHER_SKELETON_SKULL : Material.DRAGON_HEAD));
                }
            });
        }
        forms.put(p.getUniqueId(), avatar);
        p.hideEntity(abilities.plugin, avatar);
        hide(p);
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 1);
    }

    private void prepare(Player owner, LivingEntity entity) {
        entity.setPersistent(false);
        entity.setGravity(false);
        entity.setCollidable(false);
        entity.setSilent(true);
        entity.getPersistentDataContainer().set(avatarKey, PersistentDataType.STRING, owner.getUniqueId().toString());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void hit(EntityDamageEvent event) {
        String id = event.getEntity().getPersistentDataContainer().get(avatarKey, PersistentDataType.STRING);
        if (id == null) return;
        event.setCancelled(true);
        Player owner = Bukkit.getPlayer(UUID.fromString(id));
        if (owner != null && event instanceof EntityDamageByEntityEvent attack && attack.getDamager() != owner) {
            owner.damage(event.getDamage(), attack.getDamager());
        }
    }

    private void power(Player p, EntityType type) {
        if (!abilities.use(p, "wand-of-illusion.power", 15)) return;
        var pos = p.getLocation();
        switch (type) {
            case ENDERMAN -> {
                var block = p.getTargetBlockExact(24);
                if (block != null) {
                    Location dest = block.getLocation().add(0.5, 1, 0.5);
                    dest.setDirection(pos.getDirection());
                    if (dest.getBlock().isPassable() && dest.clone().add(0, 1, 0).getBlock().isPassable() && abilities.allowed(p, dest)) p.teleport(dest);
                }
                p.getWorld().playSound(pos, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1);
            }
            case CREEPER -> abilities.burst(p, pos, 5, 8);
            case WARDEN, ELDER_GUARDIAN, GUARDIAN -> {
                p.getWorld().playSound(pos, Sound.ENTITY_WARDEN_SONIC_BOOM, 1, 1);
                abilities.beam(p, 24, 8, Particle.SONIC_BOOM);
            }
            case BLAZE, GHAST, ENDER_DRAGON, WITHER -> {
                p.getWorld().playSound(pos, Sound.ENTITY_BLAZE_SHOOT, 1, 0.8f);
                abilities.beam(p, 28, 6, Particle.FLAME);
            }
            default -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 1));
                p.getWorld().spawnParticle(Particle.PORTAL, p.getEyeLocation(), 30, 0.4, 0.5, 0.4, 0.1);
                p.playSound(pos, Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 1.3f);
            }
        }
    }

    void cloak(Player p, int ticks) {
        cloaks.put(p.getUniqueId(), System.currentTimeMillis() + ticks * 50L);
        hide(p);
    }

    private void hide(Player p) {
        for (Player viewer : Bukkit.getOnlinePlayers()) if (viewer != p) viewer.hidePlayer(abilities.plugin, p);
    }

    private void showIfVisible(Player p) {
        if (!forms.containsKey(p.getUniqueId()) && !cloaks.containsKey(p.getUniqueId()))
            for (Player viewer : Bukkit.getOnlinePlayers()) viewer.showPlayer(abilities.plugin, p);
    }

    private void clear(Player p) {
        LivingEntity old = forms.remove(p.getUniqueId());
        if (old != null) old.remove();
        showIfVisible(p);
    }

    private void tick() {
        for (UUID id : List.copyOf(forms.keySet())) {
            var p = Bukkit.getPlayer(id);
            var avatar = forms.get(id);
            if (p == null) { forms.remove(id).remove(); continue; }
            if (!avatar.isValid() || p.isDead() || avatar.getWorld() != p.getWorld()
                    || !WeaponFactory.isAltarWeapon(p.getInventory().getItemInMainHand(), "wand_of_illusion")) clear(p);
            else avatar.teleport(p.getLocation());
        }
        for (UUID id : List.copyOf(cloaks.keySet())) {
            if (cloaks.get(id) > System.currentTimeMillis()) continue;
            cloaks.remove(id);
            Player p = Bukkit.getPlayer(id);
            if (p != null) showIfVisible(p);
        }
    }

    @EventHandler public void join(PlayerJoinEvent event) {
        for (Player p : Bukkit.getOnlinePlayers()) if (p != event.getPlayer() && (forms.containsKey(p.getUniqueId()) || cloaks.containsKey(p.getUniqueId())))
            event.getPlayer().hidePlayer(abilities.plugin, p);
    }

    @EventHandler public void quit(PlayerQuitEvent event) { release(event.getPlayer()); }
    @EventHandler public void death(PlayerDeathEvent event) { release(event.getEntity()); }
    private void release(Player p) {
        cloaks.remove(p.getUniqueId());
        clear(p);
    }
    void close() {
        cloaks.clear();
        for (Player p : Bukkit.getOnlinePlayers()) clear(p);
        forms.values().forEach(Entity::remove);
        forms.clear();
    }
}
