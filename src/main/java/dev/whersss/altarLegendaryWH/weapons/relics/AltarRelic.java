package dev.whersss.altarLegendaryWH.weapons.relics;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.items.illusioncore.IllusionCoreItem;
import dev.whersss.altarLegendaryWH.items.wardenheart.WardenHeartItem;
import dev.whersss.altarLegendaryWH.utils.TextUtils;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public enum AltarRelic {
    WAND_OF_ILLUSION("Wand of Illusion", Material.NETHERITE_SWORD, 2, "§d", "pure",
            "Defeat a mob to bind its form. Right-click to assume it or use its power. Sneak + left-click to release.",
            "Победи моба, чтобы запомнить его облик. ПКМ — принять облик или применить силу. Shift + ЛКМ — снять облик."),
    ECHO("Echo", Material.NETHERITE_SWORD, 13, "§3", "earth",
            "F — Sonic Blast: charge and throw a piercing blade. Sneak + F — shriek, slow and reveal nearby foes.",
            "F — звуковой бросок клинка после зарядки. Shift + F — крик, замедляющий и раскрывающий врагов."),
    ECLIPSE("Eclipse", Material.NETHERITE_SWORD, 14, "§6", "gold",
            "Day: F — Solar Inferno, sneak + F — Solar Leap. Night: F — Moonlit Stars, sneak + F — Moonlit Shadows.",
            "Днём: F — солнечная вспышка, Shift + F — прыжок. Ночью: F — звёздный луч, Shift + F — теневой покров."),
    STRIKER("Striker", Material.BOW, 1, "§c", "red",
            "F switches Stab Shot and Orbital Shot. Fire an arrow to mark the impact point for the selected strike.",
            "F переключает луч и орбитальный залп. Выстрели из лука, чтобы отметить точку попадания."),
    NUKE_REMOTE("Nuke Remote", Material.PAPER, 6, "§4", "red",
            "Aim at a block and press F to mark it. A server-wide countdown warns players before impact.",
            "Наведи на блок и нажми F, чтобы отметить цель. Весь сервер увидит обратный отсчёт до удара.");

    private final String title;
    private final Material material;
    private final int model;
    private final String color;
    private final String tooltip;
    private final String english;
    private final String russian;

    AltarRelic(String title, Material material, int model, String color, String tooltip, String english, String russian) {
        this.title = title;
        this.material = material;
        this.model = model;
        this.color = color;
        this.tooltip = tooltip;
        this.english = english;
        this.russian = russian;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static AltarRelic byId(String id) {
        for (AltarRelic relic : values()) if (relic.id().equals(id)) return relic;
        return null;
    }

    public ItemStack create() {
        var plugin = AltarLegendaryWH.getInstance();
        var stack = new ItemStack(WeaponFactory.resolveWeaponMaterial(id(), material));
        var meta = stack.getItemMeta();
        WeaponFactory.tagWeapon(meta, id());
        WeaponFactory.applyModelSettings(meta, id(), model, "altar:" + id(), "minecraft:" + tooltip);
        meta.displayName(TextUtils.legacy(color + "§l" + title).decoration(net.kyori.adventure.text.format.TextDecoration.ITALIC, false));
        var lore = new ArrayList<net.kyori.adventure.text.Component>();
        StringBuilder line = new StringBuilder();
        for (String word : plugin.tr(russian, english).split(" ")) {
            if (line.length() + word.length() > 38) {
                lore.add(TextUtils.legacy("§7" + line.toString().stripTrailing()));
                line.setLength(0);
            }
            line.append(word).append(' ');
        }
        lore.add(TextUtils.legacy("§7" + line.toString().stripTrailing()));
        meta.lore(lore);
        meta.setUnbreakable(true);
        meta.setMaxStackSize(1);
        if (material == Material.NETHERITE_SWORD) {
            meta.addEnchant(Enchantment.SHARPNESS, 5, true);
            meta.addEnchant(Enchantment.LOOTING, 3, true);
            if (this != WAND_OF_ILLUSION) meta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
        }
        if (this == STRIKER) meta.addEnchant(Enchantment.POWER, 5, true);
        stack.setItemMeta(meta);
        return stack;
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
