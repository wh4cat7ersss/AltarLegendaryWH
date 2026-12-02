package dev.whersss.altarLegendaryWH.weapons.wandofillusion.managers;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.managers.PlayerVisibilityManager;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class WandOfIllusionManager {
    private final AltarLegendaryWH plugin;
    private final AbilityCooldowns cooldowns;
    private final AbilityEffects effects;
    private final PlayerVisibilityManager visibility;
    private final NamespacedKey formKey;
    private final NamespacedKey skinKey;
    private final NamespacedKey avatarKey;
    private final Map<UUID, LivingEntity> forms = new HashMap<>();

    public WandOfIllusionManager(AltarLegendaryWH plugin, PlayerVisibilityManager visibility) {
        this.plugin = plugin;
        this.visibility = visibility;
        cooldowns = new AbilityCooldowns(plugin);
        effects = new AbilityEffects(plugin);
        formKey = new NamespacedKey(plugin, "illusion_form");
        skinKey = new NamespacedKey(plugin, "illusion_skin");
        avatarKey = new NamespacedKey(plugin, "illusion_owner");
    }

    public void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1, 2);
    }

    public void resetCooldowns(Player player) {
        cooldowns.reset(player);
    }

    public void capture(LivingEntity victim) {
        var player = victim.getKiller();
        if (player == null || victim.getPersistentDataContainer().has(avatarKey) || victim instanceof Player trusted
                && plugin.getFriendManager().isFriend(player.getUniqueId(), trusted.getUniqueId())) return;
        var item = player.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAltarWeapon(item, "wand_of_illusion")) return;
        var meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(formKey, PersistentDataType.STRING, victim.getType().name());
        if (victim instanceof Player target) meta.getPersistentDataContainer().set(skinKey, PersistentDataType.STRING, target.getUniqueId().toString());
        else meta.getPersistentDataContainer().remove(skinKey);
        item.setItemMeta(meta);
        clear(player);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.4f);
        player.sendActionBar(Component.text(plugin.tr("Облик сохранён: ", "Form captured: ")).append(victim.name()));
    }

    public boolean use(Player player, ItemStack item) {
        if (!effects.allowed(player, player.getLocation())) return false;
        var data = item.getItemMeta().getPersistentDataContainer();
        String stored = data.get(formKey, PersistentDataType.STRING);
        if (stored == null) {
            player.sendActionBar(Component.text(plugin.tr("Победи моба жезлом, чтобы сохранить облик.", "Defeat a mob with the wand to capture its form.")));
            return false;
        }
        var type = EntityType.valueOf(stored);
        if (forms.containsKey(player.getUniqueId())) {
            power(player, type);
            return true;
        }
        if (!cooldowns.use(player, "wand-of-illusion.transform.cooldown", 2)) return true;
        var world = player.getWorld();
        ItemStack wand = item.clone();
        String skin = data.get(skinKey, PersistentDataType.STRING);
        player.playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1, 1);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline() || player.getWorld() != world || !effects.allowed(player, player.getLocation())
                    || !wand.equals(player.getInventory().getItemInMainHand()) || forms.containsKey(player.getUniqueId())) return;
            transform(player, type, skin);
        }, 20);
        return true;
    }

    private void transform(Player player, EntityType type, String skin) {
        Class<? extends Entity> cls = type.getEntityClass();
        boolean useMob = cls != null && Mob.class.isAssignableFrom(cls) && type.isSpawnable()
                && type != EntityType.ENDER_DRAGON && type != EntityType.WITHER;
        LivingEntity avatar;
        if (useMob) {
            avatar = player.getWorld().spawn(player.getLocation(), cls.asSubclass(Mob.class), mob -> {
                mob.setAware(false);
                mob.setSilent(true);
                mob.setAI(false);
                mob.setCanPickupItems(false);
                prepare(player, mob);
            });
        } else {
            avatar = player.getWorld().spawn(player.getLocation(), Mannequin.class, model -> {
                prepare(player, model);
                model.setDescription(null);
                if (skin != null) {
                    model.setProfile(ResolvableProfile.resolvableProfile().uuid(UUID.fromString(skin)).build());
                } else if (type == EntityType.ENDER_DRAGON || type == EntityType.WITHER) {
                    model.getEquipment().setHelmet(new ItemStack(type == EntityType.WITHER ? Material.WITHER_SKELETON_SKULL : Material.DRAGON_HEAD));
                }
            });
        }
        forms.put(player.getUniqueId(), avatar);
        player.hideEntity(plugin, avatar);
        visibility.setDisguised(player, true);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 1);
    }

    private void prepare(Player owner, LivingEntity entity) {
        entity.setPersistent(false);
        entity.setGravity(false);
        entity.setCollidable(false);
        entity.setSilent(true);
        entity.getPersistentDataContainer().set(avatarKey, PersistentDataType.STRING, owner.getUniqueId().toString());
    }

    public UUID getAvatarOwner(Entity entity) {
        String id = entity.getPersistentDataContainer().get(avatarKey, PersistentDataType.STRING);
        return id == null ? null : UUID.fromString(id);
    }

    private void power(Player player, EntityType type) {
        if (!cooldowns.use(player, "wand-of-illusion.power.cooldown", 15)) return;
        var position = player.getLocation();
        switch (type) {
            case ENDERMAN -> {
                var block = player.getTargetBlockExact(24);
                if (block != null) {
                    Location dest = block.getLocation().add(0.5, 1, 0.5);
                    dest.setDirection(position.getDirection());
                    if (dest.getBlock().isPassable() && dest.clone().add(0, 1, 0).getBlock().isPassable() && effects.allowed(player, dest)) player.teleport(dest);
                }
                player.getWorld().playSound(position, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1);
            }
            case CREEPER -> effects.burst(player, position, 5, 8);
            case WARDEN, ELDER_GUARDIAN, GUARDIAN -> {
                player.getWorld().playSound(position, Sound.ENTITY_WARDEN_SONIC_BOOM, 1, 1);
                effects.beam(player, 24, 8, Particle.SONIC_BOOM);
            }
            case BLAZE, GHAST, ENDER_DRAGON, WITHER -> {
                player.getWorld().playSound(position, Sound.ENTITY_BLAZE_SHOOT, 1, 0.8f);
                effects.beam(player, 28, 6, Particle.FLAME);
            }
            default -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 1));
                player.getWorld().spawnParticle(Particle.PORTAL, player.getEyeLocation(), 30, 0.4, 0.5, 0.4, 0.1);
                player.playSound(position, Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 1.3f);
            }
        }
    }

    public void clear(Player player) {
        LivingEntity avatar = forms.remove(player.getUniqueId());
        if (avatar != null) avatar.remove();
        visibility.setDisguised(player, false);
    }

    private void tick() {
        for (UUID id : List.copyOf(forms.keySet())) {
            var player = Bukkit.getPlayer(id);
            var avatar = forms.get(id);
            if (player == null) { forms.remove(id).remove(); continue; }
            if (!avatar.isValid() || player.isDead() || avatar.getWorld() != player.getWorld()
                    || !WeaponFactory.isAltarWeapon(player.getInventory().getItemInMainHand(), "wand_of_illusion")) clear(player);
            else avatar.teleport(player.getLocation());
        }
    }

    public void cleanup() {
        for (Player player : Bukkit.getOnlinePlayers()) clear(player);
        forms.values().forEach(Entity::remove);
        forms.clear();
    }
}
