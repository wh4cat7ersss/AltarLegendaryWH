package dev.whersss.altarLegendaryWH.weapons.wandofillusion.managers;

import com.destroystokyo.paper.profile.PlayerProfile;
import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class IllusionForm {
    final EntityType type;
    private final Interaction hitbox;
    private final long expiresAtTick;
    private final TextDisplay label;
    private final IllusionProjection image;
    private final Set<Player> viewers = new HashSet<>();
    private Map<EquipmentSlot, ItemStack> worn = Map.of();
    private Location lastPosition;
    private boolean crouching;

    IllusionForm(Player owner, EntityType type, Component name, PlayerProfile skin,
                 float width, float height, org.bukkit.NamespacedKey ownerKey, int mobDurationSeconds) throws ReflectiveOperationException {
        this.type = type;
        expiresAtTick = owner.getWorld().getGameTime() + 20L * Math.max(1, mobDurationSeconds);
        lastPosition = owner.getLocation();
        hitbox = owner.getWorld().createEntity(lastPosition, Interaction.class);
        // Dragon clients address their eight body parts by consecutive IDs after the root.
        if (type == EntityType.ENDER_DRAGON) {
            for (int i = 0; i < 8; i++) org.bukkit.Bukkit.getUnsafe().nextEntityId();
        }
        hitbox.setPersistent(false);
        hitbox.setVisibleByDefault(false);
        hitbox.setGravity(false);
        hitbox.setNoPhysics(true);
        hitbox.setInteractionWidth(width);
        hitbox.setInteractionHeight(height);
        hitbox.getPersistentDataContainer().set(ownerKey, org.bukkit.persistence.PersistentDataType.STRING, owner.getUniqueId().toString());
        try {
            if (!hitbox.spawnAt(lastPosition)) throw new IllegalStateException("Could not spawn the disguise hitbox");
            image = new IllusionProjection(hitbox, type, skin);
            label = type == EntityType.PLAYER ? owner.getWorld().spawn(lastPosition, TextDisplay.class, tag -> {
                tag.setPersistent(false);
                owner.hideEntity(AltarLegendaryWH.getInstance(), tag);
                tag.text(name);
                tag.setBillboard(Display.Billboard.CENTER);
                tag.setBackgroundColor(Color.fromARGB(64, 0, 0, 0));
                tag.setTeleportDuration(1);
                var transform = tag.getTransformation();
                transform.getTranslation().y = 0.25f;
                tag.setTransformation(transform);
            }) : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            hitbox.remove();
            throw e;
        }
        if (label != null && !hitbox.addPassenger(label)) {
            label.remove();
            hitbox.remove();
            throw new IllegalStateException("Could not mount the disguise name tag");
        }
    }

    boolean isDragonPart(Player viewer, int id) {
        return type == EntityType.ENDER_DRAGON && viewers.contains(viewer)
                && id > hitbox.getEntityId() && id <= hitbox.getEntityId() + 8;
    }

    boolean valid(Player owner) {
        return (type == EntityType.PLAYER || owner.getWorld().getGameTime() < expiresAtTick)
                && hitbox.isValid() && (label == null || label.isValid() && label.getVehicle() == hitbox) && owner.getWorld() == hitbox.getWorld();
    }

    void move(Location destination) throws ReflectiveOperationException {
        if (destination.getWorld() != hitbox.getWorld() || destination.equals(lastPosition)) return;
        if (hitbox.teleport(destination)) {
            lastPosition = destination.clone();
            image.move(viewers, destination.getYaw());
        }
    }

    void update(Player owner) throws ReflectiveOperationException {
        move(owner.getLocation());
        var tracked = label == null ? hitbox.getWorld().getNearbyPlayers(lastPosition, 80,
                viewer -> viewer.isChunkSent(lastPosition.getChunk().getChunkKey())) : label.getTrackedBy();
        for (var it = viewers.iterator(); it.hasNext();) {
            var viewer = it.next();
            if (!viewer.isOnline() || !tracked.contains(viewer)) {
                if (viewer.isOnline()) image.hide(viewer);
                it.remove();
            }
        }
        Set<Player> added = new HashSet<>();
        for (var viewer : tracked) {
            if (owner.getUniqueId().equals(viewer.getUniqueId())) continue;
            if (viewers.add(viewer)) {
                image.show(viewer, lastPosition);
                added.add(viewer);
            }
        }
        if (type != EntityType.PLAYER) return;
        var current = new EnumMap<EquipmentSlot, ItemStack>(EquipmentSlot.class);
        for (var slot : List.of(EquipmentSlot.HAND, EquipmentSlot.OFF_HAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET)) current.put(slot, owner.getInventory().getItem(slot));
        if (!current.equals(worn)) {
            image.equip(viewers, current);
            worn = new EnumMap<>(EquipmentSlot.class);
            current.forEach((slot, item) -> worn.put(slot, item.clone()));
        } else if (!added.isEmpty()) image.equip(added, current);
        if (crouching != owner.isSneaking() || !added.isEmpty()) {
            crouching = owner.isSneaking();
            image.crouch(viewers, crouching);
        }
    }

    void swing(boolean offhand) throws ReflectiveOperationException {
        if (type == EntityType.PLAYER) image.swing(viewers, offhand);
    }

    void remove() {
        try {
            for (Player viewer : viewers) if (viewer.isOnline()) image.hide(viewer);
        } catch (ReflectiveOperationException e) {
            AltarLegendaryWH.getInstance().getLogger().log(java.util.logging.Level.WARNING, "Could not remove disguise packets", e);
        } finally {
            viewers.clear();
            if (label != null) label.remove();
            hitbox.remove();
        }
    }
}
