package dev.whersss.altarLegendaryWH.altars;

import dev.whersss.altarLegendaryWH.items.illusioncore.IllusionCoreItem;
import dev.whersss.altarLegendaryWH.items.wardenheart.WardenHeartItem;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public enum AltarPreset {
    WAND_OF_ILLUSION(WeaponFactory::getWandOfIllusion),
    ECHO(WeaponFactory::getEcho),
    ECLIPSE(WeaponFactory::getEclipse),
    STRIKER(WeaponFactory::getStriker),
    NUKE_REMOTE(WeaponFactory::getNukeRemote);

    private final Supplier<ItemStack> result;

    AltarPreset(Supplier<ItemStack> result) {
        this.result = result;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static AltarPreset byId(String id) {
        for (AltarPreset preset : values()) {
            if (preset.id().equals(id)) return preset;
        }
        return null;
    }

    public ItemStack createResult() {
        return result.get();
    }

    public List<ItemStack> recipe() {
        return switch (this) {
            case WAND_OF_ILLUSION -> List.of(stack(Material.GOLD_BLOCK, 32), WardenHeartItem.create(),
                    stack(Material.TOTEM_OF_UNDYING, 6), IllusionCoreItem.create(), stack(Material.AMETHYST_BLOCK, 64),
                    stack(Material.ENCHANTED_GOLDEN_APPLE, 1));
            case ECHO -> {
                var hearts = WardenHeartItem.create();
                hearts.setAmount(3);
                yield List.of(stack(Material.ECHO_SHARD, 16), stack(Material.DIAMOND_BLOCK, 32), stack(Material.TNT, 32),
                        hearts, stack(Material.SCULK_SENSOR, 32), stack(Material.SCULK_CATALYST, 32),
                        stack(Material.SCULK_SHRIEKER, 32), stack(Material.TRIDENT, 1));
            }
            case ECLIPSE -> List.of(stack(Material.NETHERITE_INGOT, 3), stack(Material.CLOCK, 1),
                    stack(Material.FIRE_CHARGE, 64), stack(Material.NETHER_STAR, 2), stack(Material.ENCHANTED_GOLDEN_APPLE, 4),
                    stack(Material.CLOSED_EYEBLOSSOM, 16), stack(Material.OPEN_EYEBLOSSOM, 16));
            case STRIKER -> List.of(stack(Material.GHAST_TEAR, 12), stack(Material.FISHING_ROD, 2),
                    stack(Material.BOW, 12), stack(Material.REDSTONE_BLOCK, 64), stack(Material.TNT, 64), stack(Material.TNT, 64));
            case NUKE_REMOTE -> List.of(stack(Material.FIRE_CHARGE, 32), stack(Material.REDSTONE_TORCH, 64),
                    stack(Material.GUNPOWDER, 64), stack(Material.TARGET, 16), stack(Material.RAW_IRON_BLOCK, 16),
                    stack(Material.HEAVY_CORE, 1), stack(Material.REDSTONE_BLOCK, 64), stack(Material.TNT, 64));
        };
    }

    private static ItemStack stack(Material material, int amount) {
        return new ItemStack(material, amount);
    }
}
