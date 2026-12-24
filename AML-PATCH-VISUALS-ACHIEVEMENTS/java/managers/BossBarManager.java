package com.aetherium.moblevels.managers;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.config.PluginConfig;
import com.aetherium.moblevels.config.RankConfig;
import com.aetherium.moblevels.data.MobRank;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shows Adventure BossBars for high-rank / high-level mobs while a player is in combat with them.
 */
public final class BossBarManager {

    private final AetheriumMobLevels plugin;
    private final Map<UUID, TrackedBar> active = new ConcurrentHashMap<>();
    private BukkitTask tickTask;

    public BossBarManager(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (tickTask != null) return;
        tickTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 10L, 10L);
    }

    public void stop() {
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
        for (TrackedBar tracked : active.values()) {
            for (Player viewer : tracked.viewers) {
                viewer.hideBossBar(tracked.bar);
            }
        }
        active.clear();
    }

    /**
     * Called when a player damages a leveled mob.
     */
    public void onCombat(@NotNull Player player, @NotNull LivingEntity mob) {
        PluginConfig config = plugin.getPluginConfig();
        if (!config.isBossBarEnabled()) return;

        Integer level = plugin.getLevelManager().getLevel(mob);
        MobRank rank = plugin.getLevelManager().getRank(mob);
        if (level == null || rank == null) return;

        // Only show for configured ranks
        if (!config.getBossBarRanks().contains(rank)) return;

        UUID mobId = mob.getUniqueId();
        TrackedBar tracked = active.get(mobId);
        if (tracked == null) {
            BossBar bar = createBar(mob, level, rank);
            tracked = new TrackedBar(bar, mob);
            active.put(mobId, tracked);
        }

        if (!tracked.viewers.contains(player)) {
            tracked.viewers.add(player);
            player.showBossBar(tracked.bar);
        }
        tracked.lastHit = System.currentTimeMillis();
        updateBar(tracked);
    }

    private void tick() {
        long now = System.currentTimeMillis();
        long timeout = plugin.getPluginConfig().getBossBarTimeoutMs();

        active.entrySet().removeIf(entry -> {
            TrackedBar tracked = entry.getValue();
            LivingEntity mob = tracked.mob;

            if (mob == null || !mob.isValid() || mob.isDead()) {
                hideAll(tracked);
                return true;
            }

            if (now - tracked.lastHit > timeout) {
                hideAll(tracked);
                return true;
            }

            // Remove far / offline viewers
            tracked.viewers.removeIf(p -> !p.isOnline()
                    || p.getWorld() != mob.getWorld()
                    || p.getLocation().distanceSquared(mob.getLocation()) > 48 * 48);

            if (tracked.viewers.isEmpty()) {
                return true;
            }

            updateBar(tracked);
            return false;
        });
    }

    private BossBar createBar(@NotNull LivingEntity mob, int level, @NotNull MobRank rank) {
        PluginConfig config = plugin.getPluginConfig();
        RankConfig rankCfg = config.getRankConfig(rank);

        String title = config.getBossBarFormat()
                .replace("{rank_display}", rankCfg.getDisplay())
                .replace("{rank}", rank.name())
                .replace("{level_color}", config.getLevelColor(level))
                .replace("{level}", String.valueOf(level))
                .replace("{name}", formatEntityName(mob));

        Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(title);

        BossBar.Color color = switch (rank) {
            case WORLD_BOSS -> BossBar.Color.RED;
            case BOSS -> BossBar.Color.YELLOW;
            case CHAMPION -> BossBar.Color.BLUE;
            case ELITE -> BossBar.Color.GREEN;
            default -> BossBar.Color.WHITE;
        };

        BossBar.Overlay overlay = BossBar.Overlay.PROGRESS;

        AttributeInstance maxHealth = mob.getAttribute(Attribute.MAX_HEALTH);
        double max = maxHealth != null ? maxHealth.getValue() : 20.0;
        float progress = (float) Math.max(0.0, Math.min(1.0, mob.getHealth() / max));

        return BossBar.bossBar(component, progress, color, overlay);
    }

    private void updateBar(@NotNull TrackedBar tracked) {
        LivingEntity mob = tracked.mob;
        if (mob == null || !mob.isValid()) return;

        Integer level = plugin.getLevelManager().getLevel(mob);
        MobRank rank = plugin.getLevelManager().getRank(mob);
        if (level == null || rank == null) return;

        PluginConfig config = plugin.getPluginConfig();
        RankConfig rankCfg = config.getRankConfig(rank);

        String title = config.getBossBarFormat()
                .replace("{rank_display}", rankCfg.getDisplay())
                .replace("{rank}", rank.name())
                .replace("{level_color}", config.getLevelColor(level))
                .replace("{level}", String.valueOf(level))
                .replace("{name}", formatEntityName(mob))
                .replace("{health}", String.format("%.0f", mob.getHealth()));

        AttributeInstance maxHealth = mob.getAttribute(Attribute.MAX_HEALTH);
        double max = maxHealth != null ? maxHealth.getValue() : 20.0;
        title = title.replace("{max_health}", String.format("%.0f", max));

        tracked.bar.name(LegacyComponentSerializer.legacyAmpersand().deserialize(title));
        tracked.bar.progress((float) Math.max(0.0, Math.min(1.0, mob.getHealth() / max)));
    }

    private void hideAll(@NotNull TrackedBar tracked) {
        for (Player p : tracked.viewers) {
            if (p.isOnline()) {
                p.hideBossBar(tracked.bar);
            }
        }
        tracked.viewers.clear();
    }

    private static String formatEntityName(@NotNull LivingEntity entity) {
        String name = entity.getType().name().toLowerCase().replace('_', ' ');
        if (!name.isEmpty()) {
            name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }
        return name;
    }

    private static final class TrackedBar {
        final BossBar bar;
        final LivingEntity mob;
        final java.util.Set<Player> viewers = ConcurrentHashMap.newKeySet();
        long lastHit;

        TrackedBar(BossBar bar, LivingEntity mob) {
            this.bar = bar;
            this.mob = mob;
            this.lastHit = System.currentTimeMillis();
        }
    }
}
