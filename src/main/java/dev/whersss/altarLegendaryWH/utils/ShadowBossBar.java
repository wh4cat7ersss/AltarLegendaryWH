package dev.whersss.altarLegendaryWH.utils;

import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

final class ShadowBossBar implements org.bukkit.boss.BossBar {

    private static final Pattern BOLD_CODE = Pattern.compile("(?i)[§&]l");
    private static final Set<ShadowBossBar> ACTIVE_BARS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final boolean IS_PAPER_AUDIENCE;

    static {
        boolean paper = false;
        try {
            Player.class.getMethod("showBossBar", BossBar.class);
            paper = true;
        } catch (Throwable ignored) {
        }
        IS_PAPER_AUDIENCE = paper;
    }

    private final BossBar delegate;
    private final org.bukkit.boss.BossBar bukkitFallback;
    private final Set<Player> players = new LinkedHashSet<>();
    private final Set<BarFlag> flags = EnumSet.noneOf(BarFlag.class);
    private String title;
    private BarColor color;
    private BarStyle style;
    private boolean visible = true;

    ShadowBossBar(String title, BarColor color, BarStyle style) {
        this.title = BOLD_CODE.matcher(title).replaceAll("");
        this.color = color;
        this.style = style;
        this.delegate = BossBar.bossBar(TextUtils.legacy(this.title), 1.0f, adventureColor(color), adventureOverlay(style));
        org.bukkit.boss.BossBar fb = null;
        try {
            fb = org.bukkit.Bukkit.createBossBar(this.title, color, style);
        } catch (Throwable ignored) {
        }
        this.bukkitFallback = fb;
        ACTIVE_BARS.add(this);
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void setTitle(String title) {
        this.title = BOLD_CODE.matcher(title).replaceAll("");
        delegate.name(TextUtils.legacy(this.title));
        if (bukkitFallback != null) {
            try {
                bukkitFallback.setTitle(this.title);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public BarColor getColor() {
        return color;
    }

    @Override
    public void setColor(BarColor color) {
        this.color = color;
        delegate.color(adventureColor(color));
        if (bukkitFallback != null) {
            try {
                bukkitFallback.setColor(color);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public BarStyle getStyle() {
        return style;
    }

    @Override
    public void setStyle(BarStyle style) {
        this.style = style;
        delegate.overlay(adventureOverlay(style));
        if (bukkitFallback != null) {
            try {
                bukkitFallback.setStyle(style);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void removeFlag(BarFlag flag) {
        flags.remove(flag);
        delegate.removeFlag(adventureFlag(flag));
        if (bukkitFallback != null) {
            try {
                bukkitFallback.removeFlag(flag);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void addFlag(BarFlag flag) {
        flags.add(flag);
        delegate.addFlag(adventureFlag(flag));
        if (bukkitFallback != null) {
            try {
                bukkitFallback.addFlag(flag);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public boolean hasFlag(BarFlag flag) {
        return flags.contains(flag);
    }

    @Override
    public void setProgress(double progress) {
        delegate.progress((float) progress);
        if (bukkitFallback != null) {
            try {
                bukkitFallback.setProgress(progress);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public double getProgress() {
        return delegate.progress();
    }

    @Override
    public void addPlayer(Player player) {
        if (players.add(player) && visible) {
            if (IS_PAPER_AUDIENCE) {
                try {
                    player.showBossBar(delegate);
                } catch (Throwable ignored) {
                    if (bukkitFallback != null) bukkitFallback.addPlayer(player);
                }
            } else if (bukkitFallback != null) {
                bukkitFallback.addPlayer(player);
            }
        }
    }

    @Override
    public void removePlayer(Player player) {
        if (players.remove(player)) {
            if (IS_PAPER_AUDIENCE) {
                try {
                    player.hideBossBar(delegate);
                } catch (Throwable ignored) {
                    if (bukkitFallback != null) bukkitFallback.removePlayer(player);
                }
            } else if (bukkitFallback != null) {
                bukkitFallback.removePlayer(player);
            }
        }
    }

    @Override
    public void removeAll() {
        for (Player player : List.copyOf(players)) {
            if (IS_PAPER_AUDIENCE) {
                try {
                    player.hideBossBar(delegate);
                } catch (Throwable ignored) {
                }
            }
        }
        players.clear();
        if (bukkitFallback != null) {
            try {
                bukkitFallback.removeAll();
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    @Override
    public void setVisible(boolean visible) {
        if (this.visible == visible) return;
        this.visible = visible;
        for (Player player : players) {
            if (visible) {
                if (IS_PAPER_AUDIENCE) {
                    try {
                        player.showBossBar(delegate);
                    } catch (Throwable ignored) {
                        if (bukkitFallback != null) bukkitFallback.addPlayer(player);
                    }
                } else if (bukkitFallback != null) {
                    bukkitFallback.addPlayer(player);
                }
            } else {
                if (IS_PAPER_AUDIENCE) {
                    try {
                        player.hideBossBar(delegate);
                    } catch (Throwable ignored) {
                        if (bukkitFallback != null) bukkitFallback.removePlayer(player);
                    }
                } else if (bukkitFallback != null) {
                    bukkitFallback.removePlayer(player);
                }
            }
        }
        if (bukkitFallback != null) {
            try {
                bukkitFallback.setVisible(visible);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public boolean isVisible() {
        return visible;
    }

    @Override
    public void show() {
        setVisible(true);
    }

    @Override
    public void hide() {
        setVisible(false);
    }

    static void removePlayerFromAll(Player player) {
        if (player == null) return;
        for (ShadowBossBar bar : List.copyOf(ACTIVE_BARS)) {
            bar.removePlayer(player);
            if (IS_PAPER_AUDIENCE) {
                try {
                    player.hideBossBar(bar.delegate);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    static void clearAll() {
        List<Player> online = List.copyOf(org.bukkit.Bukkit.getOnlinePlayers());
        for (ShadowBossBar bar : List.copyOf(ACTIVE_BARS)) {
            bar.removeAll();
            if (IS_PAPER_AUDIENCE) {
                for (Player p : online) {
                    try {
                        p.hideBossBar(bar.delegate);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        ACTIVE_BARS.clear();
    }

    private static BossBar.Color adventureColor(BarColor color) {
        return switch (color) {
            case PINK -> BossBar.Color.PINK;
            case BLUE -> BossBar.Color.BLUE;
            case RED -> BossBar.Color.RED;
            case GREEN -> BossBar.Color.GREEN;
            case YELLOW -> BossBar.Color.YELLOW;
            case PURPLE -> BossBar.Color.PURPLE;
            case WHITE -> BossBar.Color.WHITE;
        };
    }

    private static BossBar.Overlay adventureOverlay(BarStyle style) {
        return switch (style) {
            case SOLID -> BossBar.Overlay.PROGRESS;
            case SEGMENTED_6 -> BossBar.Overlay.NOTCHED_6;
            case SEGMENTED_10 -> BossBar.Overlay.NOTCHED_10;
            case SEGMENTED_12 -> BossBar.Overlay.NOTCHED_12;
            case SEGMENTED_20 -> BossBar.Overlay.NOTCHED_20;
        };
    }

    private static BossBar.Flag adventureFlag(BarFlag flag) {
        return switch (flag) {
            case DARKEN_SKY -> BossBar.Flag.DARKEN_SCREEN;
            case PLAY_BOSS_MUSIC -> BossBar.Flag.PLAY_BOSS_MUSIC;
            case CREATE_FOG -> BossBar.Flag.CREATE_WORLD_FOG;
        };
    }
}
