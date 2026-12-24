package com.aetherium.moblevels.achievements;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.config.PluginConfig;
import com.aetherium.moblevels.data.MobRank;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Loads achievements, tracks player stats and checks unlocks.
 */
public final class AchievementManager {

    private final AetheriumMobLevels plugin;
    private final Map<String, Achievement> achievements = new HashMap<>();
    private final Map<UUID, PlayerStats> statsCache = new ConcurrentHashMap<>();
    private File playersFolder;
    private boolean enabled = true;

    public AchievementManager(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    public void load() {
        achievements.clear();
        FileConfiguration cfg = plugin.getConfig();
        enabled = cfg.getBoolean("achievements.enabled", true);

        ConfigurationSection sec = cfg.getConfigurationSection("achievements.list");
        if (sec == null) {
            plugin.getLogger().info("No achievements defined in config.");
            return;
        }

        int priority = 0;
        for (String id : sec.getKeys(false)) {
            ConfigurationSection a = sec.getConfigurationSection(id);
            if (a == null) continue;

            String typeStr = a.getString("type", "TOTAL_DAMAGE");
            AchievementType type;
            try {
                type = AchievementType.valueOf(typeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid achievement type for " + id + ": " + typeStr);
                continue;
            }

            MobRank rankFilter = null;
            if (a.contains("rank")) {
                rankFilter = MobRank.fromString(a.getString("rank"));
            }

            // Rewards
            ConfigurationSection rewardSec = a.getConfigurationSection("rewards");
            AchievementReward reward;
            if (rewardSec != null) {
                reward = AchievementReward.fromConfig(
                        rewardSec.getStringList("console-commands"),
                        rewardSec.getStringList("player-commands"),
                        rewardSec.getStringList("messages"),
                        rewardSec.getInt("experience", 0),
                        rewardSec.getInt("experience-levels", 0)
                );
            } else {
                // Flat keys under achievement (shorthand)
                reward = AchievementReward.fromConfig(
                        a.getStringList("console-commands"),
                        a.getStringList("player-commands"),
                        a.getStringList("reward-messages"),
                        a.getInt("experience", 0),
                        a.getInt("experience-levels", 0)
                );
            }

            Achievement achievement = new Achievement(
                    id,
                    a.getString("name", id),
                    a.getString("description", ""),
                    type,
                    a.getDouble("target", 100),
                    rankFilter,
                    a.getString("unlock-message", "&a¡Logro desbloqueado: {name}!"),
                    a.getInt("priority", priority++),
                    reward
            );
            achievements.put(id, achievement);
        }

        playersFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!playersFolder.exists()) {
            //noinspection ResultOfMethodCallIgnored
            playersFolder.mkdirs();
        }

        plugin.getLogger().info("Loaded " + achievements.size() + " achievements.");
    }

    public boolean isEnabled() {
        return enabled;
    }

    @NotNull
    public Collection<Achievement> getAll() {
        List<Achievement> list = new ArrayList<>(achievements.values());
        list.sort(Comparator.comparingInt(Achievement::getPriority));
        return list;
    }

    @Nullable
    public Achievement get(@NotNull String id) {
        return achievements.get(id);
    }

    @NotNull
    public PlayerStats getStats(@NotNull UUID uuid) {
        return statsCache.computeIfAbsent(uuid, this::loadPlayer);
    }

    @NotNull
    public PlayerStats getStats(@NotNull Player player) {
        return getStats(player.getUniqueId());
    }

    /** Top players ordered by recorded damage. */
    @NotNull
    public List<PlayerStats> getTopByTotalDamage(int limit) {
        return statsCache.values().stream()
                .sorted(Comparator.comparingDouble(PlayerStats::getTotalDamage).reversed())
                .limit(Math.max(1, limit))
                .toList();
    }

    /** Top players ordered by recorded kills. */
    @NotNull
    public List<PlayerStats> getTopByTotalKills(int limit) {
        return statsCache.values().stream()
                .sorted(Comparator.comparingInt(PlayerStats::getTotalKills).reversed())
                .limit(Math.max(1, limit))
                .toList();
    }

    /**
     * Record damage dealt by a player to a ranked mob and check achievements.
     */
    public void recordDamage(@NotNull Player player, double damage, @NotNull MobRank rank) {
        if (!enabled || damage <= 0) return;
        PlayerStats stats = getStats(player);
        stats.addDamage(damage, rank);
        checkUnlocks(player, stats);
    }

    /**
     * Record a kill and check achievements.
     */
    public void recordKill(@NotNull Player player, @NotNull MobRank rank) {
        if (!enabled) return;
        PlayerStats stats = getStats(player);
        stats.addKill(rank);
        checkUnlocks(player, stats);
    }

    private void checkUnlocks(@NotNull Player player, @NotNull PlayerStats stats) {
        for (Achievement a : achievements.values()) {
            if (stats.isUnlocked(a.getId())) continue;
            if (meetsRequirement(stats, a)) {
                stats.unlock(a.getId());
                notifyUnlock(player, a);
            }
        }
    }

    private boolean meetsRequirement(@NotNull PlayerStats stats, @NotNull Achievement a) {
        return switch (a.getType()) {
            case TOTAL_DAMAGE -> stats.getTotalDamage() >= a.getTarget();
            case SINGLE_HIT -> stats.getHighestHit() >= a.getTarget();
            case RANK_DAMAGE -> {
                MobRank rank = a.getRankFilter();
                yield rank != null && stats.getDamageByRank(rank) >= a.getTarget();
            }
            case RANK_KILLS -> {
                MobRank rank = a.getRankFilter();
                yield rank != null && stats.getKillsByRank(rank) >= a.getTarget();
            }
            case TOTAL_KILLS -> stats.getTotalKills() >= a.getTarget();
        };
    }

    private void notifyUnlock(@NotNull Player player, @NotNull Achievement a) {
        PluginConfig config = plugin.getPluginConfig();
        String msg = a.getUnlockMessage()
                .replace("{name}", a.getName())
                .replace("{description}", a.getDescription())
                .replace("{id}", a.getId());

        String prefix = config.getMessage("prefix");
        player.sendMessage(PluginConfig.color(prefix + msg));

        // Title
        if (plugin.getConfig().getBoolean("achievements.show-title", true)) {
            player.sendTitle(
                    PluginConfig.color("&6&l¡Logro!"),
                    PluginConfig.color(a.getName()),
                    10, 40, 10
            );
        }

        // Sound
        try {
            String soundName = plugin.getConfig().getString("achievements.unlock-sound", "UI_TOAST_CHALLENGE_COMPLETE");
            Sound sound = Sound.valueOf(soundName);
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        } catch (Exception ignored) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }

        // Broadcast optional
        if (plugin.getConfig().getBoolean("achievements.broadcast", false)) {
            String broadcast = plugin.getConfig().getString("achievements.broadcast-message",
                    "&e{player} &7desbloqueó el logro &6{name}&7!");
            broadcast = broadcast
                    .replace("{player}", player.getName())
                    .replace("{name}", a.getName());
            Bukkit.broadcastMessage(PluginConfig.color(broadcast));
        }

        // Automatic rewards
        AchievementReward reward = a.getReward();
        if (reward != null && !reward.isEmpty()) {
            // Ensure main thread for commands / XP
            if (Bukkit.isPrimaryThread()) {
                reward.grant(player, a.getName());
            } else {
                Bukkit.getScheduler().runTask(plugin, () -> reward.grant(player, a.getName()));
            }
        }
    }

    /**
     * Progress toward an achievement (0.0 - 1.0+).
     */
    public double getProgress(@NotNull PlayerStats stats, @NotNull Achievement a) {
        double current = switch (a.getType()) {
            case TOTAL_DAMAGE -> stats.getTotalDamage();
            case SINGLE_HIT -> stats.getHighestHit();
            case RANK_DAMAGE -> a.getRankFilter() != null ? stats.getDamageByRank(a.getRankFilter()) : 0;
            case RANK_KILLS -> a.getRankFilter() != null ? stats.getKillsByRank(a.getRankFilter()) : 0;
            case TOTAL_KILLS -> stats.getTotalKills();
        };
        if (a.getTarget() <= 0) return 1.0;
        return current / a.getTarget();
    }

    public double getCurrentValue(@NotNull PlayerStats stats, @NotNull Achievement a) {
        return switch (a.getType()) {
            case TOTAL_DAMAGE -> stats.getTotalDamage();
            case SINGLE_HIT -> stats.getHighestHit();
            case RANK_DAMAGE -> a.getRankFilter() != null ? stats.getDamageByRank(a.getRankFilter()) : 0;
            case RANK_KILLS -> a.getRankFilter() != null ? stats.getKillsByRank(a.getRankFilter()) : 0;
            case TOTAL_KILLS -> stats.getTotalKills();
        };
    }

    // --- Persistence ---

    private PlayerStats loadPlayer(UUID uuid) {
        PlayerStats stats = new PlayerStats(uuid);
        File file = new File(playersFolder, uuid + ".yml");
        if (!file.exists()) return stats;

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        stats.setTotalDamage(yaml.getDouble("total-damage", 0));
        stats.setHighestHit(yaml.getDouble("highest-hit", 0));
        stats.setTotalKills(yaml.getInt("total-kills", 0));

        ConfigurationSection dmg = yaml.getConfigurationSection("damage-by-rank");
        if (dmg != null) {
            for (String key : dmg.getKeys(false)) {
                MobRank rank = MobRank.fromString(key);
                if (rank != null) stats.setDamageByRank(rank, dmg.getDouble(key));
            }
        }
        ConfigurationSection kills = yaml.getConfigurationSection("kills-by-rank");
        if (kills != null) {
            for (String key : kills.getKeys(false)) {
                MobRank rank = MobRank.fromString(key);
                if (rank != null) stats.setKillsByRank(rank, kills.getInt(key));
            }
        }

        Set<String> unlocked = new HashSet<>(yaml.getStringList("unlocked"));
        stats.loadUnlocked(unlocked);
        stats.clearDirty();
        return stats;
    }

    public void savePlayer(@NotNull UUID uuid) {
        PlayerStats stats = statsCache.get(uuid);
        if (stats == null || !stats.isDirty()) return;

        File file = new File(playersFolder, uuid + ".yml");
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("total-damage", stats.getTotalDamage());
        yaml.set("highest-hit", stats.getHighestHit());
        yaml.set("total-kills", stats.getTotalKills());

        for (MobRank rank : MobRank.values()) {
            yaml.set("damage-by-rank." + rank.name(), stats.getDamageByRank(rank));
            yaml.set("kills-by-rank." + rank.name(), stats.getKillsByRank(rank));
        }
        yaml.set("unlocked", new ArrayList<>(stats.getUnlocked()));

        try {
            yaml.save(file);
            stats.clearDirty();
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Could not save player data for " + uuid, e);
        }
    }

    public void saveAll() {
        for (UUID uuid : statsCache.keySet()) {
            savePlayer(uuid);
        }
    }

    public void unloadPlayer(@NotNull UUID uuid) {
        savePlayer(uuid);
        statsCache.remove(uuid);
    }
}
