package dev.whersss.altarLegendaryWH.utils;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AbilityCooldowns {
    private final AltarLegendaryWH plugin;
    private record Key(UUID player, String ability) {}
    private record Timer(long end, long duration, BossBar bar) {
        void hide() {
            if (bar != null) bar.removeAll();
        }
    }
    private final Map<Key, Timer> timers = new HashMap<>();

    public AbilityCooldowns(AltarLegendaryWH plugin) {
        this.plugin = plugin;
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 2, 2);
    }

    public void reset(Player player) {
        timers.entrySet().removeIf(entry -> {
            if (!entry.getKey().player.equals(player.getUniqueId())) return false;
            entry.getValue().hide();
            return true;
        });
    }

    public boolean use(Player player, String configPath, int defaultSeconds) {
        return use(player, configPath, defaultSeconds, true);
    }

    public boolean useSilently(Player player, String configPath, int defaultSeconds) {
        return use(player, configPath, defaultSeconds, false);
    }

    private boolean use(Player player, String configPath, int defaultSeconds, boolean visible) {
        long now = System.currentTimeMillis();
        var key = new Key(player.getUniqueId(), configPath);
        var previous = timers.get(key);
        if (previous != null && previous.end > now) return false;
        if (previous != null) previous.hide();
        long duration = plugin.getWeaponsConfig().getInt(configPath, defaultSeconds) * 1000L;
        if (duration > 0) {
            BossBar bar = null;
            if (visible) {
                bar = TextUtils.bossBar("§e§l" + title(configPath), BarColor.YELLOW, BarStyle.SOLID);
                bar.addPlayer(player);
            }
            timers.put(key, new Timer(now + duration, duration, bar));
        }
        return true;
    }

    private void tick() {
        long now = System.currentTimeMillis();
        timers.entrySet().removeIf(entry -> {
            var timer = entry.getValue();
            if (timer.end <= now) {
                timer.hide();
                return true;
            }
            if (timer.bar == null) return false;
            var player = Bukkit.getPlayer(entry.getKey().player);
            if (player == null) timer.bar.removeAll();
            else if (!timer.bar.getPlayers().contains(player)) timer.bar.addPlayer(player);
            timer.bar.setProgress(Math.clamp((double) (timer.end - now) / timer.duration, 0, 1));
            return false;
        });
    }

    private String title(String path) {
        return switch (path) {
            case "echo.blast.cooldown" -> plugin.tr("зʙуᴋоʙой броᴄоᴋ", "sᴏɴɪᴄ ʙʟᴀsᴛ");
            case "echo.shriek.cooldown" -> plugin.tr("ᴋриᴋ эхᴀ", "ᴇᴄʜᴏ sʜʀɪᴇᴋ");
            case "eclipse.inferno.cooldown" -> plugin.tr("ᴄолнᴇчноᴇ пᴇᴋло", "sᴏʟᴀʀ ɪɴꜰᴇʀɴᴏ");
            case "eclipse.leap.cooldown" -> plugin.tr("ᴄолнᴇчный рыʙоᴋ", "sᴏʟᴀʀ ʟᴇᴀᴘ");
            case "eclipse.stars.cooldown" -> plugin.tr("лунныᴇ зʙёзды", "ᴍᴏᴏɴʟɪᴛ sᴛᴀʀs");
            case "eclipse.shadows.cooldown" -> plugin.tr("лунныᴇ ᴛᴇни", "ᴍᴏᴏɴʟɪᴛ sʜᴀᴅᴏᴡs");
            case "striker.stab.cooldown" -> plugin.tr("пробиʙᴀющий ʙыᴄᴛрᴇл", "sᴛᴀʙ sʜᴏᴛ");
            case "striker.orbital.cooldown" -> plugin.tr("орбиᴛᴀльный зᴀлп", "ᴏʀʙɪᴛᴀʟ sʜᴏᴛ");
            case "wand-of-illusion.transform.cooldown" -> plugin.tr("зᴇрᴋᴀльный облиᴋ", "ᴍɪʀʀᴏʀ ꜰᴏʀᴍ");
            default -> plugin.tr("орбиᴛᴀльный пульᴛ", "ɴᴜᴋᴇ ʀᴇᴍᴏᴛᴇ");
        };
    }
}
