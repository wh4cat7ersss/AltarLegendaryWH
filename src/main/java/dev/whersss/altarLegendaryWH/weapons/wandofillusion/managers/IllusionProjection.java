package dev.whersss.altarLegendaryWH.weapons.wandofillusion.managers;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Renders the captured type using the hitbox's entity ID, without ticking a second player or boss. */
final class IllusionProjection {
    private static Class<?> type(String path) throws ClassNotFoundException { return Class.forName(path); }
    private static Class<?> packet(String name) throws ClassNotFoundException {
        return type("net.minecraft.network.protocol.game.Clientbound" + name + "Packet");
    }

    private static final class Protocol {
        final Class<?> entity = type("net.minecraft.world.entity.Entity");
        final Class<?> nmsType = type("net.minecraft.world.entity.EntityType");
        final Class<?> vec = type("net.minecraft.world.phys.Vec3");
        final Class<?> team = type("net.minecraft.world.scores.PlayerTeam");
        final Class<?> board = type("net.minecraft.world.scores.Scoreboard");
        final Class<?> gameType = type("net.minecraft.world.level.GameType");
        final Class<?> action = type(packet("PlayerInfoUpdate").getName() + "$Action");
        final Class<?> entry = type(packet("PlayerInfoUpdate").getName() + "$Entry");
        final Class<?> collision = type("net.minecraft.world.scores.Team$CollisionRule");
        final Class<?> visibility = type("net.minecraft.world.scores.Team$Visibility");
        final Method handle = type("org.bukkit.craftbukkit.entity.CraftEntity").getMethod("getHandle");
        final Field connection = type("net.minecraft.server.level.ServerPlayer").getField("connection");
        final Method send = connection.getType().getMethod("send", type("net.minecraft.network.protocol.Packet"));
        final Method convert = type("org.bukkit.craftbukkit.entity.CraftEntityType").getMethod("bukkitToMinecraft", EntityType.class);
        final Constructor<?> spawn = packet("AddEntity").getConstructor(int.class, UUID.class, double.class, double.class,
                double.class, float.class, float.class, nmsType, int.class, vec, double.class);
        final Object zero = vec.getField("ZERO").get(null);
        final Method position = packet("EntityPositionSync").getMethod("of", entity);
        final Constructor<?> head = packet("RotateHead").getConstructor(entity, byte.class);
        final Constructor<?> passengers = packet("SetPassengers").getConstructor(entity);
        final Constructor<?> remove = packet("RemoveEntities").getConstructor(int[].class);
        final Constructor<?> removeInfo = packet("PlayerInfoRemove").getConstructor(List.class);
        final Method profile = type("com.destroystokyo.paper.profile.CraftPlayerProfile").getMethod("asAuthlibCopy", PlayerProfile.class);
        final Constructor<?> playerEntry = entry.getConstructor(UUID.class, type("com.mojang.authlib.GameProfile"), boolean.class,
                int.class, gameType, type("net.minecraft.network.chat.Component"), boolean.class, int.class,
                type("net.minecraft.network.chat.RemoteChatSession$Data"));
        final Constructor<?> info = packet("PlayerInfoUpdate").getConstructor(EnumSet.class, entry);
        final Method addTeam = packet("SetPlayerTeam").getMethod("createAddOrModifyPacket", team, boolean.class);
        final Method removeTeam = packet("SetPlayerTeam").getMethod("createRemovePacket", team);
        final Method pair = type("com.mojang.datafixers.util.Pair").getMethod("of", Object.class, Object.class);
        final Method slot = type("org.bukkit.craftbukkit.CraftEquipmentSlot").getMethod("getNMS", EquipmentSlot.class);
        final Method stack = type("org.bukkit.craftbukkit.inventory.CraftItemStack").getMethod("asNMSCopy", ItemStack.class);
        final Constructor<?> equipment = packet("SetEquipment").getConstructor(int.class, List.class);
        final Constructor<?> metadata = packet("SetEntityData").getConstructor(int.class, List.class);
        final Method value = type("net.minecraft.network.syncher.SynchedEntityData$DataValue").getMethod("create",
                type("net.minecraft.network.syncher.EntityDataAccessor"), Object.class);
        final Object layers = type("net.minecraft.world.entity.Avatar").getField("DATA_PLAYER_MODE_CUSTOMISATION").get(null);
        final Constructor<?> swing = packet("Animate").getConstructor(entity, int.class);

        final Field pose = entity.getDeclaredField("DATA_POSE");
        final Field noGravity = entity.getDeclaredField("DATA_NO_GRAVITY");
        final Class<?> poses = type("net.minecraft.world.entity.Pose");

        Protocol() throws ReflectiveOperationException {
            pose.setAccessible(true);
            noGravity.setAccessible(true);
        }
    }

    private static Protocol protocol;
    private final Protocol api;
    private final Object anchor;
    private final int id;
    private final UUID uuid;
    private final Object entityType;
    private final Object addTeam, removeTeam, removeEntity, addProfile, removeProfile, appearance;

    @SuppressWarnings({"rawtypes", "unchecked"})
    IllusionProjection(Interaction hitbox, EntityType type, PlayerProfile skin) throws ReflectiveOperationException {
        if (protocol == null) protocol = new Protocol();
        api = protocol;
        anchor = api.handle.invoke(hitbox);
        id = hitbox.getEntityId();
        uuid = skin == null ? hitbox.getUniqueId() : skin.getId();
        entityType = api.convert.invoke(null, type);
        removeEntity = api.remove.newInstance((Object) new int[]{id});
        Object team = api.team.getConstructor(api.board, String.class).newInstance(api.board.getConstructor().newInstance(),
                "alw" + Integer.toHexString(id));
        api.team.getMethod("setCollisionRule", api.collision).invoke(team, api.collision.getField("NEVER").get(null));
        api.team.getMethod("setNameTagVisibility", api.visibility).invoke(team, api.visibility.getField("NEVER").get(null));
        ((Collection<String>) api.team.getMethod("getPlayers").invoke(team)).add(skin == null ? uuid.toString() : skin.getName());
        addTeam = api.addTeam.invoke(null, team, true);
        removeTeam = api.removeTeam.invoke(null, team);
        var values = new ArrayList<>();
        values.add(api.value.invoke(null, api.noGravity.get(null), true));
        if (skin == null) {
            addProfile = removeProfile = null;
        } else {
            var row = api.playerEntry.newInstance(uuid, api.profile.invoke(null, skin), false, 0,
                    api.gameType.getField("SURVIVAL").get(null), null, true, 0, null);
            addProfile = api.info.newInstance(EnumSet.of((Enum) api.action.getField("ADD_PLAYER").get(null)), row);
            removeProfile = api.removeInfo.newInstance(List.of(uuid));
            values.add(api.value.invoke(null, api.layers, (byte) 127));
        }
        appearance = api.metadata.newInstance(id, values);
    }

    private void send(Player viewer, Object packet) throws ReflectiveOperationException {
        api.send.invoke(api.connection.get(api.handle.invoke(viewer)), packet);
    }

    void show(Player viewer, Location at) throws ReflectiveOperationException {
        send(viewer, addTeam);
        if (addProfile != null) send(viewer, addProfile);
        send(viewer, api.spawn.newInstance(id, uuid, at.x(), at.y(), at.z(), at.getPitch(), at.getYaw(),
                entityType, 0, api.zero, (double) at.getYaw()));
        send(viewer, appearance);
        if (addProfile != null) send(viewer, api.passengers.newInstance(anchor));
    }

    void move(Collection<Player> viewers, float yaw) throws ReflectiveOperationException {
        if (viewers.isEmpty()) return;
        Object movement = api.position.invoke(null, anchor);
        Object head = api.head.newInstance(anchor, (byte) Math.floor(yaw * 256 / 360));
        for (Player viewer : viewers) {
            send(viewer, movement);
            send(viewer, head);
        }
    }

    void equip(Collection<Player> viewers, Map<EquipmentSlot, ItemStack> items) throws ReflectiveOperationException {
        var pairs = new ArrayList<>();
        for (var item : items.entrySet()) pairs.add(api.pair.invoke(null, api.slot.invoke(null, item.getKey()),
                api.stack.invoke(null, item.getValue())));
        Object packet = api.equipment.newInstance(id, pairs);
        for (Player viewer : viewers) send(viewer, packet);
    }

    void crouch(Collection<Player> viewers, boolean crouching) throws ReflectiveOperationException {
        Object pose = api.poses.getField(crouching ? "CROUCHING" : "STANDING").get(null);
        Object packet = api.metadata.newInstance(id, List.of(api.value.invoke(null, api.pose.get(null), pose)));
        for (Player viewer : viewers) send(viewer, packet);
    }

    void swing(Collection<Player> viewers, boolean offhand) throws ReflectiveOperationException {
        Object packet = api.swing.newInstance(anchor, offhand ? 3 : 0);
        for (Player viewer : viewers) send(viewer, packet);
    }

    void hide(Player viewer) throws ReflectiveOperationException {
        send(viewer, removeEntity);
        if (removeProfile != null) send(viewer, removeProfile);
        send(viewer, removeTeam);
    }
}
